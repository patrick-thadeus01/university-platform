package cm.udo.platform.student.web.dto;

/*
 * ==========================================================================
 * DossierStatusRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a student-service : status (VALIDATED ou REJECTED), comment.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */
import cm.udo.platform.student.domain.DossierStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DossierStatusRequest(
        @NotNull DossierStatus status,
        @Size(max = 1000) String comment
) {
}
