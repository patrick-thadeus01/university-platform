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
import cm.udo.platform.student.service.AuthService;
import cm.udo.platform.student.web.dto.LoginRequest;
import cm.udo.platform.student.web.dto.RegisterRequest;
import cm.udo.platform.student.web.dto.RegisterResponse;
import cm.udo.platform.student.web.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
