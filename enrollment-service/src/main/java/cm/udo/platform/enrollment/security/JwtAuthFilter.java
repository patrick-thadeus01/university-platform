package cm.udo.platform.enrollment.security;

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
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String INTERNAL_PREFIX = "/internal/";
    private static final String INTERNAL_EXACT = "/internal";

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = getRequestPath(request);
        return INTERNAL_EXACT.equals(path) || path.startsWith(INTERNAL_PREFIX);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            String token = authHeader.substring(BEARER_PREFIX.length()).trim();
            if (!token.isEmpty()) {
                authenticateFromToken(token);
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authenticateFromToken(String token) {
        try {
            JwtService.JwtClaims claims = jwtService.parseAndValidate(token);
            if (claims == null || claims.subject() == null || claims.subject().isBlank()) {
                return;
            }

            String roleAuthority = normalizeRole(claims.role());
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            claims.subject(),
                            null,
                            List.of(new SimpleGrantedAuthority(roleAuthority))
                    );

            if (claims.studentId() != null) {
                authentication.setDetails(claims.studentId());
            }

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (RuntimeException ex) {
            // Jeton invalide ou expiré : on n'authentifie pas, l'EntryPoint gérera le 401 si requis
            SecurityContextHolder.clearContext();
        }
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "ROLE_STUDENT";
        }
        String upper = role.trim().toUpperCase();
        return upper.startsWith("ROLE_") ? upper : "ROLE_" + upper;
    }

    private String getRequestPath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }

    public interface JwtService {
        JwtClaims parseAndValidate(String token);

        record JwtClaims(String subject, String role, UUID studentId) {
        }
    }
}