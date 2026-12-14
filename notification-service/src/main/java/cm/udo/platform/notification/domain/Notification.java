package cm.udo.platform.notification.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/*
 * ==========================================================================
 * Notification : notification
 * ==========================================================================
 * ROLE : Entite JPA.
 *
 * ACTIONS A MENER :
 *   1. Champs : id, studentId, email, type, subject, body, status, readAt, createdAt.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id, Enumerated
 *   - java.time.Instant
 */

@Entity @Table(name = "Notification")
public class Notification {

   @Id @GeneratedValue 
   UUID id;
   
   UUID studentId;

   String email;

   @Enumerated(EnumType.STRING)
   NotificationType type;

   String subject;

   String body;

   @Enumerated(EnumType.STRING)
   NotificationStatus status;

   Instant readAt;

   Instant createdAt;

   // Constructeur utilisé par NotificationService : la date de création est fixée ici
    public Notification(UUID studentId, String email, NotificationType type,
                        String subject, String body, NotificationStatus status) {
        this.studentId = studentId;
        this.email = email;
        this.type = type;
        this.subject = subject;
        this.body = body;
        this.status = status;
        this.createdAt = Instant.now();
    }

    // Marque comme lue (une seule fois : la première date de lecture est conservée)
    public void markAsRead() {
        if (this.readAt == null) {
            this.readAt = Instant.now();
        }
    }

   public UUID getId() {
    return id;
   }

   public void setId(UUID id) {
    this.id = id;
   }

   public UUID getStudentId() {
    return studentId;
   }

   public void setStudentId(UUID studentId) {
    this.studentId = studentId;
   }

   public String getEmail() {
    return email;
   }

   public void setEmail(String email) {
    this.email = email;
   }

   public NotificationType getType() {
    return type;
   }

   public void setType(NotificationType type) {
    this.type = type;
   }

   public String getSubject() {
    return subject;
   }

   public void setSubject(String subject) {
    this.subject = subject;
   }

   public String getBody() {
    return body;
   }

   public void setBody(String body) {
    this.body = body;
   }

   public NotificationStatus getStatus() {
    return status;
   }

   public void setStatus(NotificationStatus status) {
    this.status = status;
   }

   public Instant getReadAt() {
    return readAt;
   }

   public void setReadAt(Instant readAt) {
    this.readAt = readAt;
   }

   public Instant getCreatedAt() {
    return createdAt;
   }

   public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
   }
   
}