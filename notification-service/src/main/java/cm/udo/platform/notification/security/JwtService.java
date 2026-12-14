package cm.udo.platform.notification.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;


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

// Lecture seule : les jetons sont créés par student-service, ici on les vérifie seulement.
@Service
public class JwtService {

    private final SecretKey key;

    // Le secret vient de app.jwt.secret (variable JWT_SECRET). 32 caractères minimum, sinon Keys refuse.
    public JwtService(@Value("${app.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // Vérifie la signature ET la date d'expiration, puis renvoie le contenu (claims) du jeton.
    // Jeton faux, modifié ou expiré : lève JwtException (le filtre laisse alors la requête non authentifiée : 401).
    public Claims parse(String token) {
        try {
            return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new JwtException("Jeton invalide", e);
        }
    }
}