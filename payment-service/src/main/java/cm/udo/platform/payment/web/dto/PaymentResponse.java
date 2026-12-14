package cm.udo.platform.payment.web.dto;

import java.time.Instant;
import java.util.UUID;

import cm.udo.platform.payment.domain.Payment;
import cm.udo.platform.payment.domain.PaymentMethod;
import cm.udo.platform.payment.domain.PaymentStatus;

/*
 * ==========================================================================
 * PaymentResponse : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a payment-service : paymentId, status, providerRef, failureReason.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java.
 */


public record PaymentResponse(
        UUID paymentId,
        UUID enrollmentId,
        UUID studentId,
        long amount,
        String currency,
        PaymentMethod method,
        PaymentStatus status,
        String failureReason,
        Instant createdAt) {

    // Convertit l'entité Payment (base de données) en réponse JSON
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getEnrollmentId(),
                p.getStudentId(),
                p.getAmount(),
                p.getCurrency(),
                p.getMethod(),
                p.getStatus(),
                p.getFailureReason(),
                p.getCreatedAt());
    }
}