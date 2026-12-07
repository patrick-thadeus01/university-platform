package cm.udo.platform.student.web.error;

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
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static jdk.internal.classfile.impl.DirectCodeBuilder.build;

// 400 : paramètre d'URL qui n'a pas le bon format (ex. un identifiant qui n'est pas un UUID)

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex,
                                                     HttpServletRequest req) {
        // On liste les champs fautifs, jamais les valeurs reçues
        String fields = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + " : " + fe.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(" ; "));
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", fields, req);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                "Corps de requête illisible ou format invalide (ex. date attendue : AAAA-MM-JJ)", req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleForbidden(HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "FORBIDDEN", "Accès refusé", req);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage(), req);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(ConflictException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "CONFLICT", ex.getMessage(), req);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoRoute(HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", "Ressource introuvable", req);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethod(HttpServletRequest req) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "Méthode non autorisée", req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex, HttpServletRequest req) {
        // Le détail va dans les logs (le motif contient déjà %X{correlationId}), pas dans la réponse
        log.error("Erreur non gérée sur {}", req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "Erreur interne du serveur", req);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String code, String message,
                                           HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(ApiError.of(status.value(), code, message, req.getRequestURI()));
    }

    // 401 : identifiants de connexion incorrects
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex,
                                                       HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), request);
    }

    // 400 : requête incorrecte détectée par la logique métier
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex,
                                                     HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", ex.getMessage(), request);
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                       HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                "Paramètre '" + ex.getName() + "' invalide", request);
    }
}