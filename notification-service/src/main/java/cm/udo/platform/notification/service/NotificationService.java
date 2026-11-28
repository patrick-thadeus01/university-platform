package cm.udo.platform.notification.service;

/*
 * ==========================================================================
 * NotificationService : traitement d'un evenement
 * Responsable : Membre D
 * ==========================================================================
 * ROLE : Creer la notification et envoyer l'email.
 *
 * ACTIONS A MENER :
 *   1. Si eventId deja dans ProcessedEvent : ignorer.
 *   2. Choisir le type selon eventType (student.registered : WELCOME ; payment.completed : PAYMENT_RECEIPT ; payment.failed : PAYMENT_FAILED ; enrollment.confirmed / rejected).
 *   3. Construire sujet et texte ; envoyer l'email vers MailHog (JavaMailSender) ; enregistrer SENT.
 *   4. Si l'email echoue : enregistrer FAILED sans bloquer la file ; compter notifications_sent_total (status).
 *   5. Enregistrer le ProcessedEvent dans la MEME transaction.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.mail.javamail.JavaMailSender, MimeMessageHelper
 *   - org.springframework.stereotype.Service
 *   - org.springframework.transaction.annotation.Transactional
 *   - io.micrometer.core.instrument.MeterRegistry
 */
