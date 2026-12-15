package cm.udo.platform.student.repository;

/*
 * ==========================================================================
 * StudentRepository : acces aux profils
 * ==========================================================================
 * ROLE : Depot JPA de Student.
 *
 * ACTIONS A MENER :
 *   1. Etendre JpaRepository<Student, UUID>.
 *   2. Methodes : trouver par userId.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository
 *   - java.util.Optional, UUID
 */
import cm.udo.platform.student.domain.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByUserId(UUID userId);
    boolean existsByMatricule(String matricule);
}
