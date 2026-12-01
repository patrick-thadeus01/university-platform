package cm.udo.platform.payment.repository;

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


