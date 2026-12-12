package cm.udo.platform.enrollment.web;

/*
- ==========================================================================
- EnrollmentController : inscriptions
- ==========================================================================
- ROLE : POST /api/enrollments, GET me et {id}, POST {id}/pay, DELETE {id}.
 *
- ACTIONS A MENER :
-   1. Codes selon le Referentiel 1.4 : 201/400/403/409 (creation) ; 200/202/402/403/404/409 (pay) ; 204/409 (annulation).
-   2. Deleguer a EnrollmentService et PaymentOrchestrationService.
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.web.bind.annotation.*
-   - org.springframework.security.access.prepost.PreAuthorize
-   - jakarta.validation.Valid
 */
import cm.udo.platform.enrollment.domain.Enrollment;
import cm.udo.platform.enrollment.domain.EnrollmentStatus;
import cm.udo.platform.enrollment.security.JwtAuthFilter.JwtService.JwtClaims;
import cm.udo.platform.enrollment.service.EnrollmentService;
import cm.udo.platform.enrollment.service.PaymentOrchestrationService;
import cm.udo.platform.enrollment.service.PaymentOrchestrationService.PayResult;
import cm.udo.platform.enrollment.web.dto.CreateEnrollmentRequest;
import cm.udo.platform.enrollment.web.dto.EnrollmentResponse;
import cm.udo.platform.enrollment.web.dto.PayRequest;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.UnauthorizedException;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final PaymentOrchestrationService paymentOrchestrationService;

    public EnrollmentController(
            EnrollmentService enrollmentService,
            PaymentOrchestrationService paymentOrchestrationService
    ) {
        this.enrollmentService = enrollmentService;
        this.paymentOrchestrationService = paymentOrchestrationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentResponse> createEnrollment(
            @Valid @RequestBody CreateEnrollmentRequest request,
            Authentication authentication
    ) {
        UUID studentId = extractStudentId(authentication);
        Enrollment created = enrollmentService.create(
                studentId,
                request.academicYear(),
                request.level(),
                request.courseIds()
        );
        EnrollmentResponse body = toResponse(created);
        URI location = URI.create("/api/enrollments/" + created.getId());
        return ResponseEntity.created(location).body(body);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<EnrollmentResponse>> getMyEnrollments(Authentication authentication) {
        UUID studentId = extractStudentId(authentication);
        List<EnrollmentResponse> enrollments = enrollmentService.listByStudent(studentId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'REGISTRAR')")
    public ResponseEntity<EnrollmentResponse> getEnrollmentById(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID requesterStudentId = extractStudentId(authentication);
        Enrollment enrollment = enrollmentService.getById(id, requesterStudentId);
        return ResponseEntity.ok(toResponse(enrollment));
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentResponse> payEnrollment(
            @PathVariable UUID id,
            @RequestBody(required = false) PayRequest request,
            Authentication authentication
    ) {
        UUID requesterStudentId = extractStudentId(authentication);
        PayResult result = paymentOrchestrationService.pay(id, requesterStudentId);
        Enrollment enrollment = result.enrollment();
        HttpStatus status = (enrollment.getStatus() == EnrollmentStatus.PAYMENT_UNCERTAIN)
                ? HttpStatus.ACCEPTED
                : HttpStatus.OK;
        return ResponseEntity.status(status).body(toResponse(enrollment));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'REGISTRAR')")
    public ResponseEntity<Void> cancelEnrollment(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID requesterStudentId = extractStudentId(authentication);
        enrollmentService.cancel(id, requesterStudentId);
        return ResponseEntity.noContent().build();
    }

    private UUID extractStudentId(Authentication authentication) {
        if (authentication == null) {
            throw new UnauthorizedException("Authentification requise");
        }
        Object details = authentication.getDetails();
        if (details instanceof UUID studentId) {
            return studentId;
        }
        if (details instanceof String detailsStr && !detailsStr.isBlank()) {
            try {
                return UUID.fromString(detailsStr.trim());
            } catch (IllegalArgumentException ignored) {
                // fallback ci-dessous
            }
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtClaims claims && claims.studentId() != null) {
            return claims.studentId();
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Identifiant étudiant absent ou invalide dans le jeton");
        }
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStatus(),
                BigDecimal.valueOf(enrollment.getTotalAmount()),
                enrollment.getPaymentAttempts()
        );
    }
}