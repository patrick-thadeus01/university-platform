package cm.udo.platform.enrollment.service;

/*
 * ==========================================================================
 * EnrollmentServiceTest : tests unitaires
 * ==========================================================================
 * ROLE : Verifier les regles de creation et d'annulation.
 *
 * ACTIONS A MENER :
 *   1. Doublon refuse.
 *   2. Places liberees a l'annulation.
 *   3. Dossier non valide : refus.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.junit.jupiter.api.Test
 *   - org.mockito.Mockito
 */
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-12-12T10:00:00Z");

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private EnrollmentLineRepository enrollmentLineRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private StudentClient studentClient;

    private Clock clock;
    private EnrollmentService enrollmentService;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        enrollmentService = new EnrollmentService(
                enrollmentRepository,
                enrollmentLineRepository,
                courseRepository,
                studentClient,
                clock
        );
    }

    @Test
    void createShouldRefuseWhenStudentNotValidated() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(studentClient.isValidated(studentId)).thenReturn(false);

        assertThrows(
                ForbiddenException.class,
                () -> enrollmentService.create(studentId, "2026-2027", "M1", List.of(courseId))
        );

        verify(enrollmentRepository, never()).save(any());
        verify(courseRepository, never()).findAllById(any());
    }

    @Test
    void createShouldRefuseDuplicateActiveEnrollment() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(studentClient.isValidated(studentId)).thenReturn(true);
        when(enrollmentRepository.existsByStudentIdAndAcademicYearAndStatusIn(
                eq(studentId),
                eq("2026-2027"),
                any(Set.class)
        )).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> enrollmentService.create(studentId, "2026-2027", "M1", List.of(courseId))
        );

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void createShouldReserveSeatsComputeAmountAndSetPendingPayment() {
        UUID studentId = UUID.randomUUID();
        UUID course1Id = UUID.randomUUID();
        UUID course2Id = UUID.randomUUID();

        Course course1 = new Course(course1Id, "DAP 417", "Methodes avancees", "M1", "S1", 6, 50000L, 60, 10);
        Course course2 = new Course(course2Id, "AAS 411", "Architecture et SE", "M1", "S1", 6, 45000L, 50, 5);

        when(studentClient.isValidated(studentId)).thenReturn(true);
        when(enrollmentRepository.existsByStudentIdAndAcademicYearAndStatusIn(
                eq(studentId),
                eq("2026-2027"),
                any(Set.class)
        )).thenReturn(false);
        when(courseRepository.findAllById(List.of(course1Id, course2Id)))
                .thenReturn(List.of(course1, course2));
        when(enrollmentRepository.save(any(Enrollment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(enrollmentLineRepository.save(any(EnrollmentLine.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Enrollment created = enrollmentService.create(
                studentId,
                "2026-2027",
                "M1",
                List.of(course1Id, course2Id)
        );

        assertNotNull(created);
        assertEquals(EnrollmentStatus.PENDING_PAYMENT, created.getStatus());
        assertEquals(95000L, created.getTotalAmount());
        assertEquals(FIXED_NOW.plus(Duration.ofHours(48)), created.getExpiresAt());
        assertEquals(11, course1.getReservedSeats());
        assertEquals(6, course2.getReservedSeats());
        verify(enrollmentLineRepository, org.mockito.Mockito.times(2)).save(any(EnrollmentLine.class));
    }

    @Test
    void cancelShouldReleaseSeatsAndSetCancelledWhenPendingPayment() {
        UUID enrollmentId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        Course course = new Course(UUID.randomUUID(), "DAP 417", "Methodes avancees", "M1", "S1", 6, 50000L, 60, 12);
        Enrollment enrollment = new Enrollment(
                enrollmentId,
                studentId,
                "2026-2027",
                "M1",
                EnrollmentStatus.PENDING_PAYMENT,
                50000L,
                FIXED_NOW.plus(Duration.ofHours(48)),
                0,
                null,
                FIXED_NOW
        );
        EnrollmentLine line = new EnrollmentLine(UUID.randomUUID(), enrollment, course);

        when(enrollmentRepository.findById(enrollmentId)).thenReturn(Optional.of(enrollment));
        when(enrollmentLineRepository.findByEnrollmentId(enrollmentId)).thenReturn(List.of(line));
        when(enrollmentRepository.save(any(Enrollment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Enrollment cancelled = enrollmentService.cancel(enrollmentId, studentId);

        assertEquals(EnrollmentStatus.CANCELLED, cancelled.getStatus());
        assertEquals(11, course.getReservedSeats());
        verify(enrollmentRepository).save(enrollment);
    }

    @Test
    void getByIdShouldThrowForbiddenWhenRequesterIsNotOwner() {
        UUID enrollmentId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherStudentId = UUID.randomUUID();

        Enrollment enrollment = new Enrollment(
                enrollmentId,
                ownerId,
                "2026-2027",
                "M1",
                EnrollmentStatus.PENDING_PAYMENT,
                50000L,
                FIXED_NOW.plus(Duration.ofHours(48)),
                0,
                null,
                FIXED_NOW
        );

        when(enrollmentRepository.findById(enrollmentId)).thenReturn(Optional.of(enrollment));

        assertThrows(
                ForbiddenException.class,
                () -> enrollmentService.getById(enrollmentId, otherStudentId)
        );
    }
}