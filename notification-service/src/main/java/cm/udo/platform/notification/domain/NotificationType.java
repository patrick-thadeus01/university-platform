package cm.udo.platform.notification.domain;

/*
 * ==========================================================================
 * NotificationType : types
 * ==========================================================================
 * ROLE : WELCOME, PAYMENT_RECEIPT, PAYMENT_FAILED, ENROLLMENT_CONFIRMED, ENROLLMENT_REJECTED.
 *
 * ACTIONS A MENER :
 *   1. Declarer les 5 valeurs.
 */


public enum NotificationType {
    WELCOME, 
    PAYMENT_RECEIPT,
    PAYMENT_FAILED,
    ENROLLMENT_CONFIRMED,
    ENROLLMENT_REJECTED 
}