package cm.udo.platform.notification.messaging;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/*
 * ==========================================================================
 * EventEnvelope : enveloppe d'evenement (copie locale)
 * ==========================================================================
 * ROLE : Classe de reception propre a notification-service.
 *
 * ACTIONS A MENER :
 *   1. Champs : eventId, eventType, occurredAt, correlationId, payload (studentId, email, fullName + champs metier).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - java.time.Instant
 */


// Copie LOCALE de l'enveloppe standard : on ne partage jamais de classe entre services.
// ignoreUnknown : si un autre service ajoute un champ, on l'ignore au lieu de planter.
@JsonIgnoreProperties(ignoreUnknown = true)
public record EventEnvelope(
        UUID eventId,          // identifiant unique de l'événement (sert à la déduplication)
        String eventType,      // "student.registered", "payment.completed"...
        Instant occurredAt,    // moment où l'événement s'est produit
        String correlationId,  // identifiant de suivi de bout en bout (logs)
        Payload payload) {     // contenu de l'événement

    // Contenu : les 3 champs communs + les champs métier (vides s'ils ne concernent pas l'événement)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Payload(
            UUID studentId,
            String email,
            String fullName,
            UUID enrollmentId,
            UUID paymentId,
            Long amount,
            String currency,
            String failureReason) {
    }
}
