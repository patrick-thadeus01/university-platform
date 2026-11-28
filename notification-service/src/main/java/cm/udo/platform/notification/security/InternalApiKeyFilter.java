package cm.udo.platform.notification.security;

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
