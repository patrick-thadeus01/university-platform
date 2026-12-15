package cm.udo.platform.student.security;

/*
 * ==========================================================================
 * JwtService : creation et lecture des jetons JWT
 * Responsable : Patrick (modele livre le mercredi 2 decembre)
 * ==========================================================================
 * ROLE : Generer (student-service uniquement) et verifier les jetons HS256.
 *
 * ACTIONS A MENER :
 *   1. generate(user, studentId) : claims sub, email, role, studentId (vide pour le personnel) ; expiration = app.jwt.expiration-minutes.
 *   2. Construire la cle HMAC a partir de app.jwt.secret (variable JWT_SECRET, 32 caracteres minimum).
 *   3. parse(token) : verifier signature et expiration ; en cas d'erreur lever une exception convertie en 401.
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
import cm.udo.platform.student.domain.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET doit contenir au moins 32 caractères");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMinutes = expirationMinutes;
    }

    /** studentId est null pour le personnel : le claim vaut alors "". */
    public String generate(User user, UUID studentId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("studentId", studentId == null ? "" : studentId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationMinutes * 60)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** Vérifie la signature et l'expiration ; lève une JwtException sinon. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public long getExpiresInSeconds() {
        return expirationMinutes * 60;
    }
}
