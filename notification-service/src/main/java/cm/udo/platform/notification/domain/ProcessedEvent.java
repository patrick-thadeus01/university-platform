package cm.udo.platform.notification.domain;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/*
 * ==========================================================================
 * ProcessedEvent : evenements deja traites
 * ==========================================================================
 * ROLE : Eviter les doublons.
 *
 * ACTIONS A MENER :
 *   1. Champs : eventId (cle), processedAt.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id
 */

@Entity 
public class ProcessedEvent {

    @Id
    UUID eventId;

    Instant processedAt;

    //Constructeur
    public ProcessedEvent(UUID eventId) {
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }

    //Getters et Setters
    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }
    
}
