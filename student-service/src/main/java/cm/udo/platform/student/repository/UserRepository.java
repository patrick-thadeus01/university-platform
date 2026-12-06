package cm.udo.platform.student.repository;

/*
 * ==========================================================================
 * UserRepository : acces aux comptes
 * ==========================================================================
 * ROLE : Depot JPA de User.
 *
 * ACTIONS A MENER :
 *   1. Etendre JpaRepository<User, UUID>.
 *   2. Methode : trouver par email ; existe par email.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.data.jpa.repository.JpaRepository
 *   - java.util.Optional, UUID
 */

import cm.udo.platform.student.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
