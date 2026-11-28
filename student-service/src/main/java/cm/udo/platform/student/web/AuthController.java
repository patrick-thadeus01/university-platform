package cm.udo.platform.student.web;

/*
 * ==========================================================================
 * AuthController : routes publiques d'authentification
 * ==========================================================================
 * ROLE : POST /api/auth/register et /api/auth/login.
 *
 * ACTIONS A MENER :
 *   1. Valider le corps (@Valid) puis appeler AuthService ; codes 201, 400, 409 (register) ; 200, 401 (login).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.RestController, RequestMapping, PostMapping, RequestBody
 *   - jakarta.validation.Valid
 *   - org.springframework.http.ResponseEntity
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Le controleur n'appelle QUE le service : aucune logique ici.
 */
