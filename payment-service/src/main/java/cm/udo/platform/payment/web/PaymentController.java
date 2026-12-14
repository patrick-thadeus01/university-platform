package cm.udo.platform.payment.web;

import java.time.Instant;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cm.udo.platform.payment.domain.PaymentStatus;
import cm.udo.platform.payment.service.PaymentService;
import cm.udo.platform.payment.web.dto.PaymentResponse;

/*
 * ==========================================================================
 * PaymentController : routes publiques
 * ==========================================================================
 * ROLE : GET /api/payments/me, /{id}, liste filtree.
 *
 * ACTIONS A MENER :
 *   1. me : STUDENT. {id} : proprietaire, FINANCE ou ADMIN (403 sinon). Liste : FINANCE ou ADMIN.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.security.access.prepost.PreAuthorize
 */

// Routes /api/payments : appelées par les utilisateurs via le gateway
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    // GET /api/payments?status=&from=&to=
    // Réservé FINANCE et ADMIN. Les 3 filtres sont facultatifs (required = false).
    // Dates au format 2026-12-01T00:00:00Z
    @GetMapping
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    public List<PaymentResponse> search(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        return service.search(status, from, to).stream()
                .map(PaymentResponse::from)   // entité -> réponse JSON
                .toList();
    }

    // ---------------------------------------------------------------
    // À ACTIVER quand Patrick t'aura dit comment lire le studentId du JWT
    // (il faut une classe CurrentUser). Elles sont en commentaire pour que le projet compile.
    // ---------------------------------------------------------------
    //
    // // GET /api/payments/me : les paiements de l'étudiant connecté
    // @GetMapping("/me")
    // @PreAuthorize("hasRole('STUDENT')")
    // public List<PaymentResponse> mine(Authentication auth) {
    //     return service.listForStudent(CurrentUser.studentId(auth)).stream()
    //             .map(PaymentResponse::from).toList();
    // }
    //
    // // GET /api/payments/{id} : propriétaire, FINANCE ou ADMIN
    // @GetMapping("/{id}")
    // public PaymentResponse one(@PathVariable UUID id, Authentication auth) {
    //     Payment p = service.getById(id);                              // 404 si absent
    //     boolean staff = CurrentUser.hasAnyRole(auth, "ROLE_FINANCE", "ROLE_ADMIN");
    //     boolean owner = p.getStudentId().equals(CurrentUser.studentId(auth));
    //     if (!staff && !owner) {
    //         throw new AccessDeniedException("Accès refusé");          // 403
    //     }
    //     return PaymentResponse.from(p);
    // }

}