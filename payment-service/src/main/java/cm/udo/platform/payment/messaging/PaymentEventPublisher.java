package cm.udo.platform.payment.messaging;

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
