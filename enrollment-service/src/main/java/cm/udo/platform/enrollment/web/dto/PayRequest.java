package cm.udo.platform.enrollment.web.dto;

/*
 * ==========================================================================
 * PayRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a enrollment-service : method (MOBILE_MONEY), phoneNumber.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */
import jakarta.validation.constraints.NotBlank;

public record PayRequest(
        @NotBlank(message = "Le moyen de paiement est obligatoire")
        String method,

        @NotBlank(message = "Le numéro de téléphone est obligatoire")
        String phoneNumber
) {
}