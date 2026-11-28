package cm.udo.platform.notification.web.error;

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
