package cm.udo.platform.student.web.dto;

/*
 * ==========================================================================
 * LoginRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a student-service : email, password (@NotBlank).
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String email,
        @NotBlank String password
) {
}