package cm.udo.platform.payment.messaging;

import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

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

    private final RabbitTemplate rabbitTemplate;

    private static final String EXCHANGE = "payment.exchange";

    public PaymentEventPublisher(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
	}

    //Classe de données
	record PaymentEvent(
        String type,
        UUID paymentId,
        UUID enrollmentId,
        UUID studentId,
        String email,
        String fullName,
        Long amout,
        String currency,
        String failureReason
    ) {}

    //Cette méthode permet de dire aux autres services que le paiement a "Réussi"
    public void publishCompleted(Payment payment, String email, String fullName) {

        PaymentEvent event = new PaymentEvent("payment.completed", payment.getId(), payment.getEnrollmentId(), payment.getStudentId(), email, fullName, payment.getAmount(), payment.getCurrency(), null);
        //Envoie le message au serveur de RabittMQ
        rabbitTemplate.convertAndSend(EXCHANGE, "payment.failed", event);

    }
}