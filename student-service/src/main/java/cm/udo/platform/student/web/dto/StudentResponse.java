package cm.udo.platform.student.web.dto;

/*
 * ==========================================================================
 * StudentResponse : objet d'echange
 * ==========================================================================
 * ROLE : DTO propre a student-service : champs du dossier sans donnee sensible (jamais passwordHash).
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java ; ne PAS partager cette classe avec un autre service.
 */

import cm.udo.platform.student.domain.DossierStatus;
import cm.udo.platform.student.domain.Student;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StudentResponse(
        UUID id,
        String matricule,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String phone,
        DossierStatus dossierStatus,
        String dossierComment,
        Instant createdAt
) {

    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getMatricule(),
                student.getFirstName(),
                student.getLastName(),
                student.getDateOfBirth(),
                student.getPhone(),
                student.getDossierStatus(),
                student.getDossierComment(),
                student.getCreatedAt());
    }
}