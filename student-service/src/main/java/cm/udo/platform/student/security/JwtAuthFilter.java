package cm.udo.platform.student.security;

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
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/internal/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parse(header.substring(7));
                String role = claims.get("role", String.class);
                if (role == null || role.isBlank()) {
                    throw new IllegalArgumentException("claim role manquant");
                }
                String studentId = claims.get("studentId", String.class);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                claims.getSubject(), null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                authentication.setDetails(
                        studentId == null || studentId.isBlank() ? null : UUID.fromString(studentId));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JwtException | IllegalArgumentException e) {
                // Jeton invalide : on n'authentifie pas, le point d'entrée renverra 401
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
