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
