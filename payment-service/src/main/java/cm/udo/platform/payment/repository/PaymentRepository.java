package cm.udo.platform.payment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cm.udo.platform.payment.domain.Payment;
import cm.udo.platform.payment.domain.PaymentStatuts;

import java.time.Instant;
import java.util.List;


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
    
    //Tr
    Optional<Payment> findByIdempotencyKey(String key);

    Optional<Payment> findFirstByEnrollmentIdOrderByCreatedAtDesc(UUID enrollmentId);

    List<Payment> findByStudentId(UUID studentId);

    List<Payment> findByStatusAndCreatedAtBetweenOrderByCreatedAtDesc(PaymentStatuts status, Instant fromm, Instant to);
    
}