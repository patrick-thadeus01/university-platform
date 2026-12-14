package cm.udo.platform.notification.config;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * ==========================================================================
 * RabbitConfig : declaration RabbitMQ (consommateur)
 * ==========================================================================
 * ROLE : File des notifications liee aux 3 familles d'evenements.
 *
 * ACTIONS A MENER :
 *   1. Declarer notification.events.queue liee a student.*, payment.* et enrollment.*, avec sa file d'erreurs notification.events.dlq.
 *   2. Acquittement manuel (AcknowledgeMode.MANUAL) ; reprises limitees puis file d'erreurs.
 *   3. Type mapper INFERRED : desérialiser vers les classes LOCALES.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.core.Queue, QueueBuilder, Binding, BindingBuilder, TopicExchange
 *   - org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ne pas importer les classes d'evenements des autres services.
 */

@Configuration
public class RabbitConfig {

    // Noms partagés avec les autres services (voir docs/contracts/events.md)
    public static final String EXCHANGE = "university.events";
    public static final String QUEUE = "notification.events.queue";
    public static final String DLQ = "notification.events.dlq";

    // Reprises limitées : 3 essais, pause de 500 ms puis 1 s (utilisé par NotificationEventListener)
    public static final int MAX_ATTEMPTS = 3;
    public static final long BACKOFF_MS = 500;

    // L'exchange commun (topic, durable). Déclaré à l'identique dans chaque service.
    @Bean
    public TopicExchange universityEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);   // durable = true, autoDelete = false
    }

    // Notre file. Un message refusé (nack sans remise en file) est redirigé vers la file d'erreurs :
    // "" = exchange par défaut, et la clé de routage = nom de la file d'erreurs.
    @Bean
    public Queue notificationEventsQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(DLQ)
                .build();
    }

    // La file d'erreurs : on y retrouve les messages impossibles à traiter
    @Bean
    public Queue notificationEventsDlq() {
        return QueueBuilder.durable(DLQ).build();
    }

    // Les 3 familles d'événements qui nous intéressent (* = un seul mot : student.registered...)
    @Bean
    public Binding studentBinding() {
        return BindingBuilder.bind(notificationEventsQueue()).to(universityEventsExchange()).with("student.*");
    }

    @Bean
    public Binding paymentBinding() {
        return BindingBuilder.bind(notificationEventsQueue()).to(universityEventsExchange()).with("payment.*");
    }

    @Bean
    public Binding enrollmentBinding() {
        return BindingBuilder.bind(notificationEventsQueue()).to(universityEventsExchange()).with("enrollment.*");
    }

    // JSON <-> objets Java. INFERRED : le type est déduit du paramètre de la méthode du listener
    // (donc notre EventEnvelope LOCAL), et on ignore l'en-tête qui nomme la classe de l'autre service.
    @Bean
    public MessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    // Réglages du listener : acquittement MANUEL (c'est NOUS qui disons "bien reçu" après succès)
    // et defaultRequeueRejected = false (un message refusé n'est jamais remis en boucle).
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);   // reprend application.yml et le convertisseur JSON
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}