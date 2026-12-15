package cm.udo.platform.student.service;

import cm.udo.platform.student.repository.StudentRepository;
import cm.udo.platform.student.web.dto.StudentResponse;
import cm.udo.platform.student.web.error.NotFoundException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Lecture brute d'un dossier, mise en cache 10 min.
 * AUCUN contrôle d'accès ici : à n'appeler qu'après avoir vérifié les droits.
 */
@Component
public class StudentReader {
    private final StudentRepository studentRepository;

    public StudentReader(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Cacheable(cacheNames = StudentService.CACHE, key = "#id.toString()")
    @Transactional(readOnly = true)
    public StudentResponse read(UUID id) {
        return studentRepository.findById(id)
                .map(StudentResponse::from)
                .orElseThrow(() -> new NotFoundException("Dossier étudiant introuvable"));
    }

}
