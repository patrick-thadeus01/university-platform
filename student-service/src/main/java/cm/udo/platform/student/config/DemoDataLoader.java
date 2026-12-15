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

import cm.udo.platform.student.domain.Role;
import cm.udo.platform.student.domain.User;
import cm.udo.platform.student.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String demoPassword;

    public DemoDataLoader(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.demo.enabled:false}") boolean enabled,
                          @Value("${app.demo.password:}") String demoPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.demoPassword = demoPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled || demoPassword.isBlank()) {
            return;
        }
        createIfMissing("registrar@univ.test", Role.REGISTRAR);
        createIfMissing("finance@univ.test", Role.FINANCE);
        createIfMissing("admin@univ.test", Role.ADMIN);
    }

    private void createIfMissing(String email, Role role) {
        if (userRepository.existsByEmail(email)) {
            return; // démarrage répété : on ne recrée rien
        }
        userRepository.save(new User(email, passwordEncoder.encode(demoPassword), role));
        log.info("Compte de démonstration créé : {} ({})", email, role);
    }
}