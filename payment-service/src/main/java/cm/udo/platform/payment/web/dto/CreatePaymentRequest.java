package cm.udo.platform.payment.web.dto;

import java.util.UUID;

import cm.udo.platform.payment.domain.PaymentMethod;
import cm.udo.platform.payment.service.PaymentService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/*
 * ==========================================================================
 * CreatePaymentRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a payment-service : enrollmentId, studentId, amount, currency, method, phoneNumber.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */

public record CreatePaymentRequest(
    @NotNull UUID enrollmentId,
    @NotNull UUID studentId,
    @NotNull @Positive  Long amount,
    @NotBlank String currency,
    @NotNull PaymentMethod method,
    @NotBlank String phoneNumber,
    @NotBlank @Email String email,
    @NotBlank String fullName) {

        public PaymentService.DemandePaiement toDemande() {
            return new PaymentService.DemandePaiement(enrollmentId, studentId, amount, currency, method, phoneNumber, email, fullName);
        }
    }