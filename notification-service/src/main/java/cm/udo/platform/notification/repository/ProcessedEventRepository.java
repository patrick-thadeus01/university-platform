package cm.udo.platform.notification.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cm.udo.platform.notification.domain.ProcessedEvent;

/*
 * ==========================================================================
 * ProcessedEventRepository : acces aux evenements traites
 * ==========================================================================
 * ROLE : Depot JPA.
 *
 * ACTIONS A MENER :
 *   1. Methode : existe par eventId.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository
 */


public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {

    // true si cet événement a déjà été traité (sert à ignorer les doublons)
    boolean existsByEventId(UUID eventId);
}
