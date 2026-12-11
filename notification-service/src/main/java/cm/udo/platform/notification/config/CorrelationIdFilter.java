package cm.udo.platform.notification.config;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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

// @Order(HIGHEST_PRECEDENCE) : ce filtre passe EN PREMIER, donc tous les logs portent l'identifiant.
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";   // même nom que dans logback-spring.xml

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        // 1. Lire l'en-tête ; s'il manque, en créer un
        String id = request.getHeader(HEADER);
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        // 2. Le mettre dans le MDC (le "carnet" lu par les logs) et le renvoyer dans la réponse
        MDC.put(MDC_KEY, id);
        response.setHeader(HEADER, id);
        try {
            chain.doFilter(request, response);
        } finally {
            // 3. Toujours nettoyer, sinon l'identifiant resterait sur le thread suivant
            MDC.remove(MDC_KEY);
        }
    }

    // 4. Accès statique : utilisable partout (clients sortants, éditeurs d'événements, gestionnaire d'erreurs)
    public static String current() {
        return MDC.get(MDC_KEY);
    }
}
