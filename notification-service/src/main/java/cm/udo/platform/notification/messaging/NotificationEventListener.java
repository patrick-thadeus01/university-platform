package cm.udo.platform.notification.messaging;

/*
 * ==========================================================================
 * NotificationEventListener : ecoute des 5 evenements
 * ==========================================================================
 * ROLE : Recevoir les messages et acquitter.
 *
 * ACTIONS A MENER :
 *   1. @RabbitListener sur notification.events.queue ; deserialiser vers la classe locale EventEnvelope.
 *   2. Appeler NotificationService ; acquitter apres succes ; en cas d'erreur : refus vers la file d'erreurs.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.rabbit.annotation.RabbitListener
 *   - com.rabbitmq.client.Channel
 *   - org.springframework.amqp.support.AmqpHeaders
 */
