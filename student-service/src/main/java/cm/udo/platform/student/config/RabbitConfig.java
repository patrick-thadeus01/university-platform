package cm.udo.platform.student.config;

/*
 * ==========================================================================
 * RabbitConfig : declaration RabbitMQ (producteur)
 * ==========================================================================
 * ROLE : Declarer l'exchange des evenements et envoyer des messages persistants avec confirmation.
 *
 * ACTIONS A MENER :
 *   1. Declarer l'exchange topic durable university.events (identique dans tous les services).
 *   2. Declarer le MessageConverter JSON (Jackson2JsonMessageConverter) et le brancher sur RabbitTemplate.
 *   3. Activer les confirmations d'envoi (deja dans application.yml : publisher-confirm-type) et envoyer en mode PERSISTENT.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.core.TopicExchange, ExchangeBuilder
 *   - org.springframework.amqp.rabbit.core.RabbitTemplate
 *   - org.springframework.amqp.support.converter.Jackson2JsonMessageConverter, MessageConverter
 *   - org.springframework.amqp.rabbit.connection.ConnectionFactory
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Nom exact de l'exchange : university.events (Referentiel 1.5).
 */
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "university.events";

    private static final Logger log = LoggerFactory.getLogger(RabbitConfig.class);

    /**
     * Exchange de type topic, durable : identique dans tous les services.
     */
    @Bean
    public TopicExchange universityEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    /**
     * Messages en JSON, dates au format texte ISO (2026-12-11T10:15:30Z).
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(mapper);
    }

    /**
     * Confirmations d'envoi et détection des messages non routés.
     */
    @Bean
    public RabbitTemplateCustomizer rabbitTemplateCustomizer() {
        return template -> {
            template.setMandatory(true);
            template.setConfirmCallback((correlation, ack, cause) -> {
                String id = correlation != null ? correlation.getId() : "?";
                if (ack) {
                    log.debug("Message {} confirmé par RabbitMQ", id);
                } else {
                    log.error("Message {} REFUSÉ par RabbitMQ : {}", id, cause);
                }
            });
            template.setReturnsCallback(returned -> log.warn(
                    "Message non routé (aucune file liée) : clé {}, raison {}",
                    returned.getRoutingKey(), returned.getReplyText()));
        };
    }
}
