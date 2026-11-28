package cm.udo.platform.student.domain;

/*
 * ==========================================================================
 * User : compte utilisateur
 * ==========================================================================
 * ROLE : Entite JPA du compte (table users).
 *
 * ACTIONS A MENER :
 *   1. Champs : id UUID, email (unique), passwordHash, role : Role, enabled.
 *   2. Annoter @Entity et @Table(name = "users").
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Table, Id, Column, Enumerated, EnumType
 *   - java.util.UUID
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - user est un mot reserve PostgreSQL : la table s'appelle users.
 */
