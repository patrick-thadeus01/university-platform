package cm.udo.platform.payment.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cm.udo.platform.payment.domain.Payment;
import cm.udo.platform.payment.domain.PaymentStatus;


/*
 * ==========================================================================
 * PaymentRepository : acces aux paiements
 * ==========================================================================
 * ROLE : Depot JPA.
 *
 * ACTIONS A MENER :
 *   1. Methodes : par idempotencyKey ; dernier paiement par enrollmentId ; par studentId ; recherche filtree (statut, dates).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository
 *   - java.util.Optional, UUID
 */


public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    
    //Trier par IdempotencyKey
    Optional<Payment> findByIdempotencyKey(String key);

    Optional<Payment> findFirstByEnrollmentIdOrderByCreatedAtDesc(UUID enrollmentId);

    List<Payment> findByStudentId(UUID studentId);

    // Filtre par statut + dates
    List<Payment> findByStatusAndCreatedAtBetweenOrderByCreatedAtDesc(PaymentStatus status, Instant fromm, Instant to);

    // Paiements d'un étudiant, du plus récent au plus ancien
    List<Payment> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    // Filtre par dates seulement
    List<Payment> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant from, Instant to);
  
}