package cm.udo.platform.student.web.dto;

/*
 * ==========================================================================
 * TokenResponse : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a student-service : accessToken, tokenType, expiresIn.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 */
public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}