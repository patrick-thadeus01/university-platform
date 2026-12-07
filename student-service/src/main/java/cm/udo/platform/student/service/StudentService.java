package cm.udo.platform.student.service;

/*
 * ==========================================================================
 * StudentService : gestion du dossier
 * ==========================================================================
 * ROLE : Lire, modifier, soumettre et valider les dossiers.
 *
 * ACTIONS A MENER :
 *   1. getMe (avec @Cacheable), updateMe (avec @CacheEvict), submitDossier (INCOMPLETE vers SUBMITTED, sinon 409).
 *   2. setStatus (REGISTRAR) : VALIDATED ou REJECTED avec commentaire ; vider le cache.
 *   3. getById : autorise si role REGISTRAR ou ADMIN, ou si studentId du jeton = id demande ; sinon 403 (le 404 vient APRES).
 *   4. eligibility : eligible = dossier VALIDATED.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.cache.annotation.Cacheable, CacheEvict
 *   - org.springframework.stereotype.Service
 *   - org.springframework.transaction.annotation.Transactional
 */

import cm.udo.platform.student.domain.DossierStatus;
import cm.udo.platform.student.domain.Student;
import cm.udo.platform.student.repository.StudentRepository;
import cm.udo.platform.student.web.dto.DossierStatusRequest;
import cm.udo.platform.student.web.dto.EligibilityResponse;
import cm.udo.platform.student.web.dto.StudentResponse;
import cm.udo.platform.student.web.dto.UpdateStudentRequest;
import cm.udo.platform.student.web.error.BadRequestException;
import cm.udo.platform.student.web.error.ConflictException;
import cm.udo.platform.student.web.error.NotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class StudentService {

    public static final String CACHE = "students";

    private final StudentRepository studentRepository;
    private final StudentReader studentReader;

    public StudentService(StudentRepository studentRepository, StudentReader studentReader) {
        this.studentRepository = studentRepository;
        this.studentReader = studentReader;
    }

    /** Dossier de l'étudiant connecté : l'identifiant vient du jeton, jamais de l'URL. */
    public StudentResponse getMe(UUID studentId) {
        return studentReader.read(studentId);
    }

    /**
     * Lecture d'un dossier par identifiant.
     * Règle : personnel (REGISTRAR, ADMIN) OU propriétaire du dossier.
     * Le 403 est levé AVANT toute recherche : le 404 ne vient qu'ensuite.
     */
    public StudentResponse getById(UUID id, boolean staff, UUID callerStudentId) {
        boolean owner = callerStudentId != null && callerStudentId.equals(id);
        if (!staff && !owner) {
            throw new AccessDeniedException("Accès refusé");
        }
        return studentReader.read(id);
    }

    @CacheEvict(cacheNames = CACHE, key = "#studentId.toString()")
    @Transactional
    public StudentResponse updateMe(UUID studentId, UpdateStudentRequest request) {
        Student student = findStudent(studentId);
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setDateOfBirth(request.dateOfBirth());
        student.setPhone(request.phone());
        return StudentResponse.from(studentRepository.save(student));
    }

    @CacheEvict(cacheNames = CACHE, key = "#studentId.toString()")
    @Transactional
    public StudentResponse submitDossier(UUID studentId) {
        Student student = findStudent(studentId);
        if (student.getDossierStatus() != DossierStatus.INCOMPLETE) {
            throw new ConflictException("INVALID_DOSSIER_STATE",
                    "Le dossier ne peut être soumis que s'il est INCOMPLETE (statut actuel : "
                            + student.getDossierStatus() + ")");
        }
        student.setDossierStatus(DossierStatus.SUBMITTED);
        return StudentResponse.from(studentRepository.save(student));
    }

    @CacheEvict(cacheNames = CACHE, key = "#id.toString()")
    @Transactional
    public StudentResponse setStatus(UUID id, DossierStatusRequest request) {
        if (request.status() != DossierStatus.VALIDATED
                && request.status() != DossierStatus.REJECTED) {
            throw new BadRequestException("status doit valoir VALIDATED ou REJECTED");
        }
        Student student = findStudent(id);
        student.setDossierStatus(request.status());
        student.setDossierComment(request.comment());
        return StudentResponse.from(studentRepository.save(student));
    }

    /** Partie 4 : un étudiant est éligible si son dossier est VALIDATED. */
    @Transactional(readOnly = true)
    public EligibilityResponse eligibility(UUID id) {
        Student student = findStudent(id);
        return new EligibilityResponse(
                student.getId(),
                student.getDossierStatus(),
                student.getDossierStatus() == DossierStatus.VALIDATED);
    }

    private Student findStudent(UUID id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Dossier étudiant introuvable"));
    }
}