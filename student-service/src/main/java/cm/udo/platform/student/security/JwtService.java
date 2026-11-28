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
