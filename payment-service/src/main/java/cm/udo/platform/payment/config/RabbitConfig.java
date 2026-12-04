package cm.udo.platform.payment.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * ==========================================================================
 * RabbitConfig : declaration RabbitMQ (producteur)
 * ==========================================================================
 * ROLE : Exchange commun et envoi persistant.
 *
 * ACTIONS A MENER :
 *   1. Declarer l'exchange topic university.events.
 *   2. MessageConverter JSON ; envoi PERSISTENT avec confirmations.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.core.TopicExchange
 *   - org.springframework.amqp.rabbit.core.RabbitTemplate
 *   - org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
 */

@Configuration 
public class RabbitConfig {

    public static final String EXCHANGE = "payment.exchange";

    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}