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
import cm.udo.platform.student.web.dto.DossierStatusRequest;
import cm.udo.platform.student.web.error.BadRequestException;

import cm.udo.platform.student.domain.DossierStatus;
import cm.udo.platform.student.domain.Student;
import cm.udo.platform.student.repository.StudentRepository;
import cm.udo.platform.student.web.dto.StudentResponse;
import cm.udo.platform.student.web.dto.UpdateStudentRequest;
import cm.udo.platform.student.web.error.ConflictException;
import cm.udo.platform.student.web.error.NotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class StudentService {

    public static final String CACHE = "students";

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /** Lecture du dossier de l'étudiant connecté (mise en cache 10 min). */
    @Cacheable(cacheNames = CACHE, key = "#studentId.toString()")
    @Transactional(readOnly = true)
    public StudentResponse getMe(UUID studentId) {
        return StudentResponse.from(findStudent(studentId));
    }

    /** Modification des 4 champs autorisés. Le cache est vidé. */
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

    /** INCOMPLETE -> SUBMITTED, sinon 409. Le cache est vidé. */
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

    private Student findStudent(UUID studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Dossier étudiant introuvable"));
    }
    /** Décision de l'agent de scolarité : VALIDATED ou REJECTED. Le cache de l'étudiant est vidé. */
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
}
