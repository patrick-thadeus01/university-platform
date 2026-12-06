package cm.udo.platform.student.web;

/*
 * ==========================================================================
 * StudentController : routes du dossier
 * ==========================================================================
 * ROLE : GET/PUT /api/students/me, POST /api/students/me/dossier/submit, GET /api/students/{id}, PATCH /api/students/{id}/dossier-status.
 *
 * ACTIONS A MENER :
 *   1. Annoter chaque route avec @PreAuthorize selon le Referentiel 1.4 (STUDENT, REGISTRAR, ADMIN).
 *   2. Deleguer a StudentService ; renvoyer 200/400/401/403/404/409 selon la route.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.*
 *   - org.springframework.security.access.prepost.PreAuthorize
 *   - jakarta.validation.Valid
 */
import cm.udo.platform.student.security.CurrentUser;
import cm.udo.platform.student.service.StudentService;
import cm.udo.platform.student.web.dto.DossierStatusRequest;
import cm.udo.platform.student.web.dto.StudentResponse;
import cm.udo.platform.student.web.dto.UpdateStudentRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse getMe() {
        return studentService.getMe(CurrentUser.studentId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse updateMe(@Valid @RequestBody UpdateStudentRequest request) {
        return studentService.updateMe(CurrentUser.studentId(), request);
    }

    @PostMapping("/me/dossier/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse submitDossier() {
        return studentService.submitDossier(CurrentUser.studentId());
    }
    @PatchMapping("/{id}/dossier-status")
    @PreAuthorize("hasRole('REGISTRAR')")
    public StudentResponse setDossierStatus(@PathVariable UUID id,
                                            @Valid @RequestBody DossierStatusRequest request) {
        return studentService.setStatus(id, request);
    }
}
