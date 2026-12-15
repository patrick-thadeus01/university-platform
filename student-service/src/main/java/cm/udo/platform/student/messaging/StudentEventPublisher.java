package cm.udo.platform.student.messaging;

/*
 * ==========================================================================
 * StudentEventPublisher : publication de student.registered
 * ==========================================================================
 * ROLE : Envoyer l'evenement de bienvenue.
 *
 * ACTIONS A MENER :
 *   1. Construire l'enveloppe {eventId, eventType, occurredAt, correlationId, payload} (Referentiel 1.5).
 *   2. Publier sur university.events avec la cle student.registered, message persistant.
 *   3. Payload : studentId, email, fullName.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.rabbit.core.RabbitTemplate
 *   - org.springframework.stereotype.Component
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Evolution optionnelle : table outbox_events (decrite dans le document), sinon publication directe.
 */
import cm.udo.platform.student.config.CorrelationIdFilter;
import cm.udo.platform.student.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StudentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(StudentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public StudentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /** Ne lève jamais d'exception : une panne de RabbitMQ ne doit pas annuler une inscription. */
    public void publishStudentRegistered(UUID studentId, String email, String fullName) {
        try {
            StudentRegisteredEvent event = StudentRegisteredEvent.of(
                    studentId, email, fullName, CorrelationIdFilter.current());

            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE,
                    StudentRegisteredEvent.TYPE,
                    event,
                    message -> {
                        message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return message;
                    },
                    new CorrelationData(event.eventId().toString()));

            log.info("Événement {} publié (eventId={}, studentId={})",
                    StudentRegisteredEvent.TYPE, event.eventId(), studentId);
        } catch (RuntimeException e) {
            log.error("Échec de publication de {} pour l'étudiant {}",
                    StudentRegisteredEvent.TYPE, studentId, e);
        }
    }
}
