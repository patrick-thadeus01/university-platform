package cm.udo.platform.enrollment.security;

/*
 * ==========================================================================
 * JwtService : creation et lecture des jetons JWT
 * Responsable : Patrick (modele livre le mercredi 2 decembre)
 * ==========================================================================
 * ROLE : Verifier les jetons HS256 emis par student-service (lecture seule : pas de generation ici).
 *
 * ACTIONS A MENER :
 *   1. Construire la cle HMAC a partir de app.jwt.secret (variable JWT_SECRET, 32 caracteres minimum).
 *   2. parse(token) : verifier signature et expiration ; en cas d'erreur lever une exception convertie en 401.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - io.jsonwebtoken.Jwts, Claims, JwtException
 *   - io.jsonwebtoken.security.Keys
 *   - javax.crypto.SecretKey
 *   - org.springframework.beans.factory.annotation.Value
 *   - org.springframework.stereotype.Service
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ne jamais ecrire le secret dans le code : uniquement app.jwt.secret.
 *   - Meme secret dans tous les services et le gateway, sinon 401 partout.
 */
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.UnauthorizedException;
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
public class JwtService {

    private static final int MIN_SECRET_BYTES = 32;

    private final SecretKey signingKey;

    public JwtService(@Value("${app.jwt.secret:}") String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("La propriété app.jwt.secret (JWT_SECRET) est obligatoire");
        }
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("app.jwt.secret doit contenir au moins 32 octets pour HS256");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public JwtClaims parse(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("Jeton JWT absent ou vide");
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String subject = claims.getSubject();
            String role = claims.get("role", String.class);
            UUID studentId = extractStudentId(claims);

            return new JwtClaims(subject, role, studentId);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("Jeton JWT invalide ou expiré", ex);
        }
    }

    private UUID extractStudentId(Claims claims) {
        Object rawStudentId = claims.get("studentId");
        if (rawStudentId == null) {
            rawStudentId = claims.get("student_id");
        }
        if (rawStudentId == null) {
            return null;
        }
        try {
            return UUID.fromString(rawStudentId.toString());
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Claim studentId invalide dans le jeton JWT", ex);
        }
    }

    public record JwtClaims(String subject, String role, UUID studentId) {
    }
}