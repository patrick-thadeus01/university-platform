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
