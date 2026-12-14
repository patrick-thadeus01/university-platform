package cm.udo.platform.enrollment.web.dto;

/*
 * ==========================================================================
 * PaymentResult : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a enrollment-service : reponse de payment-service : paymentId, status (SUCCESS, FAILED, PENDING).
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 */
import java.util.UUID;

public record PaymentResult(
        UUID paymentId,
        PaymentStatus status
) {
    public enum PaymentStatus {
        SUCCESS,
        FAILED,
        PENDING
    }
}