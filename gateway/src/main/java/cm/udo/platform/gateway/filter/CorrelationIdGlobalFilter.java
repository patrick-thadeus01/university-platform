package cm.udo.platform.gateway.filter;

/*
 * ==========================================================================
 * CorrelationIdGlobalFilter : identifiant de suivi
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Creer X-Correlation-Id s'il manque et le transmettre aux services.
 *
 * ACTIONS A MENER :
 *   1. Implementer GlobalFilter et Ordered (ordre le plus haut).
 *   2. Lire X-Correlation-Id ; sinon generer un UUID.
 *   3. Muter la requete pour ajouter l'en-tete ; l'ajouter aussi a la reponse.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.cloud.gateway.filter.GlobalFilter
 *   - org.springframework.core.Ordered
 *   - org.springframework.web.server.ServerWebExchange
 *   - reactor.core.publisher.Mono
 *   - java.util.UUID
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Gateway reactif : ne pas utiliser le MDC de Servlet.
 */
