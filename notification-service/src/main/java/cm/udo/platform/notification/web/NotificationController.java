package cm.udo.platform.notification.web;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cm.udo.platform.notification.service.NotificationService;
import cm.udo.platform.notification.web.dto.NotificationResponse;

/*
 * ==========================================================================
 * NotificationController : routes de lecture
 * ==========================================================================
 * ROLE : GET /api/notifications/me et PATCH /api/notifications/{id}/read.
 *
 * ACTIONS A MENER :
 *   1. me : STUDENT. read : proprietaire uniquement (403 sinon, 404 si inconnue).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.*
 *   - org.springframework.security.access.prepost.PreAuthorize
 */


// Rôle du contrôleur : recevoir la requête, appeler le service, renvoyer la réponse. Aucune logique métier.
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    // GET /api/notifications/me : les notifications de l'étudiant connecté (rôle STUDENT obligatoire)
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public List<NotificationResponse> me(Authentication auth) {
        return service.listForStudent(studentIdOf(auth)).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    // PATCH /api/notifications/{id}/read : marque comme lue.
    // Propriétaire uniquement : le service renvoie 404 (inconnue) ou 403 (pas la sienne).
    @PatchMapping("/{id}/read")
    public NotificationResponse read(@PathVariable UUID id, Authentication auth) {
        return NotificationResponse.from(service.markAsRead(id, studentIdOf(auth)));
    }

    // Lit le studentId que JwtAuthFilter a rangé dans les "détails" de l'authentification.
    // Personnel (REGISTRAR, FINANCE...) : studentId vide, donc 403.
    private UUID studentIdOf(Authentication auth) {
        Object details = auth.getDetails();
        if (details instanceof String s && !s.isBlank()) {
            try {
                return UUID.fromString(s);
            } catch (IllegalArgumentException e) {
                throw new AccessDeniedException("studentId invalide dans le jeton");
            }
        }
        throw new AccessDeniedException("Aucun studentId dans le jeton");
    }
}