package cm.udo.platform.enrollment.config;

/*
 * ==========================================================================
 * RestClientConfig : clients HTTP vers student et payment
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Deux RestClient avec time-out distincts.
 *
 * ACTIONS A MENER :
 *   1. Construire les clients a partir du RestClient.Builder fourni par Spring (necessaire pour la propagation des traces).
 *   2. student : connexion 2 s, reponse 3 s. payment : connexion 2 s, reponse 5 s (valeurs dans app.clients.*).
 *   3. Ajouter l'en-tete X-Internal-Key et recopier X-Correlation-Id (intercepteur).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.client.RestClient
 *   - org.springframework.http.client.JdkClientHttpRequestFactory, ClientHttpRequestInterceptor
 *   - java.net.http.HttpClient
 *   - java.time.Duration
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Time-out obligatoire : sans lui un service lent bloque tous les appels.
 */
import cm.udo.platform.enrollment.security.CorrelationIdFilter;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    public static final String INTERNAL_KEY_HEADER = "X-Internal-Key";

    @Bean
    public ClientHttpRequestInterceptor internalAndCorrelationInterceptor(
            @Value("${app.internal-api-key:}") String internalApiKey
    ) {
        return (request, body, execution) -> {
            if (internalApiKey != null && !internalApiKey.isBlank()
                    && !request.getHeaders().containsKey(INTERNAL_KEY_HEADER)) {
                request.getHeaders().set(INTERNAL_KEY_HEADER, internalApiKey);
            }

            if (!request.getHeaders().containsKey(CorrelationIdFilter.HEADER_NAME)) {
                request.getHeaders().set(
                        CorrelationIdFilter.HEADER_NAME,
                        CorrelationIdFilter.currentCorrelationId()
                );
            }

            return execution.execute(request, body);
        };
    }

    @Bean("studentRestClient")
    public RestClient studentRestClient(
            RestClient.Builder restClientBuilder,
            ClientHttpRequestInterceptor internalAndCorrelationInterceptor,
            @Value("${app.clients.student.base-url:http://localhost:8081}") String baseUrl,
            @Value("${app.clients.student.connect-timeout:2s}") Duration connectTimeout,
            @Value("${app.clients.student.read-timeout:3s}") Duration readTimeout
    ) {
        return buildClient(
                restClientBuilder,
                internalAndCorrelationInterceptor,
                baseUrl,
                connectTimeout,
                readTimeout
        );
    }

    @Bean("paymentRestClient")
    public RestClient paymentRestClient(
            RestClient.Builder restClientBuilder,
            ClientHttpRequestInterceptor internalAndCorrelationInterceptor,
            @Value("${app.clients.payment.base-url:http://localhost:8082}") String baseUrl,
            @Value("${app.clients.payment.connect-timeout:2s}") Duration connectTimeout,
            @Value("${app.clients.payment.read-timeout:5s}") Duration readTimeout
    ) {
        return buildClient(
                restClientBuilder,
                internalAndCorrelationInterceptor,
                baseUrl,
                connectTimeout,
                readTimeout
        );
    }

    private RestClient buildClient(
            RestClient.Builder restClientBuilder,
            ClientHttpRequestInterceptor interceptor,
            String baseUrl,
            Duration connectTimeout,
            Duration readTimeout
    ) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);

        return restClientBuilder.clone()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(interceptor)
                .build();
    }
}