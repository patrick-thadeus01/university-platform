package cm.udo.platform.enrollment.messaging;

/*
- ==========================================================================
- EnrollmentEventPublisher : publication enrollment.confirmed / enrollment.rejected
- Responsable : Membre C
- ==========================================================================
- ROLE : Notifier la fin du processus.
 *
- ACTIONS A MENER :
-   1. Enveloppe standard ; payload : studentId, email, fullName, enrollmentId, academicYear, level, montant ou motif.
-   2. Les informations email et nom viennent du jeton / de l'appel eligibilite : prevoir de les conserver dans Enrollment.
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.amqp.rabbit.core.RabbitTemplate
-   - org.springframework.stereotype.Component
 */
import cm.udo.platform.enrollment.config.CorrelationIdFilter;
import cm.udo.platform.enrollment.config.RabbitConfig;
import cm.udo.platform.enrollment.domain.Enrollment;
import java.time.Instant;
import java.util.UUID;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EnrollmentEventPublisher {

    public static final String ROUTING_KEY_CONFIRMED = "enrollment.confirmed";
    public static final String ROUTING_KEY_REJECTED = "enrollment.rejected";

    private final RabbitTemplate rabbitTemplate;

    public EnrollmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishConfirmed(Enrollment enrollment, Long amount) {
        publishConfirmed(enrollment, amount, null, null);
    }

    public void publishConfirmed(
            Enrollment enrollment,
            Long amount,
            String studentEmail,
            String studentFullName
    ) {
        EnrollmentEventPayload payload = new EnrollmentEventPayload(
                enrollment.getStudentId(),
                studentEmail,
                studentFullName,
                enrollment.getId(),
                enrollment.getAcademicYear(),
                enrollment.getLevel(),
                amount,
                null
        );
        publish(ROUTING_KEY_CONFIRMED, "ENROLLMENT_CONFIRMED", payload);
    }

    public void publishRejected(Enrollment enrollment, String reason) {
        publishRejected(enrollment, reason, null, null);
    }

    public void publishRejected(
            Enrollment enrollment,
            String reason,
            String studentEmail,
            String studentFullName
    ) {
        EnrollmentEventPayload payload = new EnrollmentEventPayload(
                enrollment.getStudentId(),
                studentEmail,
                studentFullName,
                enrollment.getId(),
                enrollment.getAcademicYear(),
                enrollment.getLevel(),
                null,
                reason
        );
        publish(ROUTING_KEY_REJECTED, "ENROLLMENT_REJECTED", payload);
    }

    private void publish(String routingKey, String eventType, EnrollmentEventPayload payload) {
        EventEnvelope<EnrollmentEventPayload> envelope = new EventEnvelope<>(
                UUID.randomUUID(),
                eventType,
                Instant.now(),
                CorrelationIdFilter.currentCorrelationId(),
                payload
        );
        rabbitTemplate.convertAndSend(RabbitConfig.EVENTS_EXCHANGE, routingKey, envelope);
    }

    public record EventEnvelope<T>(
            UUID eventId,
            String eventType,
            Instant occurredAt,
            String correlationId,
            T payload
    ) {
    }

    public record EnrollmentEventPayload(
            UUID studentId,
            String email,
            String fullName,
            UUID enrollmentId,
            String academicYear,
            String level,
            Long amount,
            String reason
    ) {
    }
}