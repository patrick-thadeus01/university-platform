package cm.udo.platform.student.web.dto;

/*
 * ==========================================================================
 * RegisterRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a student-service : email, password, firstName, lastName, dateOfBirth, phone avec contraintes Jakarta Validation (@Email, @NotBlank, @Size(min = 8)...).
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */
