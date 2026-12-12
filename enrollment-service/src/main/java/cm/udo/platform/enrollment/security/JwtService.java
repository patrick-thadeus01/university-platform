package cm.udo.platform.enrollment.security;

/*
- ==========================================================================
- JwtService : creation et lecture des jetons JWT
- Responsable : Patrick (modele livre le mercredi 2 decembre)
- ==========================================================================
- ROLE : Verifier les jetons HS256 emis par student-service (lecture seule : pas de generation ici).
 *
- ACTIONS A MENER :
-   1. Construire la cle HMAC a partir de app.jwt.secret (variable JWT_SECRET, 32 caracteres minimum).
-   2. parse(token) : verifier signature et expiration ; en cas d'erreur lever une exception convertie en 401.
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - io.jsonwebtoken.Jwts, Claims, JwtException
-   - io.jsonwebtoken.security.Keys
-   - javax.crypto.SecretKey
-   - org.springframework.beans.factory.annotation.Value
-   - org.springframework.stereotype.Service
 *
- ATTENTION (eviter les conflits et les erreurs) :
-   - Ne jamais ecrire le secret dans le code : uniquement app.jwt.secret.
-   - Meme secret dans tous les services et le gateway, sinon 401 partout.
 */
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService implements JwtAuthFilter.JwtService {

    private final SecretKey signingKey;

    public JwtService(@Value("${app.jwt.secret}") String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) must be configured");
        }
        byte[] keyBytes = secret.trim().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) must be at least 32 bytes long");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidJwtException("Invalid or expired JWT token", ex);
        }
    }

    @Override
    public JwtClaims parseAndValidate(String token) {
        Claims claims = parse(token);
        String subject = claims.getSubject();
        String role = claims.get("role", String.class);
        UUID studentId = parseOptionalUuid(claims.get("studentId", String.class));
        return new JwtClaims(subject, role, studentId);
    }

    private UUID parseOptionalUuid(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(rawValue.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static class InvalidJwtException extends RuntimeException {
        public InvalidJwtException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}