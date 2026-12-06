package cm.udo.platform.enrollment.web.error;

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
import cm.udo.platform.enrollment.security.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) {
            super(message);
        }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    public static class ForbiddenException extends RuntimeException {
        public ForbiddenException(String message) {
            super(message);
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String fields = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getField)
                .distinct()
                .collect(Collectors.joining(", "));

        String message = fields.isBlank()
                ? "Requête invalide"
                : "Champs invalides : " + fields;

        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(
            AuthenticationException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "UNAUTHORIZED",
                "Authentification requise ou jeton invalide",
                request
        );
    }

    @ExceptionHandler({AccessDeniedException.class, ForbiddenException.class})
    public ResponseEntity<ApiError> handleAccessDenied(
            Exception ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.FORBIDDEN,
                "FORBIDDEN",
                "Accès interdit à cette ressource",
                request
        );
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            NotFoundException ex,
            HttpServletRequest request
    ) {
        String message = (ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "Ressource introuvable";
        return buildResponse(HttpStatus.NOT_FOUND, "NOT_FOUND", message, request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(
            ConflictException ex,
            HttpServletRequest request
    ) {
        String message = (ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "Conflit avec l'état actuel de la ressource";
        return buildResponse(HttpStatus.CONFLICT, "CONFLICT", message, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(
            Exception ex,
            HttpServletRequest request
    ) {
        String correlationId = CorrelationIdFilter.currentCorrelationId();
        log.error(
                "Erreur interne inattendue [correlationId={}] sur {} {}",
                correlationId,
                request.getMethod(),
                request.getRequestURI(),
                ex
        );
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_SERVER_ERROR",
                "Une erreur interne est survenue",
                request
        );
    }

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String code,
            String message,
            HttpServletRequest request
    ) {
        ApiError body = ApiError.of(status.value(), code, message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}