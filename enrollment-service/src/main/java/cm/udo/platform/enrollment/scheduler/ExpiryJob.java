package cm.udo.platform.enrollment.scheduler;

/*
- ==========================================================================
- ExpiryJob : expiration des inscriptions
- Responsable : Membre C
- ==========================================================================
- ROLE : Rejeter les inscriptions impayees apres 48 h.
 *
- ACTIONS A MENER :
-   1. @Scheduled toutes les 10 minutes : PENDING_PAYMENT expirees donnent REJECTED, places liberees.
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.scheduling.annotation.Scheduled
 */
import cm.udo.platform.enrollment.domain.Course;
import cm.udo.platform.enrollment.domain.Enrollment;
import cm.udo.platform.enrollment.domain.EnrollmentLine;
import cm.udo.platform.enrollment.domain.EnrollmentStatus;
import cm.udo.platform.enrollment.messaging.EnrollmentEventPublisher;
import cm.udo.platform.enrollment.repository.CourseRepository;
import cm.udo.platform.enrollment.repository.EnrollmentLineRepository;
import cm.udo.platform.enrollment.repository.EnrollmentRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiryJob.class);

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentLineRepository enrollmentLineRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentEventPublisher eventPublisher;

    public ExpiryJob(
            EnrollmentRepository enrollmentRepository,
            EnrollmentLineRepository enrollmentLineRepository,
            CourseRepository courseRepository,
            EnrollmentEventPublisher eventPublisher
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentLineRepository = enrollmentLineRepository;
        this.courseRepository = courseRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    @Scheduled(fixedDelayString = "${app.expiry.poll-interval-ms:600000}")
    public void expireUnpaidEnrollments() {
        Instant now = Instant.now();
        List<Enrollment> expiredEnrollments = enrollmentRepository.findExpiredPendingPayments(now);

        if (expiredEnrollments.isEmpty()) {
            return;
        }

        int rejectedCount = 0;
        for (Enrollment enrollment : expiredEnrollments) {
            if (enrollment.getStatus() != EnrollmentStatus.PENDING_PAYMENT) {
                continue;
            }

            releaseSeats(enrollment);
            enrollment.setStatus(EnrollmentStatus.REJECTED);
            enrollmentRepository.save(enrollment);
            rejectedCount++;

            try {
                eventPublisher.publishRejected(enrollment, "Délai de paiement de 48 heures dépassé");
            } catch (RuntimeException ex) {
                log.warn("Échec de publication enrollment.rejected pour l'inscription {}", enrollment.getId(), ex);
            }
        }

        if (rejectedCount > 0) {
            log.info("ExpiryJob : {} inscription(s) expirée(s) rejetée(s) (seuil : {})", rejectedCount, now);
        }
    }

    private void releaseSeats(Enrollment enrollment) {
        List<EnrollmentLine> lines = enrollmentLineRepository.findByEnrollmentId(enrollment.getId());
        if (lines == null || lines.isEmpty()) {
            return;
        }
        for (EnrollmentLine line : lines) {
            Course course = line.getCourse();
            if (course != null) {
                int updatedReserved = Math.max(0, course.getReservedSeats() - 1);
                course.setReservedSeats(updatedReserved);
                courseRepository.save(course);
            }
        }
    }
}