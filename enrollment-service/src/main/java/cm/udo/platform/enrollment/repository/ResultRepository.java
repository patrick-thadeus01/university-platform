package cm.udo.platform.enrollment.repository;

/*
 * ==========================================================================
 * ResultRepository : acces aux donnees
 * ==========================================================================
 * ROLE : Depot JPA.
 *
 * ACTIONS A MENER :
 *   1. Etendre JpaRepository<Result, UUID>.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository, Query
 *   - java.util.UUID
 */
import com.university.enrollment.domain.Result;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ResultRepository extends JpaRepository<Result, UUID> {
}