package cm.udo.platform.student.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class CurrentUser {

    private CurrentUser() {
    }

    /** studentId du jeton ; 403 si le compte n'a pas de profil étudiant. */
    public static UUID studentId() {
        UUID id = studentIdOrNull();
        if (id == null) {
            throw new AccessDeniedException("Aucun profil étudiant associé à ce compte");
        }
        return id;
    }

    /** studentId du jeton, ou null pour le personnel (claim vide). */
    public static UUID studentIdOrNull() {
        Object details = authentication().getDetails();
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
        return null;
    }

    /** Vrai si l'appelant a l'un des rôles donnés (écrits sans le préfixe ROLE_). */
    public static boolean hasAnyRole(String... roles) {
        for (GrantedAuthority authority : authentication().getAuthorities()) {
            for (String role : roles) {
                if (authority.getAuthority().equals("ROLE_" + role)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Authentication authentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentification requise");
        }
        return authentication;
    }
}