package cm.udo.platform.notification.web.error;

/*
 * ==========================================================================
 * ApiError : format d'erreur unique
 * ==========================================================================
 * ROLE : Representer toutes les erreurs au format {timestamp, status, code, message, path}.
 *
 * ACTIONS A MENER :
 *   1. Champs : timestamp (Instant), status (int), code (VALIDATION_ERROR, NOT_FOUND, FORBIDDEN, PAYMENT_FAILED, SEATS_UNAVAILABLE...), message, path.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - java.time.Instant
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ne jamais mettre de trace d'erreur ni d'information sensible dans message.
 */
