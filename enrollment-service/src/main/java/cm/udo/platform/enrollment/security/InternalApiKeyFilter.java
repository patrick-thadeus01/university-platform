package cm.udo.platform.enrollment.security;

/*
 * ==========================================================================
 * InternalApiKeyFilter : protection des routes /internal/**
 * Responsable : modele de Patrick, copie
 * ==========================================================================
 * ROLE : N'accepter les appels entre services que s'ils portent la cle interne.
 *
 * ACTIONS A MENER :
 *   1. Agir seulement sur les chemins /internal/**.
 *   2. Comparer l'en-tete X-Internal-Key avec app.internal-api-key (variable INTERNAL_API_KEY) en temps constant (MessageDigest.isEqual).
 *   3. Cle absente ou fausse : 401 au format standard. Cle valide : Authentication technique avec l'autorite ROLE_INTERNAL.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.servlet.FilterChain, ServletException
 *   - jakarta.servlet.http.HttpServletRequest, HttpServletResponse
 *   - org.springframework.web.filter.OncePerRequestFilter
 *   - java.security.MessageDigest
 *   - org.springframework.security.core.context.SecurityContextHolder
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Le gateway ne route jamais /internal/** : cette cle est une seconde barriere.
 */
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class InternalApiKeyFilter extends OncePerRequestFilter {

    private static final String HEADER_NAME = "X-Internal-Key";
    private static final String INTERNAL_PREFIX = "/internal/";
    private static final String INTERNAL_EXACT = "/internal";

    private final byte[] expectedKeyBytes;
    private final ObjectMapper objectMapper;

    public InternalApiKeyFilter(
            @Value("${app.internal-api-key:}") String internalApiKey,
            ObjectMapper objectMapper
    ) {
        this.expectedKeyBytes = internalApiKey == null
                ? new byte[0]
                : internalApiKey.getBytes(StandardCharsets.UTF_8);
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = getRequestPath(request);
        return !INTERNAL_EXACT.equals(path) && !path.startsWith(INTERNAL_PREFIX);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String providedKey = request.getHeader(HEADER_NAME);

        if (!isValidKey(providedKey)) {
            writeUnauthorizedResponse(request, response);
            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "internal-service",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_INTERNAL"))
                );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    private boolean isValidKey(String providedKey) {
        if (providedKey == null || providedKey.isBlank() || expectedKeyBytes.length == 0) {
            return false;
        }
        byte[] providedBytes = providedKey.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(providedBytes, expectedKeyBytes);
    }

    private void writeUnauthorizedResponse(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        Map<String, Object> body = Map.of(
                "timestamp", Instant.now().toString(),
                "status", HttpStatus.UNAUTHORIZED.value(),
                "error", "Unauthorized",
                "message", "Clé API interne absente ou invalide",
                "path", getRequestPath(request)
        );

        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private String getRequestPath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }
}