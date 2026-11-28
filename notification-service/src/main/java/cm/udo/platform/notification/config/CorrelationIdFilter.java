package cm.udo.platform.notification.config;

/*
 * ==========================================================================
 * CorrelationIdFilter : identifiant de suivi X-Correlation-Id
 * Responsable : modele de Patrick, copie
 * ==========================================================================
 * ROLE : Suivre une requete de bout en bout dans les logs et les evenements.
 *
 * ACTIONS A MENER :
 *   1. Lire l'en-tete X-Correlation-Id ; s'il manque, generer un UUID.
 *   2. Le placer dans le MDC sous la cle correlationId (le motif de log contient deja %X{correlationId}).
 *   3. Le renvoyer dans l'en-tete de la reponse ; le retirer du MDC dans un bloc finally.
 *   4. Exposer un acces statique pour les clients sortants (RestClient) et les editeurs d'evenements.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.slf4j.MDC
 *   - org.springframework.core.annotation.Order, org.springframework.core.Ordered
 *   - java.util.UUID
 *   - jakarta.servlet.FilterChain, ServletException
 *   - jakarta.servlet.http.HttpServletRequest, HttpServletResponse
 *   - org.springframework.web.filter.OncePerRequestFilter
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ordre : Ordered.HIGHEST_PRECEDENCE pour que tous les logs portent l'identifiant.
 */
