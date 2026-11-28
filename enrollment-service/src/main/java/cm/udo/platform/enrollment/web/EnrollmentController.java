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
