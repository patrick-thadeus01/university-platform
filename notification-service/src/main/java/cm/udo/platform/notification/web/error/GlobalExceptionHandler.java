package cm.udo.platform.notification.web.error;

import java.time.Instant;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import cm.udo.platform.notification.config.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;


/*
 * ==========================================================================
 * GlobalExceptionHandler : traduction des exceptions en reponses HTTP
 * ==========================================================================
 * ROLE : Centraliser la gestion des erreurs.
 *
 * ACTIONS A MENER :
 *   1. 400 VALIDATION_ERROR : MethodArgumentNotValidException (liste des champs fautifs dans message).
 *   2. 401 : jeton absent ou invalide. 403 FORBIDDEN : AccessDeniedException ou controle du proprietaire.
 *   3. 404 NOT_FOUND et 409 : exceptions metier du service (NotFoundException, ConflictException a creer dans web/error).
 *   4. 500 : toute autre exception ; journaliser avec le correlationId, repondre sans detail.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.RestControllerAdvice, ExceptionHandler
 *   - org.springframework.web.bind.MethodArgumentNotValidException
 *   - org.springframework.http.ResponseEntity, HttpStatus
 *   - org.springframework.security.access.AccessDeniedException
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Le 404 ne doit etre renvoye qu'APRES le controle des droits.
 */

// @RestControllerAdvice : attrape les exceptions de TOUS les contrôleurs
// et les transforme en réponse JSON au format ApiError.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // --- Exceptions métier du service (on les lance avec "throw new ...") ---

    /** Ressource introuvable : donne un 404. */
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) {
            super(message);
        }
    }

    /** Conflit avec l'état actuel : donne un 409 (prévue par le chef, aucune route ne l'utilise encore). */
    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    // 400 : un champ du corps JSON est invalide (@NotNull, @Email...) : on liste les champs fautifs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e, HttpServletRequest req) {
        String champs = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField())
                .distinct()
                .collect(Collectors.joining(", "));
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Champs invalides : " + champs, req);
    }

    // 400 : en-tête manquant, JSON illisible, mauvais type d'argument (ex. un UUID mal écrit)
    @ExceptionHandler({MissingRequestHeaderException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> badRequest(Exception e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Requête invalide", req);
    }

    // 401 : jeton absent ou invalide (normalement renvoyé par SecurityConfig, ici par sécurité)
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> unauthorized(AuthenticationException e, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentification requise", req);
    }

    // 403 : mauvais rôle (@PreAuthorize) ou notification d'un autre étudiant
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException e, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "FORBIDDEN", "Accès refusé", req);
    }

    // 404 : notification inconnue (lancée par le service, APRÈS le contrôle des droits)
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", e.getMessage(), req);
    }

    // 404 : URL qui n'existe pas
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> noResource(NoResourceFoundException e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", "Ressource introuvable", req);
    }

    // 409 : conflit métier
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> conflict(ConflictException e, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "CONFLICT", e.getMessage(), req);
    }

    // 500 : tout le reste. Le détail va dans les logs (avec le correlationId), jamais dans la réponse.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e, HttpServletRequest req) {
        log.error("Erreur inattendue (correlationId={}) sur {}", CorrelationIdFilter.current(), req.getRequestURI(), e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Erreur interne", req);
    }

    // Construit la réponse au format standard (évite de répéter ce code partout)
    private ResponseEntity<ApiError> build(@NonNull HttpStatus status, String code, String message, HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(new ApiError(Instant.now(), status.value(), code, message, req.getRequestURI()));
    }
}