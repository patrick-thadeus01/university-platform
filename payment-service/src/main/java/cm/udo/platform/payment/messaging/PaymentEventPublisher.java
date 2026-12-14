package cm.udo.platform.payment.messaging;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import cm.udo.platform.payment.config.RabbitConfig;
import cm.udo.platform.payment.domain.Payment;

/*
 * ==========================================================================
 * PaymentEventPublisher : publication payment.completed / payment.failed
 * Responsable : Membre D
 * ==========================================================================
 * ROLE : Informer enrollment-service et notification-service.
 *
 * ACTIONS A MENER :
 *   1. Enveloppe standard ; payload : studentId, email, fullName, enrollmentId, paymentId, amount, currency, failureReason (si echec).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.rabbit.core.RabbitTemplate
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Email et nom : fournis par enrollment-service dans la demande de paiement (ajouter ces champs au corps).
 *   - Evolution optionnelle : outbox.
 */


@Component
public class PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

    // Le type de l'événement sert aussi de clé de routage
    public static final String COMPLETED = "payment.completed";
    public static final String FAILED = "payment.failed";

    private final RabbitTemplate rabbitTemplate;

    public PaymentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // Enveloppe standard du guide
    public record EventEnvelope(
            UUID eventId,
            String eventType,
            Instant occurredAt,
            String correlationId,
            PaymentPayload payload) {}

    // Contenu métier : aucun rappel entre services nécessaire
    public record PaymentPayload(
            UUID studentId,
            String email,
            String fullName,
            UUID enrollmentId,
            UUID paymentId,
            long amount,
            String currency,
            String failureReason) {}

    // Dit aux autres services que le paiement a réussi
    public void publishCompleted(Payment payment, String email, String fullName) {
        publish(COMPLETED, payment, email, fullName, null);
    }

    // Dit aux autres services que le paiement a échoué
    public void publishFailed(Payment payment, String email, String fullName) {
        publish(FAILED, payment, email, fullName, payment.getFailureReason());
    }

    private void publish(String eventType, Payment p, String email,
                         String fullName, String failureReason) {

        PaymentPayload payload = new PaymentPayload(
                p.getStudentId(), email, fullName,
                p.getEnrollmentId(), p.getId(),
                p.getAmount(), p.getCurrency(), failureReason);

        EventEnvelope event = new EventEnvelope(
                UUID.randomUUID(),            // eventId : sert à la déduplication
                eventType,
                Instant.now(),
                MDC.get("correlationId"),     // rempli par CorrelationIdFilter
                payload);

        try {

            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, eventType, event, message -> {

                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                return message;
                
            });

        } catch (AmqpException e) {

            // Le paiement est déjà enregistré : on ne le fait pas échouer pour un souci de messagerie
            log.error("Publication de {} impossible (paiement {})", eventType, p.getId(), e);

        }
    }
}