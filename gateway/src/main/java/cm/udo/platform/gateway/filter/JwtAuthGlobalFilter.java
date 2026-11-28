package cm.udo.platform.gateway.filter;

/*
 * ==========================================================================
 * JwtAuthGlobalFilter : verification du jeton a l'entree
 * Responsable : Patrick (jeudi 3 decembre)
 * ==========================================================================
 * ROLE : Refuser (401) toute requete sans jeton valide, sauf chemins publics.
 *
 * ACTIONS A MENER :
 *   1. Chemins publics : app.public-paths (/api/auth/**, /actuator/health).
 *   2. Verifier le jeton HS256 avec app.jwt.secret (JWT_SECRET) : signature et expiration.
 *   3. Jeton absent ou invalide : repondre 401 au format d'erreur standard {timestamp, status, code, message, path}.
 *   4. Ne PAS verifier les roles ici : chaque service le fait.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.cloud.gateway.filter.GlobalFilter
 *   - org.springframework.core.Ordered
 *   - org.springframework.util.AntPathMatcher
 *   - io.jsonwebtoken.Jwts, io.jsonwebtoken.security.Keys
 *   - org.springframework.http.HttpStatus
 *   - reactor.core.publisher.Mono
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Le gateway ne route AUCUN /internal/** (404).
 *   - Meme JWT_SECRET que student-service.
 */
