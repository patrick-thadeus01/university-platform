package cm.udo.platform.enrollment.repository;

/*
 * ==========================================================================
 * CourseRepository : acces aux donnees
 * ==========================================================================
 * ROLE : Depot JPA.
 *
 * ACTIONS A MENER :
 *   1. Etendre JpaRepository<Course, UUID>.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository, Query
 *   - java.util.UUID
 */
import cm.udo.platform.enrollment.domain.Course;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CourseRepository extends JpaRepository<Course, UUID> {
}