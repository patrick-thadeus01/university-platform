package cm.udo.platform.notification.config;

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
