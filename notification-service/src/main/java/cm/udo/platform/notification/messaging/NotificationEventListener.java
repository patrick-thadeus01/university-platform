package cm.udo.platform.notification.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import com.rabbitmq.client.Channel;

import cm.udo.platform.notification.config.RabbitConfig;
import cm.udo.platform.notification.service.NotificationService;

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


// Reçoit les messages de la file notification.events.queue.
// Rôle : appeler le service, puis dire à RabbitMQ "bien reçu" (ack) ou "refusé" (nack).
@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Le message JSON est converti en EventEnvelope (classe locale, grâce au type mapper INFERRED).
    // deliveryTag = numéro du message, nécessaire pour l'acquitter.
    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onEvent(EventEnvelope event, Channel channel,
                        @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws java.io.IOException {

        // Met le correlationId dans les logs : toute la suite de cette méthode le portera
        if (event != null && event.correlationId() != null) {
            MDC.put("correlationId", event.correlationId());
        }
        try {
            handleWithRetries(event);
            channel.basicAck(deliveryTag, false);        // succès : on retire le message de la file
        } catch (Exception e) {
            log.error("Evenement {} impossible a traiter : envoi vers la file d'erreurs",
                    event != null ? event.eventId() : null, e);
            // requeue = false : le message n'est pas remis en file, il part dans notification.events.dlq
            channel.basicNack(deliveryTag, false, false);
        } finally {
            MDC.remove("correlationId");                 // nettoyage obligatoire
        }
    }

    // Essaie jusqu'à MAX_ATTEMPTS fois (3), avec une pause qui s'allonge entre chaque essai.
    private void handleWithRetries(EventEnvelope event) {
        for (int attempt = 1; ; attempt++) {
            try {
                notificationService.handle(event);
                return;                                   // réussi : on sort
            } catch (IllegalArgumentException e) {
                throw e;                                  // événement invalide : réessayer ne servirait à rien
            } catch (DataIntegrityViolationException e) {
                // Deux copies du même événement traitées en même temps : l'autre a gagné, c'est un doublon
                log.info("Evenement {} deja traite par un autre thread : ignore", event.eventId());
                return;
            } catch (RuntimeException e) {
                if (attempt >= RabbitConfig.MAX_ATTEMPTS) {
                    throw e;                              // dernier essai raté : on abandonne
                }
                log.warn("Essai {}/{} echoue ({}) : nouvel essai", attempt, RabbitConfig.MAX_ATTEMPTS, e.getMessage());
                try {
                    Thread.sleep(RabbitConfig.BACKOFF_MS * attempt);   // 500 ms, puis 1 s
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }
}