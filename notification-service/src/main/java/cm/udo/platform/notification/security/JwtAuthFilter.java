package cm.udo.platform.notification.security;




/*
 * ==========================================================================
 * JwtAuthFilter : lecture du jeton Bearer
 * Responsable : modele de Patrick, copie
 * ==========================================================================
 * ROLE : Authentifier la requete a partir de l'en-tete Authorization.
 *
 * ACTIONS A MENER :
 *   1. Lire l'en-tete Authorization : Bearer <jeton>. Absent : laisser passer sans authentification.
 *   2. Parser le jeton avec JwtService ; si invalide : ne pas authentifier (l'EntryPoint renverra 401).
 *   3. Construire une Authentication avec l'autorite ROLE_<role> et conserver studentId dans les details.
 *   4. Placer l'Authentication dans SecurityContextHolder.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.servlet.FilterChain, ServletException
 *   - jakarta.servlet.http.HttpServletRequest, HttpServletResponse
 *   - org.springframework.web.filter.OncePerRequestFilter
 *   - org.springframework.security.authentication.UsernamePasswordAuthenticationToken
 *   - org.springframework.security.core.authority.SimpleGrantedAuthority
 *   - org.springframework.security.core.context.SecurityContextHolder
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ne pas lire le jeton sur /internal/** (reserve a InternalApiKeyFilter).
 */
