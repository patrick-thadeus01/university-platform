package cm.udo.platform.enrollment.messaging;

/*
 * ==========================================================================
 * PaymentEventListener : ecoute de payment.completed et payment.failed
 * Responsable : Membre C
 * ==========================================================================
 * ROLE : Confirmer a posteriori les paiements incertains.
 *
 * ACTIONS A MENER :
 *   1. Ecouter enrollment.payment-events.queue.
 *   2. Agir UNIQUEMENT si l'inscription est PAYMENT_UNCERTAIN : completed donne CONFIRMED (+ enrollment.confirmed) ; failed donne PENDING_PAYMENT.
 *   3. Dans tout autre etat : ignorer l'evenement (sinon un refus compterait deux fois).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.rabbit.annotation.RabbitListener
 *   - org.springframework.stereotype.Component
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Classes d'evenements : copies LOCALES, jamais importees d'un autre service.
 */
import cm.udo.platform.enrollment.config.RabbitConfig;
import cm.udo.platform.enrollment.domain.Enrollment;
import cm.udo.platform.enrollment.domain.EnrollmentStatus;
import cm.udo.platform.enrollment.repository.EnrollmentRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentEventPublisher eventPublisher;

    public PaymentEventListener(
            EnrollmentRepository enrollmentRepository,
            EnrollmentEventPublisher eventPublisher
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    @RabbitListener(queues = RabbitConfig.PAYMENT_EVENTS_QUEUE)
    public void onPaymentEvent(
            PaymentEventEnvelope envelope,
            @Header(name = "amqp_receivedRoutingKey", required = false) String routingKey
    ) {
        if (envelope == null || envelope.payload() == null || envelope.payload().enrollmentId() == null) {
            log.warn("Événement de paiement reçu avec charge utile incomplète : {}", envelope);
            return;
        }

        String effectiveType = resolveEventType(routingKey, envelope.eventType());
        UUID enrollmentId = envelope.payload().enrollmentId();

        Optional<Enrollment> optionalEnrollment = enrollmentRepository.findById(enrollmentId);
        if (optionalEnrollment.isEmpty()) {
            log.warn("Inscription introuvable ({}) pour l'événement de paiement {}", enrollmentId, effectiveType);
            return;
        }

        Enrollment enrollment = optionalEnrollment.get();
        if (enrollment.getStatus() != EnrollmentStatus.PAYMENT_UNCERTAIN) {
            log.info(
                    "Événement {} ignoré pour l'inscription {} : statut actuel {} (attendu : PAYMENT_UNCERTAIN)",
                    effectiveType,
                    enrollmentId,
                    enrollment.getStatus()
            );
            return;
        }

        if ("payment.completed".equalsIgnoreCase(effectiveType) || "PAYMENT_COMPLETED".equalsIgnoreCase(effectiveType)) {
            enrollment.setStatus(EnrollmentStatus.CONFIRMED);
            enrollmentRepository.save(enrollment);
            Long amount = envelope.payload().amount();
            eventPublisher.publishConfirmed(enrollment, amount);
            log.info("Inscription {} passée à CONFIRMED suite à {}", enrollmentId, effectiveType);
        } else if ("payment.failed".equalsIgnoreCase(effectiveType) || "PAYMENT_FAILED".equalsIgnoreCase(effectiveType)) {
            enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
            enrollmentRepository.save(enrollment);
            log.info("Inscription {} remise à PENDING_PAYMENT suite à {}", enrollmentId, effectiveType);
        } else {
            log.debug("Type d'événement de paiement non géré ({}) pour l'inscription {}", effectiveType, enrollmentId);
        }
    }

    private String resolveEventType(String routingKey, String eventType) {
        if (routingKey != null && !routingKey.isBlank()) {
            return routingKey;
        }
        return eventType;
    }

    public record PaymentEventEnvelope(
            UUID eventId,
            String eventType,
            Instant occurredAt,
            String correlationId,
            PaymentEventPayload payload
    ) {
    }

    public record PaymentEventPayload(
            UUID paymentId,
            UUID enrollmentId,
            UUID studentId,
            Long amount,
            String reason
    ) {
    }
}