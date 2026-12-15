package cm.udo.platform.student.web;

/*
 * ==========================================================================
 * StudentApiTest : tests d'API (MockMvc)
 * ==========================================================================
 * ROLE : Verifier les codes HTTP.
 *
 * ACTIONS A MENER :
 *   1. 401 sans jeton.
 *   2. 403 sur le dossier d'un autre etudiant.
 *   3. 200 sur son propre dossier.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.test.web.servlet.MockMvc
 *   - org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
 *   - org.springframework.security.test.context.support.WithMockUser
 */
import cm.udo.platform.student.domain.Role;
import cm.udo.platform.student.domain.Student;
import cm.udo.platform.student.domain.User;
import cm.udo.platform.student.messaging.StudentEventPublisher;
import cm.udo.platform.student.repository.StudentRepository;
import cm.udo.platform.student.repository.UserRepository;
import cm.udo.platform.student.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    // Contexte complet : on remplace l'émetteur d'événements par un faux (pas de RabbitMQ)
    @MockitoBean
    private StudentEventPublisher eventPublisher;

    private record Account(Student student, String token) {
    }

    /** Crée un étudiant en base et un jeton valide pour lui. */
    private Account createAccount() {
        String unique = UUID.randomUUID().toString().substring(0, 12);
        User user = userRepository.save(new User(
                "etudiant." + unique + "@univ.test",
                passwordEncoder.encode("Motdepasse123"),
                Role.STUDENT));
        Student student = studentRepository.save(new Student(
                user.getId(), "T" + unique, "Jean", "Mbarga",
                LocalDate.of(2002, 5, 14), null));
        return new Account(student, jwtService.generate(user, student.getId()));
    }

    @Test
    void sans_jeton_la_reponse_est_401() throws Exception {
        mockMvc.perform(get("/api/students/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void le_dossier_d_un_autre_etudiant_est_refuse_403() throws Exception {
        Account alice = createAccount();
        Account bob = createAccount();

        mockMvc.perform(get("/api/students/{id}", bob.student().getId())
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void son_propre_dossier_est_lisible_200() throws Exception {
        Account alice = createAccount();

        mockMvc.perform(get("/api/students/{id}", alice.student().getId())
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(alice.student().getId().toString()))
                .andExpect(jsonPath("$.dossierStatus").value("INCOMPLETE"));
    }
}