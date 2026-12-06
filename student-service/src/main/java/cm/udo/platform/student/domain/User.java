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
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    // Constructeur sans argument : OBLIGATOIRE pour JPA/Hibernate
    protected User() {
    }

    // Constructeur utilisé par notre code (AuthService, DemoDataLoader)
    public User(String email, String passwordHash, Role role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.enabled = true;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
