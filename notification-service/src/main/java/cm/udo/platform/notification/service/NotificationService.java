package cm.udo.platform.notification.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.udo.platform.notification.domain.Notification;
import cm.udo.platform.notification.domain.NotificationStatus;
import cm.udo.platform.notification.domain.NotificationType;
import cm.udo.platform.notification.domain.ProcessedEvent;
import cm.udo.platform.notification.messaging.EventEnvelope;
import cm.udo.platform.notification.repository.NotificationRepository;
import cm.udo.platform.notification.repository.ProcessedEventRepository;
import cm.udo.platform.notification.web.error.GlobalExceptionHandler.NotFoundException;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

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

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final JavaMailSender mailSender;      // envoie les emails (vers MailHog en local)
    private final MeterRegistry meterRegistry;    // compteurs pour Prometheus / Grafana
    private final String mailFrom;                // adresse d'expéditeur (app.mail.from)

    public NotificationService(NotificationRepository notificationRepository,
                               ProcessedEventRepository processedEventRepository,
                               JavaMailSender mailSender,
                               MeterRegistry meterRegistry,
                               @Value("${app.mail.from}") String mailFrom) {
        this.notificationRepository = notificationRepository;
        this.processedEventRepository = processedEventRepository;
        this.mailSender = mailSender;
        this.meterRegistry = meterRegistry;
        this.mailFrom = mailFrom;
    }

    // ------------------------------------------------------------------
    // Traitement d'un événement. @Transactional : la notification ET le ProcessedEvent
    // sont enregistrés ensemble (règle 5 du chef) : tout est enregistré, ou rien.
    // ------------------------------------------------------------------
    @Transactional
    public void handle(EventEnvelope event) {

        // Événement inutilisable : erreur définitive (le listener l'enverra dans la file d'erreurs)
        if (event == null || event.eventId() == null || event.payload() == null) {
            throw new IllegalArgumentException("Evenement incomplet : eventId ou payload manquant");
        }

        // Règle 1 : déjà traité ? On ignore (pas de deuxième email)
        if (processedEventRepository.existsByEventId(event.eventId())) {
            log.info("Evenement {} deja traite : ignore", event.eventId());
            return;
        }

        // Règle 2 : le type de notification dépend du type d'événement
        NotificationType type = typeFor(event.eventType());
        EventEnvelope.Payload payload = event.payload();

        // Règle 3 : construire le sujet et le texte, puis envoyer l'email
        String subject = subjectFor(type);
        String body = bodyFor(type, payload);
        NotificationStatus status = sendEmail(payload.email(), subject, body);   // règle 4 : ne lève jamais d'erreur

        // On enregistre la notification (SENT ou FAILED), pour que l'étudiant la voie dans l'application
        notificationRepository.save(
                new Notification(payload.studentId(), payload.email(), type, subject, body, status));

        // Règle 4 : compteur "notifications.sent" (Prometheus l'expose sous le nom notifications_sent_total)
        meterRegistry.counter("notifications.sent", "status", status.name()).increment();

        // Règle 5 : on note l'événement comme traité, dans la MÊME transaction
        processedEventRepository.save(new ProcessedEvent(event.eventId()));
    }

    // Choix du type selon l'événement
    private NotificationType typeFor(String eventType) {
        if (eventType == null) {
            throw new IllegalArgumentException("eventType manquant");
        }
        return switch (eventType) {
            case "student.registered" -> NotificationType.WELCOME;
            case "payment.completed" -> NotificationType.PAYMENT_RECEIPT;
            case "payment.failed" -> NotificationType.PAYMENT_FAILED;
            case "enrollment.confirmed" -> NotificationType.ENROLLMENT_CONFIRMED;
            case "enrollment.rejected" -> NotificationType.ENROLLMENT_REJECTED;
            default -> throw new IllegalArgumentException("Type d'evenement inconnu : " + eventType);
        };
    }

    private String subjectFor(NotificationType type) {
        return switch (type) {
            case WELCOME -> "Bienvenue à l'Université de Douala";
            case PAYMENT_RECEIPT -> "Reçu de votre paiement";
            case PAYMENT_FAILED -> "Échec de votre paiement";
            case ENROLLMENT_CONFIRMED -> "Votre inscription est confirmée";
            case ENROLLMENT_REJECTED -> "Votre inscription a été rejetée";
        };
    }

    private String bodyFor(NotificationType type, EventEnvelope.Payload p) {
        String name = isBlank(p.fullName()) ? "étudiant(e)" : p.fullName();
        String amount = (p.amount() == null)
                ? "montant non précisé"
                : p.amount() + " " + (isBlank(p.currency()) ? "XAF" : p.currency());
        String reason = isBlank(p.failureReason()) ? "non précisé" : p.failureReason();

        String content = switch (type) {
            case WELCOME ->
                    "Votre compte a bien été créé. Vous pouvez maintenant compléter votre dossier d'inscription.";
            case PAYMENT_RECEIPT ->
                    "Nous avons bien reçu votre paiement de " + amount + ".\nRéférence du paiement : " + p.paymentId() + ".";
            case PAYMENT_FAILED ->
                    "Votre paiement de " + amount + " a échoué.\nMotif : " + reason
                            + ".\nVous pouvez réessayer depuis votre espace étudiant.";
            case ENROLLMENT_CONFIRMED ->
                    "Votre inscription est confirmée. Bonne année universitaire !";
            case ENROLLMENT_REJECTED ->
                    "Votre inscription a été rejetée.\nMotif : " + reason + ".";
        };
        return "Bonjour " + name + ",\n\n" + content
                + "\n\nCordialement,\nLa scolarité - Université de Douala";
    }

    // Envoie l'email. Renvoie SENT ou FAILED : une panne du serveur mail ne doit JAMAIS bloquer la file.
    private NotificationStatus sendEmail(String to, String subject, String body) {
        if (isBlank(to)) {
            log.warn("Aucune adresse email dans l'evenement : notification enregistree en FAILED");
            return NotificationStatus.FAILED;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");   // UTF-8 : accents corrects
            helper.setFrom(mailFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);                                          // false = texte simple
            mailSender.send(message);
            return NotificationStatus.SENT;
        } catch (MessagingException | MailException e) {
            log.warn("Envoi de l'email impossible ({}) : notification enregistree en FAILED", e.getMessage());
            return NotificationStatus.FAILED;
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    // ------------------------------------------------------------------
    // Lecture (utilisée par NotificationController)
    // ------------------------------------------------------------------

    // Notifications d'un étudiant, de la plus récente à la plus ancienne
    @Transactional(readOnly = true)
    public List<Notification> listForStudent(UUID studentId) {
        return notificationRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    // Marque comme lue. 404 si l'identifiant n'existe pas ; 403 si ce n'est pas SA notification.
    @Transactional
    public Notification markAsRead(UUID notificationId, UUID studentId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notification introuvable"));

        // Contrôle du propriétaire : le rôle STUDENT seul ne suffit pas (consigne du chef)
        if (!Objects.equals(notification.getStudentId(), studentId)) {
            throw new AccessDeniedException("Cette notification ne vous appartient pas");
        }
        notification.markAsRead();
        return notificationRepository.save(notification);
    }
}