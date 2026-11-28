package cm.udo.platform.gateway.config;

/*
 * ==========================================================================
 * CorsConfig : autorisation d'origine
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Autoriser la maquette / l'interface web.
 *
 * ACTIONS A MENER :
 *   1. Declarer un CorsWebFilter : origines autorisees (variable), methodes GET, POST, PUT, PATCH, DELETE, en-tetes Authorization, Content-Type, X-Correlation-Id.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.cors.CorsConfiguration, reactive.UrlBasedCorsConfigurationSource
 *   - org.springframework.web.cors.reactive.CorsWebFilter
 */
