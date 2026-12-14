package cm.udo.platform.enrollment.web.dto;

/*
 * ==========================================================================
 * EnrollmentResponse : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a enrollment-service : enrollmentId, status, amountDue, paymentAttempts (jamais la cle de paiement).
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 */
import cm.udo.platform.enrollment.domain.EnrollmentStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record EnrollmentResponse(
        UUID enrollmentId,
        EnrollmentStatus status,
        BigDecimal amountDue,
        int paymentAttempts
) {
}