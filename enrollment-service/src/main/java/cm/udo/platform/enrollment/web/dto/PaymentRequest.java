package cm.udo.platform.enrollment.web.dto;

/*
 * ==========================================================================
 * PaymentRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a enrollment-service : corps envoye a payment-service : enrollmentId, studentId, amount, currency, method, phoneNumber.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequest(
        @NotNull(message = "L'identifiant d'inscription est obligatoire")
        UUID enrollmentId,

        @NotNull(message = "L'identifiant étudiant est obligatoire")
        UUID studentId,

        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être strictement positif")
        BigDecimal amount,

        @NotBlank(message = "La devise est obligatoire")
        String currency,

        @NotBlank(message = "Le moyen de paiement est obligatoire")
        String method,

        @NotBlank(message = "Le numéro de téléphone est obligatoire")
        String phoneNumber
) {
}