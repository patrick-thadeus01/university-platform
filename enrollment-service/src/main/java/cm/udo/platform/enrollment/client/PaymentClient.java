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
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(
            RestClient.Builder restClientBuilder,
            @Value("${services.payment.base-url:http://localhost:8082}") String baseUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    @Retry(name = "paymentClient", fallbackMethod = "chargeFallback")
    @CircuitBreaker(name = "paymentClient", fallbackMethod = "chargeFallback")
    public PaymentOutcome charge(UUID enrollmentId, UUID studentId, long amount, String idempotencyKey) {
        CreatePaymentRequest payload = new CreatePaymentRequest(enrollmentId, studentId, amount);

        try {
            ResponseEntity<PaymentResponse> response = restClient.post()
                    .uri("/internal/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", idempotencyKey)
                    .body(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        throw new HttpClientErrorException(
                                res.getStatusCode(),
                                res.getStatusText(),
                                res.getHeaders(),
                                res.getBody().readAllBytes(),
                                null
                        );
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new HttpServerErrorException(
                                res.getStatusCode(),
                                res.getStatusText(),
                                res.getHeaders(),
                                res.getBody().readAllBytes(),
                                null
                        );
                    })
                    .toEntity(PaymentResponse.class);

            PaymentResponse body = response.getBody();
            if (response.getStatusCode().value() == 202 || body == null || body.status() == null) {
                return PaymentOutcome.PENDING;
            }

            return switch (body.status().toUpperCase()) {
                case "SUCCESS", "SUCCEEDED", "PAID", "CONFIRMED" -> PaymentOutcome.SUCCESS;
                case "FAILED", "DECLINED", "REFUSED" -> PaymentOutcome.FAILED;
                case "PENDING" -> PaymentOutcome.PENDING;
                default -> PaymentOutcome.UNCERTAIN;
            };
        } catch (HttpClientErrorException ex) {
            // 400, 402, 409, etc. : jamais réessayés, interprétés comme refus/échec métier
            return PaymentOutcome.FAILED;
        } catch (ResourceAccessException | HttpServerErrorException ex) {
            // Relancé pour permettre à @Retry / @CircuitBreaker d'intercepter timeout ou 5xx
            throw ex;
        }
    }

    public PaymentOutcome getByEnrollmentId(UUID enrollmentId) {
        try {
            PaymentResponse body = restClient.get()
                    .uri("/internal/payments/by-enrollment/{id}", enrollmentId)
                    .retrieve()
                    .toEntity(PaymentResponse.class)
                    .getBody();

            if (body == null || body.status() == null) {
                return PaymentOutcome.UNCERTAIN;
            }

            return switch (body.status().toUpperCase()) {
                case "SUCCESS", "SUCCEEDED", "PAID", "CONFIRMED" -> PaymentOutcome.SUCCESS;
                case "FAILED", "DECLINED", "REFUSED" -> PaymentOutcome.FAILED;
                case "PENDING" -> PaymentOutcome.PENDING;
                default -> PaymentOutcome.UNCERTAIN;
            };
        } catch (HttpClientErrorException ex) {
            return PaymentOutcome.FAILED;
        } catch (ResourceAccessException | HttpServerErrorException ex) {
            return PaymentOutcome.UNCERTAIN;
        }
    }

    @SuppressWarnings("unused")
    private PaymentOutcome chargeFallback(
            UUID enrollmentId,
            UUID studentId,
            long amount,
            String idempotencyKey,
            Throwable throwable
    ) {
        return PaymentOutcome.UNCERTAIN;
    }

    public enum PaymentOutcome {
        SUCCESS,
        FAILED,
        PENDING,
        UNCERTAIN
    }

    public record CreatePaymentRequest(UUID enrollmentId, UUID studentId, long amount) {
    }

    public record PaymentResponse(UUID paymentId, String status) {
    }
}