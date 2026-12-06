package cm.udo.platform.enrollment.scheduler;

/*
 * ==========================================================================
 * ReconciliationJob : reconciliation des paiements incertains
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Corriger les inscriptions bloquees en PAYMENT_UNCERTAIN.
 *
 * ACTIONS A MENER :
 *   1. @Scheduled toutes les app.reconciliation.interval-ms (300000 par defaut, 20000 en CI).
 *   2. Selectionner les PAYMENT_UNCERTAIN de plus de app.reconciliation.min-age-seconds (120 s).
 *   3. GET /internal/payments/by-enrollment/{id} : SUCCESS donne CONFIRMED ; FAILED ou 404 donne PENDING_PAYMENT ; PENDING : attendre.
 *   4. Compter enrollment_reconciliation_resolved_total (result = confirmed, reopened, still_pending).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.scheduling.annotation.Scheduled
 *   - org.springframework.stereotype.Component
 *   - io.micrometer.core.instrument.MeterRegistry
 */
import cm.udo.platform.enrollment.config.RabbitConfig;
import cm.udo.platform.enrollment.domain.Enrollment;
import cm.udo.platform.enrollment.domain.EnrollmentStatus;
import cm.udo.platform.enrollment.messaging.EnrollmentEventPublisher;
import cm.udo.platform.enrollment.repository.EnrollmentRepository;
import cm.udo.platform.enrollment.security.CorrelationIdFilter;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ReconciliationJob {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationJob.class);
    private static final String COUNTER_NAME = "enrollment_reconciliation_resolved_total";

    private final EnrollmentRepository enrollmentRepository;
    private final RestClient paymentRestClient;
    private final EnrollmentEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;
    private final long minAgeSeconds;
    private final String internalApiKey;
    private final ConcurrentMap<String, Counter> countersByResult = new ConcurrentHashMap<>();

    public ReconciliationJob(
            EnrollmentRepository enrollmentRepository,
            @Qualifier("paymentRestClient") RestClient paymentRestClient,
            EnrollmentEventPublisher eventPublisher,
            MeterRegistry meterRegistry,
            @Value("${app.reconciliation.min-age-seconds:120}") long minAgeSeconds,
            @Value("${app.internal-api-key:}") String internalApiKey
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.paymentRestClient = paymentRestClient;
        this.eventPublisher = eventPublisher;
        this.meterRegistry = meterRegistry;
        this.minAgeSeconds = minAgeSeconds;
        this.internalApiKey = internalApiKey;
    }

    @Transactional
    @Scheduled(fixedDelayString = "${app.reconciliation.interval-ms:300000}")
    public void reconcileUncertainPayments() {
        Instant cutoff = Instant.now().minus(Duration.ofSeconds(minAgeSeconds));
        List<Enrollment> candidates = enrollmentRepository.findByStatusAndUpdatedAtBefore(
                EnrollmentStatus.PAYMENT_UNCERTAIN,
                cutoff
        );

        if (candidates.isEmpty()) {
            return;
        }

        for (Enrollment enrollment : candidates) {
            if (enrollment.getStatus() != EnrollmentStatus.PAYMENT_UNCERTAIN) {
                continue;
            }
            reconcileOne(enrollment);
        }
    }

    private void reconcileOne(Enrollment enrollment) {
        UUID enrollmentId = enrollment.getId();
        try {
            PaymentStatusResponse response = paymentRestClient.get()
                    .uri("/internal/payments/by-enrollment/{id}", enrollmentId)
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> {
                        if (internalApiKey != null && !internalApiKey.isBlank()
                                && !headers.containsKey("X-Internal-Key")) {
                            headers.set("X-Internal-Key", internalApiKey);
                        }
                        if (!headers.containsKey(CorrelationIdFilter.HEADER_NAME)) {
                            headers.set(
                                    CorrelationIdFilter.HEADER_NAME,
                                    CorrelationIdFilter.currentCorrelationId()
                            );
                        }
                    })
                    .retrieve()
                    .body(PaymentStatusResponse.class);

            String status = (response != null && response.status() != null)
                    ? response.status().trim().toUpperCase()
                    : "PENDING";

            if ("SUCCESS".equals(status)) {
                enrollment.setStatus(EnrollmentStatus.CONFIRMED);
                enrollmentRepository.save(enrollment);
                eventPublisher.publishConfirmed(enrollment, response.amount());
                recordResult("confirmed");
                log.info("Réconciliation : inscription {} confirmée (paiement SUCCESS)", enrollmentId);
            } else if ("FAILED".equals(status)) {
                enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
                enrollmentRepository.save(enrollment);
                recordResult("reopened");
                log.info("Réconciliation : inscription {} remise en PENDING_PAYMENT (paiement FAILED)", enrollmentId);
            } else {
                recordResult("still_pending");
                log.debug("Réconciliation : inscription {} toujours en attente (statut paiement : {})", enrollmentId, status);
            }
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
                enrollmentRepository.save(enrollment);
                recordResult("reopened");
                log.info("Réconciliation : aucun paiement trouvé (404) pour {}, retour en PENDING_PAYMENT", enrollmentId);
            } else {
                recordResult("still_pending");
                log.warn("Réconciliation : erreur HTTP {} pour l'inscription {}", ex.getStatusCode(), enrollmentId);
            }
        } catch (RestClientException ex) {
            recordResult("still_pending");
            log.warn("Réconciliation : payment-service injoignable pour l'inscription {}", enrollmentId, ex);
        }
    }

    private void recordResult(String result) {
        countersByResult.computeIfAbsent(
                result,
                r -> Counter.builder(COUNTER_NAME)
                        .description("Nombre d'inscriptions PAYMENT_UNCERTAIN traitées par la réconciliation")
                        .tag("result", r)
                        .register(meterRegistry)
        ).increment();
    }

    public record PaymentStatusResponse(UUID paymentId, UUID enrollmentId, String status, Long amount) {
    }
}