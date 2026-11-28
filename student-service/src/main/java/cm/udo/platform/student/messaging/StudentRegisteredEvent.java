package cm.udo.platform.student.messaging;

/*
 * ==========================================================================
 * StudentRegisteredEvent : evenement student.registered
 * ==========================================================================
 * ROLE : Objet de l'evenement cote producteur.
 *
 * ACTIONS A MENER :
 *   1. Champs : eventId, eventType, occurredAt, correlationId, payload {studentId, email, fullName}.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - java.time.Instant
 *   - java.util.UUID
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Les consommateurs ont leur PROPRE copie de cette classe.
 */
