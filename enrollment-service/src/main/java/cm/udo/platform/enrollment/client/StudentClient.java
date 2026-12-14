package cm.udo.platform.enrollment.client;

/*
- ==========================================================================
- StudentClient : appel a student-service
- Responsable : Membre C
- ==========================================================================
- ROLE : GET /internal/students/{id}/eligibility.
 *
- ACTIONS A MENER :
-   1. Appeler avec la cle interne ; reponse {studentId, dossierStatus, eligible}.
-   2. Time-out 2 s / 3 s ; erreur reseau : 503 ou refus de l'inscription (ne pas creer d'inscription sans verification).
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.web.client.RestClient
-   - org.springframework.web.service.annotation.HttpExchange, GetExchange
 */
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ForbiddenException;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ServiceUnavailableException;
import java.time.Duration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@Component
public class StudentClient {

    private static final String INTERNAL_KEY_HEADER = "X-Internal-Api-Key";

    private final RestClient restClient;
    private final String internalApiKey;

    public StudentClient(
            RestClient.Builder restClientBuilder,
            @Value("${services.student.base-url:http://localhost:8081}") String baseUrl,
            @Value("${services.student.internal-key:}") String internalApiKey,
            @Value("${services.student.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${services.student.read-timeout-ms:3000}") int readTimeoutMs
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
        this.internalApiKey = internalApiKey;
    }

    public EligibilityResponse getEligibility(UUID studentId) {
        try {
            EligibilityResponse body = restClient.get()
                    .uri("/internal/students/{id}/eligibility", studentId)
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> {
                        if (internalApiKey != null && !internalApiKey.isBlank()) {
                            headers.set(INTERNAL_KEY_HEADER, internalApiKey);
                        }
                    })
                    .retrieve()
                    .body(EligibilityResponse.class);

            if (body == null) {
                throw new ServiceUnavailableException("Réponse d'éligibilité vide de student-service");
            }
            return body;
        } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized ex) {
            throw new ForbiddenException("Étudiant non éligible ou accès refusé par student-service");
        } catch (HttpClientErrorException ex) {
            throw new ServiceUnavailableException("Erreur client lors de la vérification d'éligibilité : " + ex.getStatusCode());
        } catch (ResourceAccessException | HttpServerErrorException ex) {
            // Timeout, erreur réseau ou 5xx : jamais de création d'inscription sans vérification réussie
            throw new ServiceUnavailableException("student-service indisponible ou en timeout");
        }
    }

    public boolean isValidated(UUID studentId) {
        EligibilityResponse eligibility = getEligibility(studentId);
        return eligibility.eligible()
                && "VALIDATED".equalsIgnoreCase(eligibility.dossierStatus());
    }

    @HttpExchange("/internal/students")
    public interface StudentEligibilityApi {
        @GetExchange("/{id}/eligibility")
        EligibilityResponse checkEligibility(@org.springframework.web.bind.annotation.PathVariable("id") UUID id);
    }

    public record EligibilityResponse(UUID studentId, String dossierStatus, boolean eligible) {
    }
}