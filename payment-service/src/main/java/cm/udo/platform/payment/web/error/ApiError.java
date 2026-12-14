package cm.udo.platform.payment.web.error;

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


// Format d'erreur unique de la plateforme (guide §1.3) :
// {timestamp, status, code, message, path}
public record ApiError(
        Instant timestamp,   // moment de l'erreur
        int status,          // code HTTP : 400, 404, 409...
        String code,         // code lisible : VALIDATION_ERROR, NOT_FOUND...
        String message,      // explication pour le développeur
        String path          // URL appelée
    ) {}      