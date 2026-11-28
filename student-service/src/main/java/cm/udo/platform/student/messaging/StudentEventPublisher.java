package cm.udo.platform.student.messaging;

/*
 * ==========================================================================
 * StudentEventPublisher : publication de student.registered
 * ==========================================================================
 * ROLE : Envoyer l'evenement de bienvenue.
 *
 * ACTIONS A MENER :
 *   1. Construire l'enveloppe {eventId, eventType, occurredAt, correlationId, payload} (Referentiel 1.5).
 *   2. Publier sur university.events avec la cle student.registered, message persistant.
 *   3. Payload : studentId, email, fullName.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.rabbit.core.RabbitTemplate
 *   - org.springframework.stereotype.Component
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Evolution optionnelle : table outbox_events (decrite dans le document), sinon publication directe.
 */
