package cm.udo.platform.payment.config;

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
