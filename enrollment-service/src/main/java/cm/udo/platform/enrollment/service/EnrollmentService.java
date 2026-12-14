package cm.udo.platform.enrollment.service;

/*
- ==========================================================================
- EnrollmentService : creation et annulation
- Responsable : Membre C
- ==========================================================================
- ROLE : Regles metier de l'inscription.
 *
- ACTIONS A MENER :
-   1. create : verifier l'eligibilite via StudentClient (403 si dossier non VALIDATED), refuser le doublon (409), reserver les places (409 SEATS_UNAVAILABLE), calculer le montant, statut PENDING_PAYMENT, expiration a 48 h.
-   2. cancel : seulement si PENDING_PAYMENT (sinon 409) ; liberer les places.
-   3. Controle du proprietaire a chaque lecture (studentId du jeton).
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.stereotype.Service
-   - org.springframework.transaction.annotation.Transactional
-   - org.springframework.cache.annotation.CacheEvict
 *
- ATTENTION (eviter les conflits et les erreurs) :
-   - Tout dans UNE transaction : reservation des places et creation de l'inscription.
 */
import cm.udo.platform.enrollment.client.StudentClient;
import cm.udo.platform.enrollment.domain.Course;
import cm.udo.platform.enrollment.domain.Enrollment;
import cm.udo.platform.enrollment.domain.EnrollmentLine;
import cm.udo.platform.enrollment.domain.EnrollmentStatus;
import cm.udo.platform.enrollment.repository.CourseRepository;
import cm.udo.platform.enrollment.repository.EnrollmentLineRepository;
import cm.udo.platform.enrollment.repository.EnrollmentRepository;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ConflictException;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ForbiddenException;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.NotFoundException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private static final Set<EnrollmentStatus> ACTIVE_STATUSES = EnumSet.of(
            EnrollmentStatus.PENDING_PAYMENT,
            EnrollmentStatus.PAYMENT_UNCERTAIN,
            EnrollmentStatus.CONFIRMED
    );

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentLineRepository enrollmentLineRepository;
    private final CourseRepository courseRepository;
    private final StudentClient studentClient;
    private final Clock clock;

    @Autowired
    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            EnrollmentLineRepository enrollmentLineRepository,
            CourseRepository courseRepository,
            StudentClient studentClient
    ) {
        this(
                enrollmentRepository,
                enrollmentLineRepository,
                courseRepository,
                studentClient,
                Clock.systemUTC()
        );
    }

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            EnrollmentLineRepository enrollmentLineRepository,
            CourseRepository courseRepository,
            StudentClient studentClient,
            Clock clock
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentLineRepository = enrollmentLineRepository;
        this.courseRepository = courseRepository;
        this.studentClient = studentClient;
        this.clock = clock;
    }

    @Transactional
    @CacheEvict(value = "courses", allEntries = true)
    public Enrollment create(UUID studentId, String academicYear, String level, List<UUID> courseIds) {
        if (!studentClient.isValidated(studentId)) {
            throw new ForbiddenException("Dossier étudiant non VALIDATED");
        }

        if (enrollmentRepository.existsByStudentIdAndAcademicYearAndStatusIn(studentId, academicYear, ACTIVE_STATUSES)) {
            throw new ConflictException("Une inscription active existe déjà pour cette année académique");
        }

        List<Course> courses = courseRepository.findAllById(courseIds);
        if (courses.size() != courseIds.size()) {
            throw new NotFoundException("Une ou plusieurs UE sont introuvables");
        }

        long totalAmount = 0L;
        for (Course course : courses) {
            if (!course.hasAvailableSeats(1)) {
                throw new ConflictException("SEATS_UNAVAILABLE pour l'UE " + course.getCode());
            }
            course.reserveSeats(1);
            totalAmount += course.getFee();
        }

        Instant now = Instant.now(clock);
        Enrollment enrollment = new Enrollment(
                UUID.randomUUID(),
                studentId,
                academicYear,
                level,
                EnrollmentStatus.PENDING_PAYMENT,
                totalAmount,
                now.plus(Duration.ofHours(48)),
                0,
                null,
                now
        );

        Enrollment saved = enrollmentRepository.save(enrollment);

        for (Course course : courses) {
            EnrollmentLine line = new EnrollmentLine(UUID.randomUUID(), saved, course);
            enrollmentLineRepository.save(line);
        }

        return saved;
    }

    @Transactional
    @CacheEvict(value = "courses", allEntries = true)
    public Enrollment cancel(UUID enrollmentId, UUID requesterStudentId) {
        Enrollment enrollment = getOwnedEnrollment(enrollmentId, requesterStudentId);

        if (enrollment.getStatus() != EnrollmentStatus.PENDING_PAYMENT) {
            throw new ConflictException("Seule une inscription PENDING_PAYMENT peut être annulée");
        }

        List<EnrollmentLine> lines = enrollmentLineRepository.findByEnrollmentId(enrollment.getId());
        for (EnrollmentLine line : lines) {
            line.getCourse().releaseSeats(1);
        }

        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        return enrollmentRepository.save(enrollment);
    }

    @Transactional(readOnly = true)
    public Enrollment getById(UUID enrollmentId, UUID requesterStudentId) {
        return getOwnedEnrollment(enrollmentId, requesterStudentId);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> listByStudent(UUID studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    private Enrollment getOwnedEnrollment(UUID enrollmentId, UUID requesterStudentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new NotFoundException("Inscription introuvable"));
        if (!enrollment.getStudentId().equals(requesterStudentId)) {
            throw new ForbiddenException("Accès interdit à cette inscription");
        }
        return enrollment;
    }
}