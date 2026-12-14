package cm.udo.platform.notification.config;

import java.io.IOException;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import cm.udo.platform.notification.security.InternalApiKeyFilter;
import cm.udo.platform.notification.security.JwtAuthFilter;
import cm.udo.platform.notification.security.JwtService;
import cm.udo.platform.notification.web.error.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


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


@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // active @PreAuthorize("hasRole('STUDENT')") dans les contrôleurs
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtService jwtService,
                                                   @Value("${app.internal-api-key}") String internalApiKey,
                                                   ObjectMapper objectMapper) throws Exception {
        http
            // Pas de formulaire de connexion : l'API reçoit un jeton à chaque requête, donc pas de session ni de CSRF
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                // Swagger : accessible sans jeton
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // Actuator (santé, métriques) : le port de gestion 9084 n'est jamais publié
                .requestMatchers(EndpointRequest.toAnyEndpoint()).permitAll()
                // Routes entre services : il faut ROLE_INTERNAL (donné par InternalApiKeyFilter)
                .requestMatchers("/internal/**").hasRole("INTERNAL")
                // Tout le reste : utilisateur authentifié
                .anyRequest().authenticated())

            // Nos deux filtres passent avant celui du formulaire de connexion
            .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new InternalApiKeyFilter(internalApiKey), UsernamePasswordAuthenticationFilter.class)

            // 401 (pas de jeton valide) et 403 (rôle insuffisant) au format standard ApiError
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) ->
                        writeError(req, res, objectMapper, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentification requise"))
                .accessDeniedHandler((req, res, e) ->
                        writeError(req, res, objectMapper, HttpStatus.FORBIDDEN, "FORBIDDEN", "Accès refusé")));

        return http.build();
    }

    // Écrit une erreur ApiError en JSON directement dans la réponse
    private static void writeError(HttpServletRequest req, HttpServletResponse res, ObjectMapper mapper,
                                   HttpStatus status, String code, String message) throws IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getOutputStream(),
                new ApiError(Instant.now(), status.value(), code, message, req.getRequestURI()));
    }
}