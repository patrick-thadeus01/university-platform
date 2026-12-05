package cm.udo.platform.payment.web.error;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import cm.udo.platform.payment.service.PaymentService;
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

// @RestControllerAdvice = ce fichier attrape les exceptions de TOUS les
// contrôleurs et les transforme en réponses JSON au format ApiError.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // --- EXCEPTION PERSO : ressource introuvable (404) ---
    // On la lance dans le service : throw new NotFoundException("...")
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) {
            super(message);
        }
    }

    // 400 : un champ du corps JSON est invalide (@NotNull, @Positive, @Email...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e, HttpServletRequest req) {
        // On prend la première erreur : "amount : doit être supérieur à 0"
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .findFirst()
                .orElse("Données invalides");
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", msg, req);
    }

    // 400 : en-tête manquant, JSON illisible, mauvais type (ex: status=XYZ), argument invalide
    @ExceptionHandler({MissingRequestHeaderException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> badRequest(Exception e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Requête invalide", req);
    }

    // 409 : même clé d'idempotence avec un corps différent (lancée par PaymentService)
    @ExceptionHandler(PaymentService.ConflitException.class)
    public ResponseEntity<ApiError> conflict(PaymentService.ConflitException e, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "IDEMPOTENCY_CONFLICT", e.getMessage(), req);
    }

    // 404 : paiement introuvable, ou URL qui n'existe pas
    @ExceptionHandler({NotFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiError> notFound(Exception e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", e.getMessage(), req);
    }

    // 403 : l'utilisateur n'a pas le droit (mauvais rôle, ou paiement d'un autre)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException e, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "FORBIDDEN", "Accès refusé", req);
    }

    // 500 : tout le reste. Le détail va dans les logs, jamais dans la réponse.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e, HttpServletRequest req) {
        log.error("Erreur inattendue", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Erreur interne", req);
    }

    // Construit la réponse au format standard (évite de répéter le code 6 fois)
    private ResponseEntity<ApiError> build(@NonNull HttpStatusCode status, String code, String msg, HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(new ApiError(Instant.now(), status.value(), code, msg, req.getRequestURI()));
    }
}