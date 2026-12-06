package cm.udo.platform.enrollment.web.dto;

/*
 * ==========================================================================
 * CourseResponse : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a enrollment-service : champs du catalogue.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 */
import java.math.BigDecimal;
import java.util.UUID;

public record CourseResponse(
        UUID id,
        String code,
        String title,
        String academicYear,
        String level,
        int credits,
        int capacity,
        int reservedSeats,
        BigDecimal feeAmount
) {
}