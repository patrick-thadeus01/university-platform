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
