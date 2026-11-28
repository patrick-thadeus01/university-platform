package cm.udo.platform.student.config;

/*
 * ==========================================================================
 * DemoDataLoader : comptes de demonstration
 * ==========================================================================
 * ROLE : Creer au demarrage 3 comptes (REGISTRAR, FINANCE, ADMIN) s'ils n'existent pas.
 *
 * ACTIONS A MENER :
 *   1. Lire app.demo.enabled et app.demo.password.
 *   2. Creer registrar@univ.test, finance@univ.test, admin@univ.test avec mot de passe BCrypt.
 *   3. Ne rien faire si le compte existe deja (demarrage repete).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.boot.ApplicationRunner
 *   - org.springframework.security.crypto.password.PasswordEncoder
 *   - org.springframework.beans.factory.annotation.Value
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Mettre app.demo.enabled a false hors demonstration.
 */
