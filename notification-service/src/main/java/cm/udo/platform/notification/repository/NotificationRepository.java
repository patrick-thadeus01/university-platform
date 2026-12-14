package cm.udo.platform.notification.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cm.udo.platform.notification.domain.Notification;

/*
 * ==========================================================================
 * NotificationRepository : acces aux notifications
 * ==========================================================================
 * ROLE : Depot JPA.
 *
 * ACTIONS A MENER :
 *   1. Methode : par studentId, tri decroissant.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository
 */


// Spring fabrique le code au démarrage ; on déclare seulement ce qu'on veut chercher.
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    // Notifications d'un étudiant, de la plus récente à la plus ancienne
    // (equivalent SQL : WHERE student_id = ? ORDER BY created_at DESC)
    List<Notification> findByStudentIdOrderByCreatedAtDesc(UUID studentId);
}