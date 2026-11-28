package cm.udo.platform.payment.web;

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
