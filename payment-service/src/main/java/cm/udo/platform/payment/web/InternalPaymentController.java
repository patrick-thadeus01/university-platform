package cm.udo.platform.payment.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cm.udo.platform.payment.service.PaymentService;
import cm.udo.platform.payment.web.dto.CreatePaymentRequest;
import cm.udo.platform.payment.web.dto.PaymentResponse;
import jakarta.validation.Valid;

/*
 * ==========================================================================
 * InternalPaymentController : routes internes
 * ==========================================================================
 * ROLE : POST /internal/payments et GET /internal/payments/by-enrollment/{enrollmentId}.
 *
 * ACTIONS A MENER :
 *   1. POST : lire l'en-tete Idempotency-Key (obligatoire, sinon 400) ; codes 201, 200, 409, 400.
 *   2. GET : dernier paiement de l'inscription ; 200 ou 404.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.*
 *   - org.springframework.http.ResponseEntity
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Route non exposee par le gateway.
 */

// Routes /internal/** : réservées aux appels entre services (clé X-Internal-Key)
// Rôle du contrôleur : recevoir, appeler le service, choisir le code HTTP. RIEN d'autre.
@RestController
@RequestMapping("/internal/payments")
public class InternalPaymentController {

    private final PaymentService service;

    public InternalPaymentController(PaymentService service) {
        this.service = service;
    }

    // POST /internal/payments  (appelé par enrollment-service)
    @PostMapping
    public ResponseEntity<PaymentResponse> create(
            @RequestHeader("Idempotency-Key") String key,      // clé envoyée dans l'en-tête
            @Valid @RequestBody CreatePaymentRequest request) { // @Valid = vérifie les @NotNull...

        // En-tête présent mais vide : on refuse
        if (key.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key obligatoire");
        }

        // Toute la logique est dans le service
        PaymentService.ResultatPaiement res = service.traiterPaiement(request.toDemande(), key);

        // Nouveau paiement = 201 Created ; rejeu de la même clé = 200 OK
        HttpStatus status = res.estNouveau() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(PaymentResponse.from(res.paiement()));
    }

    // GET /internal/payments/by-enrollment/{id}  (sert à la réconciliation)
    @GetMapping("/by-enrollment/{enrollmentId}")
    public PaymentResponse byEnrollment(@PathVariable UUID enrollmentId) {
        // 404 automatique si le service lance NotFoundException
        return PaymentResponse.from(service.getByEnrollment(enrollmentId));
    }
}