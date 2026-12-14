package cm.udo.platform.notification.web.error;

import java.time.Instant;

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

// Format d'erreur unique de la plateforme : {timestamp, status, code, message, path}
// ATTENTION : jamais de trace d'erreur ni d'information sensible dans message.
public record ApiError(
        Instant timestamp,  // moment de l'erreur
        int status,         // code HTTP : 400, 401, 403, 404, 409, 500
        String code,        // code lisible : VALIDATION_ERROR, NOT_FOUND, FORBIDDEN...
        String message,     // explication courte et sans danger
        String path) {      // URL appelée
}
