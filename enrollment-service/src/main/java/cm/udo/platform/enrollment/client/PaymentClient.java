package cm.udo.platform.enrollment.client;

/*
 * ==========================================================================
 * PaymentClient : appel a payment-service
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : POST /internal/payments et GET /internal/payments/by-enrollment/{id}.
 *
 * ACTIONS A MENER :
 *   1. POST avec l'en-tete Idempotency-Key = currentPaymentKey.
 *   2. Retry (Resilience4j, instance paymentClient) : 3 appels au total, attentes 500 ms puis 1 s avec alea ; UNIQUEMENT sur time-out ou 5xx (ResourceAccessException, HttpServerErrorException).
 *   3. Ne JAMAIS reessayer apres 400, 402 ou 409.
 *   4. Circuit breaker OPTIONNEL : ajouter @CircuitBreaker(name = "paymentClient") ; circuit ouvert : traiter comme PAYMENT_UNCERTAIN.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.client.RestClient, ResourceAccessException, HttpServerErrorException
 *   - io.github.resilience4j.retry.annotation.Retry
 *   - io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Le retry exige spring-boot-starter-aop (deja present) : appeler la methode depuis un AUTRE bean, pas depuis la meme classe.
 */
