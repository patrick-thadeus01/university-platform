package cm.udo.platform.enrollment.web.dto;

/*
 * ==========================================================================
 * CreateEnrollmentRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a enrollment-service : academicYear, level, courseIds (liste non vide).
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record CreateEnrollmentRequest(
        @NotBlank(message = "L'année académique est obligatoire")
        String academicYear,

        @NotBlank(message = "Le niveau est obligatoire")
        String level,

        @NotEmpty(message = "La liste des UE (courseIds) ne doit pas être vide")
        List<@NotNull(message = "Chaque identifiant d'UE ne doit pas être nul") UUID> courseIds
) {
}