package cm.udo.platform.student.config;

/*
 * ==========================================================================
 * SecurityConfig : chaine de filtres Spring Security (sans etat)
 * Responsable : modele de Patrick, copie dans chaque service
 * ==========================================================================
 * ROLE : Proteger l'API : jeton JWT obligatoire sauf routes publiques ; /internal/** reserve aux appels entre services.
 *
 * ACTIONS A MENER :
 *   1. Declarer un bean SecurityFilterChain : CSRF desactive, sessions STATELESS.
 *   2. Autoriser sans jeton : Swagger (/v3/api-docs/**, /swagger-ui/**, /swagger-ui.html), et /api/auth/** (register, login).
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
import cm.udo.platform.student.security.InternalApiKeyFilter;
import cm.udo.platform.student.security.JwtAuthFilter;
import cm.udo.platform.student.security.JwtService;
import cm.udo.platform.student.web.error.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService,
            ObjectMapper objectMapper,
            @Value("${app.internal-api-key}") String internalApiKey) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(EndpointRequest.toAnyEndpoint()).permitAll()
                        .requestMatchers("/internal/**").hasRole("INTERNAL")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((request, response, ex) ->
                                write(objectMapper, request, response, 401, "UNAUTHORIZED",
                                        "Authentification requise ou jeton invalide"))
                        .accessDeniedHandler((request, response, ex) ->
                                write(objectMapper, request, response, 403, "FORBIDDEN", "Accès refusé")))
                .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new InternalApiKeyFilter(internalApiKey), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private static void write(ObjectMapper mapper, HttpServletRequest request,
                              HttpServletResponse response, int status, String code,
                              String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        mapper.writeValue(response.getOutputStream(),
                ApiError.of(status, code, message, request.getRequestURI()));
    }

}