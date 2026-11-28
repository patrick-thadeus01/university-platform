package cm.udo.platform.enrollment.scheduler;

/*
 * ==========================================================================
 * ExpiryJob : expiration des inscriptions
 * Responsable : Membre C
 * ==========================================================================
 * ROLE : Rejeter les inscriptions impayees apres 48 h.
 *
 * ACTIONS A MENER :
 *   1. @Scheduled toutes les 10 minutes : PENDING_PAYMENT expirees donnent REJECTED, places liberees.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.scheduling.annotation.Scheduled
 */
