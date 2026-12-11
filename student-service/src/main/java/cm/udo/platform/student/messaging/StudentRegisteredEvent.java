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
import java.time.Instant;
import java.util.UUID;

public record StudentRegisteredEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        Payload payload
) {

    public static final String TYPE = "student.registered";

    public record Payload(UUID studentId, String email, String fullName) {
    }

    public static StudentRegisteredEvent of(UUID studentId, String email, String fullName,
                                            String correlationId) {
        return new StudentRegisteredEvent(
                UUID.randomUUID(), TYPE, Instant.now(), correlationId,
                new Payload(studentId, email, fullName));
    }
}
