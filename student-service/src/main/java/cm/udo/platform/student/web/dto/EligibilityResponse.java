package cm.udo.platform.student.web.dto;

/*
 * ==========================================================================
 * EligibilityResponse : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a student-service : studentId, dossierStatus, eligible.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 */

import cm.udo.platform.student.domain.DossierStatus;

import java.util.UUID;

public record EligibilityResponse(
        UUID studentId,
        DossierStatus dossierStatus,
        boolean eligible
) {
}
