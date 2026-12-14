package cm.udo.platform.enrollment.domain;

/*
 * ==========================================================================
 * EnrollmentStatus : statuts d'inscription
 * ==========================================================================
 * ROLE : PENDING_PAYMENT, PAYMENT_UNCERTAIN, CONFIRMED, REJECTED, CANCELLED.
 *
 * ACTIONS A MENER :
 *   1. Declarer les 5 valeurs.
 */
public enum EnrollmentStatus {
    PENDING_PAYMENT,
    PAYMENT_UNCERTAIN,
    CONFIRMED,
    REJECTED,
    CANCELLED
}