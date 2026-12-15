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
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotBlank
        @Pattern(regexp = "^\\+?[0-9]{8,15}$",
                message = "doit contenir 8 à 15 chiffres (+ facultatif au début)")
        String phone) {

    // Ne jamais laisser le mot de passe apparaître dans un log
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + "]";
    }
}
