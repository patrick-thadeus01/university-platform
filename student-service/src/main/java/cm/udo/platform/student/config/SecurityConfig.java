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
