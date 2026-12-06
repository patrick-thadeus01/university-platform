package cm.udo.platform.student.security;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;
public final class CurrentUser {
    private CurrentUser() {
    }

    /** Identifiant de l'étudiant lu dans le jeton (claim studentId). */
    public static UUID studentId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentification requise");
        }
        Object details = authentication.getDetails();
        if (details instanceof UUID id) {
            return id;
        }
        if (details instanceof String text && !text.isBlank()) {
            try {
                return UUID.fromString(text);
            } catch (IllegalArgumentException e) {
                throw new AccessDeniedException("Identifiant étudiant invalide");
            }
        }
        throw new AccessDeniedException("Aucun profil étudiant associé à ce compte");
    }
}
