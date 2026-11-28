package cm.udo.platform.notification.security;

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
