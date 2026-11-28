package cm.udo.platform.payment.domain;

/*
 * ==========================================================================
 * Payment : paiement
 * ==========================================================================
 * ROLE : Entite JPA avec cle d'idempotence unique.
 *
 * ACTIONS A MENER :
 *   1. Champs : id, enrollmentId, studentId, amount (long), currency, method, status, providerRef, failureReason, idempotencyKey, requestHash, createdAt, updatedAt.
 *   2. Contrainte d'UNICITE sur idempotencyKey (@Column(unique = true)).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id, Column, Enumerated
 *   - java.time.Instant
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - La contrainte d'unicite est ce qui garantit l'absence de double debit.
 */
