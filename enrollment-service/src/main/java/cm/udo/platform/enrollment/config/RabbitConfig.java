package cm.udo.platform.enrollment.config;

/*
 * ==========================================================================
 * RabbitConfig : declaration RabbitMQ (producteur et consommateur)
 * ==========================================================================
 * ROLE : Exchange commun, file des evenements de paiement et file d'erreurs.
 *
 * ACTIONS A MENER :
 *   1. Declarer l'exchange topic university.events (identique aux autres services).
 *   2. Declarer la file enrollment.payment-events.queue liee a payment.* et sa file d'erreurs enrollment.payment-events.dlq (dead-letter).
 *   3. Declarer le MessageConverter JSON ; cote consommateur : type mapper en mode INFERRED pour desérialiser vers la classe LOCALE.
 *   4. Acquittement : AUTO avec reprises limitees (3), puis envoi vers la file d'erreurs.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.core.Queue, QueueBuilder, Binding, BindingBuilder, TopicExchange
 *   - org.springframework.amqp.support.converter.Jackson2JsonMessageConverter, DefaultJackson2JavaTypeMapper
 *   - org.springframework.amqp.rabbit.core.RabbitTemplate
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Spring AMQP ajoute l'en-tete __TypeId__ avec le nom de la classe de l'emetteur : le consommateur ne la connait pas. Utiliser TypePrecedence.INFERRED.
 */
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.interceptor.RetryOperationsInterceptor;

@Configuration
public class RabbitConfig {

    public static final String EVENTS_EXCHANGE = "university.events";
    public static final String PAYMENT_EVENTS_QUEUE = "enrollment.payment-events.queue";
    public static final String PAYMENT_EVENTS_DLQ = "enrollment.payment-events.dlq";
    public static final String PAYMENT_ROUTING_PATTERN = "payment.*";

    private static final String DLX_EXCHANGE = "enrollment.payment-events.dlx";
    private static final String DLQ_ROUTING_KEY = "payment.dlq";

    @Bean
    public TopicExchange universityEventsExchange() {
        return new TopicExchange(EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange paymentDeadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue paymentEventsQueue() {
        return QueueBuilder.durable(PAYMENT_EVENTS_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue paymentEventsDlq() {
        return QueueBuilder.durable(PAYMENT_EVENTS_DLQ).build();
    }

    @Bean
    public Binding paymentEventsBinding(Queue paymentEventsQueue, TopicExchange universityEventsExchange) {
        return BindingBuilder.bind(paymentEventsQueue)
                .to(universityEventsExchange)
                .with(PAYMENT_ROUTING_PATTERN);
    }

    @Bean
    public Binding paymentEventsDlqBinding(Queue paymentEventsDlq, DirectExchange paymentDeadLetterExchange) {
        return BindingBuilder.bind(paymentEventsDlq)
                .to(paymentDeadLetterExchange)
                .with(DLQ_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter converter
    ) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public RetryOperationsInterceptor paymentRetryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .maxAttempts(3)
                .backOffOptions(500L, 2.0, 5000L)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter converter,
            RetryOperationsInterceptor paymentRetryInterceptor
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setAdviceChain(paymentRetryInterceptor);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}