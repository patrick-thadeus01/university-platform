package cm.udo.platform.student.web.dto;

/*
 * ==========================================================================
 * UpdateStudentRequest : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a student-service : champs modifiables : firstName, lastName, dateOfBirth, phone.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.validation.constraints.*
 */

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateStudentRequest(

        @NotBlank @Size(max = 100)
        String firstName,

        @NotBlank @Size(max = 100)
        String lastName,

        @NotNull @Past
        LocalDate dateOfBirth,

        @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "numéro de téléphone invalide")
        String phone
) {
}
