package cm.udo.platform.student.domain;

/*
 * ==========================================================================
 * Student : profil etudiant
 * ==========================================================================
 * ROLE : Entite JPA liee a User (1 pour 1).
 *
 * ACTIONS A MENER :
 *   1. Champs : id UUID, userId, matricule, firstName, lastName, dateOfBirth, phone, dossierStatus : DossierStatus, dossierComment, createdAt (Instant).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Table, Id, Column, Enumerated
 *   - java.time.Instant, LocalDate
 *   - java.util.UUID
 */
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(nullable = false, unique = true, length = 30)
    private String matricule;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(length = 30)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "dossier_status", nullable = false, length = 20)
    private DossierStatus dossierStatus = DossierStatus.INCOMPLETE;

    @Column(name = "dossier_comment", length = 1000)
    private String dossierComment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Constructeur sans argument : OBLIGATOIRE pour JPA/Hibernate
    protected Student() {
    }

    // Constructeur utilisé par AuthService.register
    public Student(UUID userId, String matricule, String firstName, String lastName,
                   LocalDate dateOfBirth, String phone) {
        this.userId = userId;
        this.matricule = matricule;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.phone = phone;
        this.dossierStatus = DossierStatus.INCOMPLETE;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public DossierStatus getDossierStatus() {
        return dossierStatus;
    }

    public void setDossierStatus(DossierStatus dossierStatus) {
        this.dossierStatus = dossierStatus;
    }

    public String getDossierComment() {
        return dossierComment;
    }

    public void setDossierComment(String dossierComment) {
        this.dossierComment = dossierComment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
