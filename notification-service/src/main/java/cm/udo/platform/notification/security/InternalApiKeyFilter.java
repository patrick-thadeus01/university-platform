package cm.udo.platform.notification.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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


// Seconde barrière pour /internal/** (le gateway ne route jamais ces chemins).
// Pas de @Component : créé dans SecurityConfig.
public class InternalApiKeyFilter extends OncePerRequestFilter {

    private final byte[] expectedKey;

    public InternalApiKeyFilter(String internalApiKey) {
        this.expectedKey = internalApiKey.getBytes(StandardCharsets.UTF_8);
    }

    // 1. Agir seulement sur /internal/**
    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/internal/");
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String provided = request.getHeader("X-Internal-Key");

        // 2. Comparaison en temps constant (MessageDigest.isEqual) : impossible de deviner la clé
        //    en mesurant le temps de réponse.
        boolean valid = provided != null
                && MessageDigest.isEqual(expectedKey, provided.getBytes(StandardCharsets.UTF_8));

        // 3. Clé valide : authentification technique ROLE_INTERNAL.
        //    Clé absente ou fausse : on n'authentifie pas, l'EntryPoint de SecurityConfig renvoie 401.
        if (valid) {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("internal-service", null,
                            List.of(new SimpleGrantedAuthority("ROLE_INTERNAL"))));
        }
        chain.doFilter(request, response);
    }
}