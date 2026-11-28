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
