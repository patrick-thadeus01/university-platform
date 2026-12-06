package cm.udo.platform.enrollment.web;

/*
 * ==========================================================================
 * EnrollmentController : inscriptions
 * ==========================================================================
 * ROLE : POST /api/enrollments, GET me et {id}, POST {id}/pay, DELETE {id}.
 *
 * ACTIONS A MENER :
 *   1. Codes selon le Referentiel 1.4 : 201/400/403/409 (creation) ; 200/202/402/403/404/409 (pay) ; 204/409 (annulation).
 *   2. Deleguer a EnrollmentService et PaymentOrchestrationService.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.*
 *   - org.springframework.security.access.prepost.PreAuthorize
 *   - jakarta.validation.Valid
 */
import cm.udo.platform.enrollment.service.EnrollmentService;
import cm.udo.platform.enrollment.service.PaymentOrchestrationService;
import cm.udo.platform.enrollment.web.dto.CreateEnrollmentRequest;
import cm.udo.platform.enrollment.web.dto.EnrollmentResponse;
import cm.udo.platform.enrollment.web.dto.PayRequest;
import jakarta.validation.Valid;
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
        EnrollmentResponse created = enrollmentService.createEnrollment(request, authentication);
        URI location = URI.create("/api/enrollments/" + created.enrollmentId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<EnrollmentResponse>> getMyEnrollments(Authentication authentication) {
        List<EnrollmentResponse> enrollments = enrollmentService.getMyEnrollments(authentication);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'REGISTRAR')")
    public ResponseEntity<EnrollmentResponse> getEnrollmentById(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        EnrollmentResponse enrollment = enrollmentService.getEnrollmentById(id, authentication);
        return ResponseEntity.ok(enrollment);
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentResponse> payEnrollment(
            @PathVariable UUID id,
            @Valid @RequestBody PayRequest request,
            Authentication authentication
    ) {
        EnrollmentResponse result = paymentOrchestrationService.pay(id, request, authentication);
        HttpStatus status = switch (result.status()) {
            case PAYMENT_UNCERTAIN -> HttpStatus.ACCEPTED;
            default -> HttpStatus.OK;
        };
        return ResponseEntity.status(status).body(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'REGISTRAR')")
    public ResponseEntity<Void> cancelEnrollment(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        enrollmentService.cancelEnrollment(id, authentication);
        return ResponseEntity.noContent().build();
    }
}