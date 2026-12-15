package cm.udo.platform.student.config;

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
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String id = request.getHeader(HEADER);
        // On n'accepte qu'un identifiant "propre" (évite l'injection dans les logs)
        if (id == null || !id.matches("[A-Za-z0-9-]{1,64}")) {
            id = UUID.randomUUID().toString();
        }
        MDC.put(MDC_KEY, id);
        response.setHeader(HEADER, id);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);   // obligatoire : les threads sont réutilisés
        }
    }

    /** Pour les clients sortants et les éditeurs d'événements (étape 7). */
    public static String current() {
        String id = MDC.get(MDC_KEY);
        return id != null ? id : UUID.randomUUID().toString();
    }
}
