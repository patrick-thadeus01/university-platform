package cm.udo.platform.enrollment.repository;

/*
 * ==========================================================================
 * EnrollmentRepository : acces aux donnees
 * ==========================================================================
 * ROLE : Depot JPA.
 *
 * ACTIONS A MENER :
 *   1. Etendre JpaRepository<Enrollment, UUID>.
 *   2. Methodes : par studentId ; doublon (studentId + academicYear + statut actif) ; PAYMENT_UNCERTAIN plus anciennes qu'une date ; PENDING_PAYMENT expirees.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository, Query
 *   - java.util.UUID
 */
import com.university.enrollment.domain.Enrollment;
import com.university.enrollment.domain.EnrollmentStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    List<Enrollment> findByStudentId(UUID studentId);

    boolean existsByStudentIdAndAcademicYearAndStatusIn(
            UUID studentId,
            String academicYear,
            Collection<EnrollmentStatus> statuses
    );

    @Query("""
            SELECT e FROM Enrollment e
            WHERE e.status = com.university.enrollment.domain.EnrollmentStatus.PAYMENT_UNCERTAIN
              AND e.updatedAt < :cutoff
            """)
    List<Enrollment> findUncertainOlderThan(@Param("cutoff") Instant cutoff);

    @Query("""
            SELECT e FROM Enrollment e
            WHERE e.status = com.university.enrollment.domain.EnrollmentStatus.PENDING_PAYMENT
              AND e.expiresAt < :now
            """)
    List<Enrollment> findExpiredPendingPayments(@Param("now") Instant now);
}