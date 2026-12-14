package cm.udo.platform.notification.web.dto;

import java.time.Instant;
import java.util.UUID;

import cm.udo.platform.notification.domain.Notification;
import cm.udo.platform.notification.domain.NotificationStatus;
import cm.udo.platform.notification.domain.NotificationType;

/*
 * ==========================================================================
 * NotificationResponse : objet d'echange
 * ==========================================================================
 * ROLE : DTO : id, type, subject, body, status, readAt, createdAt.
 *
 * ACTIONS A MENER :
 *   1. Utiliser un record Java.
 */

// Ce que l'API renvoie. On n'expose ni l'email ni le studentId : l'étudiant les connaît déjà.
public record NotificationResponse(
        UUID id,
        NotificationType type,
        String subject,
        String body,
        NotificationStatus status,
        Instant readAt,
        Instant createdAt) {

    // Convertit l'entité (base de données) en réponse JSON
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getSubject(), n.getBody(),
                n.getStatus(), n.getReadAt(), n.getCreatedAt());
    }
}