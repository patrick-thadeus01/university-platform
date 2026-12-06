package cm.udo.platform.enrollment.config;

/*
 * ==========================================================================
 * SecurityConfig : chaine de filtres Spring Security (sans etat)
 * Responsable : modele de Patrick, copie dans chaque service
 * ==========================================================================
 * ROLE : Proteger l'API : jeton JWT obligatoire sauf routes publiques ; /internal/** reserve aux appels entre services.
 *
 * ACTIONS A MENER :
 *   1. Declarer un bean SecurityFilterChain : CSRF desactive, sessions STATELESS.
 *   2. Autoriser sans jeton : Swagger (/v3/api-docs/**, /swagger-ui/**, /swagger-ui.html).
 *   3. Autoriser Actuator avec EndpointRequest.toAnyEndpoint() (le port de gestion n'est jamais publie).
 *   4. /internal/** : exiger le role INTERNAL (donne par InternalApiKeyFilter). Tout le reste : utilisateur authentifie.
 *   5. Inserer JwtAuthFilter puis InternalApiKeyFilter avant UsernamePasswordAuthenticationFilter.
 *   6. Activer @EnableMethodSecurity pour utiliser @PreAuthorize (roles du Referentiel 1.1).
 *   7. Renvoyer 401 (AuthenticationEntryPoint) et 403 (AccessDeniedHandler) au format d'erreur standard ApiError.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.context.annotation.Bean, Configuration
 *   - org.springframework.security.config.annotation.web.builders.HttpSecurity
 *   - org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
 *   - org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
 *   - org.springframework.security.config.http.SessionCreationPolicy
 *   - org.springframework.security.web.SecurityFilterChain
 *   - org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
 *   - org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Quand ce fichier est ecrit : SUPPRIMER spring.autoconfigure.exclude (3 classes) dans application.yml, sinon la securite reste inactive.
 *   - Le role seul ne suffit pas : le controle du proprietaire (studentId) se fait aussi dans la couche service.
 */
import cm.udo.platform.enrollment.security.CorrelationIdFilter;
import cm.udo.platform.enrollment.security.InternalApiKeyFilter;
import cm.udo.platform.enrollment.security.JwtAuthFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] SWAGGER_WHITELIST = {
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    private final JwtAuthFilter jwtAuthFilter;
    private final InternalApiKeyFilter internalApiKeyFilter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(
            JwtAuthFilter jwtAuthFilter,
            InternalApiKeyFilter internalApiKeyFilter,
            ObjectMapper objectMapper
    ) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.internalApiKeyFilter = internalApiKeyFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(apiAuthenticationEntryPoint())
                        .accessDeniedHandler(apiAccessDeniedHandler())
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SWAGGER_WHITELIST).permitAll()
                        .requestMatchers(EndpointRequest.toAnyEndpoint()).permitAll()
                        .requestMatchers("/internal/**").hasRole("INTERNAL")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(internalApiKeyFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint apiAuthenticationEntryPoint() {
        return (request, response, authException) -> writeApiError(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "UNAUTHORIZED",
                authException != null && authException.getMessage() != null
                        ? authException.getMessage()
                        : "Authentification requise ou jeton invalide"
        );
    }

    @Bean
    public AccessDeniedHandler apiAccessDeniedHandler() {
        return (request, response, accessDeniedException) -> writeApiError(
                request,
                response,
                HttpStatus.FORBIDDEN,
                "FORBIDDEN",
                accessDeniedException != null && accessDeniedException.getMessage() != null
                        ? accessDeniedException.getMessage()
                        : "Accès refusé"
        );
    }

    private void writeApiError(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String code,
            String message
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ApiError payload = new ApiError(
                Instant.now(),
                status.value(),
                code,
                message,
                request.getRequestURI(),
                CorrelationIdFilter.currentCorrelationId()
        );

        response.getWriter().write(objectMapper.writeValueAsString(payload));
    }

    public record ApiError(
            Instant timestamp,
            int status,
            String code,
            String message,
            String path,
            String correlationId
    ) {
    }
}