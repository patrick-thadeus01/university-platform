package cm.udo.platform.enrollment.repository;

/*
 * ==========================================================================
 * EnrollmentRepository : acces aux donnees
 * ==========================================================================
 * ROLE : Depot JPA.
 *
 * ACTIONS A MENER :
 *   1. Etendre JpaRepository<Enrollment, UUID>.
 *   2. Methodes : par studentId ; doublon (studentId + academicYear + statut actif) ; PAYMENT_UNCERTAIN plus anciennes qu'une date ; PENDING_PAYMENT expirees.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository, Query
 *   - java.util.UUID
 */
