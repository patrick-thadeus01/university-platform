package cm.udo.platform.enrollment.domain;

/*
 * ==========================================================================
 * Enrollment : inscription
 * ==========================================================================
 * ROLE : Entite centrale du processus.
 *
 * ACTIONS A MENER :
 *   1. Champs : id, studentId, academicYear, level, status : EnrollmentStatus, totalAmount (long), expiresAt, paymentAttempts, currentPaymentKey, createdAt, version.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id, Version, Enumerated
 *   - java.time.Instant
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - studentId est un simple identifiant : aucune association JPA vers un autre service.
 */
