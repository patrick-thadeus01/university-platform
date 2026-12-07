package cm.udo.platform.student.web;

/*
 * ==========================================================================
 * InternalStudentController : route interne d'eligibilite
 * ==========================================================================
 * ROLE : GET /internal/students/{id}/eligibility (appelee par enrollment-service).
 *
 * ACTIONS A MENER :
 *   1. Renvoyer {studentId, dossierStatus, eligible} ; 404 si etudiant inconnu.
 *   2. Protegee par la cle interne uniquement.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.RestController, GetMapping, PathVariable
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ne jamais exposer cette route par le gateway.
 */
import cm.udo.platform.student.service.StudentService;
import cm.udo.platform.student.web.dto.EligibilityResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/students")
public class InternalStudentController {

    private final StudentService studentService;

    public InternalStudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/{id}/eligibility")
    public EligibilityResponse eligibility(@PathVariable UUID id) {
        return studentService.eligibility(id);
    }
}
