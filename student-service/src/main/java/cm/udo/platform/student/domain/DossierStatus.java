package cm.udo.platform.student.domain;

/*
 * ==========================================================================
 * DossierStatus : statuts du dossier
 * ==========================================================================
 * ROLE : INCOMPLETE, SUBMITTED, VALIDATED, REJECTED.
 *
 * ACTIONS A MENER :
 *   1. Declarer les 4 valeurs.
 */
public enum DossierStatus {
    INCOMPLETE,
    SUBMITTED,
    VALIDATED,
    REJECTED
}