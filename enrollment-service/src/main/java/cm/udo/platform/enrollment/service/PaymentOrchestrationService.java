package cm.udo.platform.enrollment.service;

/*
- ==========================================================================
- PaymentOrchestrationService : orchestration du paiement
- Responsable : Patrick
- ==========================================================================
- ROLE : Piloter l'appel a payment-service et interpreter le resultat.
 *
- ACTIONS A MENER :
-   1. Verifier le proprietaire et le statut (409 si deja CONFIRMED).
-   2. Generer currentPaymentKey ; la CONSERVER pendant les reprises et l'etat incertain, la RENOUVELER apres un refus definitif.
-   3. Appeler PaymentClient.
-   4. SUCCESS : CONFIRMED + publier enrollment.confirmed + 200.
-   5. FAILED : paymentAttempts + 1 ; rester PENDING_PAYMENT (402 PAYMENT_FAILED) ; au 3e refus : REJECTED, liberer les places, publier enrollment.rejected.
-   6. PENDING, time-out, erreur technique ou circuit ouvert : PAYMENT_UNCERTAIN + 202.
-   7. Compter enrollment_pay_outcome_total (outcome = confirmed, refused, uncertain) avec Micrometer.
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.stereotype.Service
-   - io.micrometer.core.instrument.MeterRegistry, Counter
-   - org.springframework.transaction.annotation.Transactional
 *
- ATTENTION (eviter les conflits et les erreurs) :
-   - Pas d'en-tete Idempotency-Key cote etudiant : la cle est geree ici.
 */
import cm.udo.platform.enrollment.client.PaymentClient;
import cm.udo.platform.enrollment.domain.Enrollment;
import cm.udo.platform.enrollment.domain.EnrollmentLine;
import cm.udo.platform.enrollment.domain.EnrollmentStatus;
import cm.udo.platform.enrollment.messaging.EnrollmentEventPublisher;
import cm.udo.platform.enrollment.repository.EnrollmentLineRepository;
import cm.udo.platform.enrollment.repository.EnrollmentRepository;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ConflictException;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ForbiddenException;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.NotFoundException;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.PaymentFailedException;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentOrchestrationService {

    private static final int MAX_FAILED_ATTEMPTS = 3;

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentLineRepository enrollmentLineRepository;
    private final PaymentClient paymentClient;
    private final EnrollmentEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;

    public PaymentOrchestrationService(
            EnrollmentRepository enrollmentRepository,
            EnrollmentLineRepository enrollmentLineRepository,
            PaymentClient paymentClient,
            EnrollmentEventPublisher eventPublisher,
            MeterRegistry meterRegistry
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentLineRepository = enrollmentLineRepository;
        this.paymentClient = paymentClient;
        this.eventPublisher = eventPublisher;
        this.meterRegistry = meterRegistry;
    }

    @Transactional
    @CacheEvict(value = "courses", allEntries = true)
    public PayResult pay(UUID enrollmentId, UUID requesterStudentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new NotFoundException("Inscription introuvable"));

        if (!enrollment.getStudentId().equals(requesterStudentId)) {
            throw new ForbiddenException("Accès interdit à cette inscription");
        }

        if (enrollment.getStatus() == EnrollmentStatus.CONFIRMED) {
            throw new ConflictException("L'inscription est déjà confirmée");
        }

        if (enrollment.getStatus() != EnrollmentStatus.PENDING_PAYMENT
                && enrollment.getStatus() != EnrollmentStatus.PAYMENT_UNCERTAIN) {
            throw new ConflictException("Paiement impossible dans l'état actuel : " + enrollment.getStatus());
        }

        String paymentKey = enrollment.getCurrentPaymentKey();
        if (paymentKey == null || paymentKey.isBlank()) {
            paymentKey = UUID.randomUUID().toString();
            enrollment.setCurrentPaymentKey(paymentKey);
        }

        PaymentClient.PaymentOutcome outcome;
        try {
            outcome = paymentClient.charge(enrollment.getId(), enrollment.getStudentId(), enrollment.getTotalAmount(), paymentKey);
        } catch (RuntimeException ex) {
            // Timeout, erreur technique ou disjoncteur ouvert (circuit breaker)
            outcome = PaymentClient.PaymentOutcome.UNCERTAIN;
        }

        return switch (outcome) {
            case SUCCESS -> handleSuccess(enrollment);
            case FAILED -> handleFailed(enrollment);
            case PENDING, UNCERTAIN -> handleUncertain(enrollment);
        };
    }

    private PayResult handleSuccess(Enrollment enrollment) {
        enrollment.setStatus(EnrollmentStatus.CONFIRMED);
        Enrollment saved = enrollmentRepository.save(enrollment);
        eventPublisher.publishConfirmed(saved, saved.getTotalAmount());
        recordOutcome("confirmed");
        return new PayResult(saved, 200, "CONFIRMED");
    }

    private PayResult handleFailed(Enrollment enrollment) {
        int attempts = enrollment.getPaymentAttempts() + 1;
        enrollment.setPaymentAttempts(attempts);

        // Renouveler la clé après un refus afin qu'une future tentative ait une nouvelle clé d'idempotence
        enrollment.setCurrentPaymentKey(UUID.randomUUID().toString());

        if (attempts >= MAX_FAILED_ATTEMPTS) {
            enrollment.setStatus(EnrollmentStatus.REJECTED);
            releaseEnrollmentSeats(enrollment.getId());
            Enrollment saved = enrollmentRepository.save(enrollment);
            eventPublisher.publishRejected(saved, "Paiement refusé après " + attempts + " tentatives");
            recordOutcome("refused");
            throw new PaymentFailedException(saved, "Paiement refusé après " + attempts + " tentatives");
        }

        enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
        Enrollment saved = enrollmentRepository.save(enrollment);
        recordOutcome("refused");
        throw new PaymentFailedException(saved, "PAYMENT_FAILED");
    }

    private PayResult handleUncertain(Enrollment enrollment) {
        // On conserve currentPaymentKey intacte pendant l'état incertain / les reprises
        enrollment.setStatus(EnrollmentStatus.PAYMENT_UNCERTAIN);
        Enrollment saved = enrollmentRepository.save(enrollment);
        recordOutcome("uncertain");
        return new PayResult(saved, 202, "PAYMENT_UNCERTAIN");
    }

    private void releaseEnrollmentSeats(UUID enrollmentId) {
        List<EnrollmentLine> lines = enrollmentLineRepository.findByEnrollmentId(enrollmentId);
        for (EnrollmentLine line : lines) {
            line.getCourse().releaseSeats(1);
        }
    }

    private void recordOutcome(String outcome) {
        Counter.builder("enrollment_pay_outcome_total")
                .description("Nombre total de résultats de paiement par issue")
                .tag("outcome", outcome)
                .register(meterRegistry)
                .increment();
    }

    public record PayResult(Enrollment enrollment, int httpStatus, String statusCode) {
    }
}