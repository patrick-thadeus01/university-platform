package cm.udo.platform.enrollment.messaging;

/*
 * ==========================================================================
 * EnrollmentEventPublisher : publication enrollment.confirmed / enrollment.rejected
 * Responsable : Membre C
 * ==========================================================================
 * ROLE : Notifier la fin du processus.
 *
 * ACTIONS A MENER :
 *   1. Enveloppe standard ; payload : studentId, email, fullName, enrollmentId, academicYear, level, montant ou motif.
 *   2. Les informations email et nom viennent du jeton / de l'appel eligibilite : prevoir de les conserver dans Enrollment.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.amqp.rabbit.core.RabbitTemplate
 *   - org.springframework.stereotype.Component
 */
