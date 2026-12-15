package cm.udo.platform.student.service;

/*
 * ==========================================================================
 * AuthServiceTest : tests unitaires AuthService
 * ==========================================================================
 * ROLE : Verifier register et login.
 *
 * ACTIONS A MENER :
 *   1. Mot de passe stocke hache (jamais en clair).
 *   2. Email deja pris : conflit 409.
 *   3. login : jeton contenant sub, email, role, studentId.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.junit.jupiter.api.Test
 *   - org.mockito.Mockito, InjectMocks, Mock
 *   - org.junit.jupiter.api.extension.ExtendWith, org.mockito.junit.jupiter.MockitoExtension
 */
import cm.udo.platform.student.domain.Role;
import cm.udo.platform.student.domain.Student;
import cm.udo.platform.student.domain.User;
import cm.udo.platform.student.messaging.StudentEventPublisher;
import cm.udo.platform.student.repository.StudentRepository;
import cm.udo.platform.student.repository.UserRepository;
import cm.udo.platform.student.security.JwtService;
import cm.udo.platform.student.web.dto.LoginRequest;
import cm.udo.platform.student.web.dto.RegisterRequest;
import cm.udo.platform.student.web.dto.TokenResponse;
import cm.udo.platform.student.web.error.ConflictException;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentEventPublisher eventPublisher;

    // Objets réels (rapides, sans Spring) : on teste vraiment le hachage et le jeton
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtService jwtService =
            new JwtService("test-secret-test-secret-test-secret-1234", 60);

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, studentRepository,
                passwordEncoder, jwtService, eventPublisher);
    }

    @Test
    void register_stocke_un_mot_de_passe_hache() {
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        authService.register(new RegisterRequest(
                "Jean@Univ.test ", "Motdepasse123", "Jean", "Mbarga",
                LocalDate.of(2002, 5, 14), "+237670000000"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(captor.capture());
        User saved = captor.getValue();

        assertNotEquals("Motdepasse123", saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("Motdepasse123", saved.getPasswordHash()));
        assertEquals("jean@univ.test", saved.getEmail());
        assertEquals(Role.STUDENT, saved.getRole());

        // L'événement student.registered est publié avec les bonnes données
        verify(eventPublisher).publishStudentRegistered(any(), eq("jean@univ.test"), eq("Jean Mbarga"));
    }

    @Test
    void register_refuse_un_email_deja_pris() {
        when(userRepository.existsByEmail("jean@univ.test")).thenReturn(true);

        assertThrows(ConflictException.class, () -> authService.register(new RegisterRequest(
                "jean@univ.test", "Motdepasse123", "Jean", "Mbarga",
                LocalDate.of(2002, 5, 14), null)));

        verify(userRepository, never()).saveAndFlush(any(User.class));
        // Aucun événement ne part si l'inscription est refusée
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void login_renvoie_un_jeton_avec_les_4_claims() {
        UUID userId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        User user = new User("jean@univ.test", passwordEncoder.encode("Motdepasse123"), Role.STUDENT);
        ReflectionTestUtils.setField(user, "id", userId);
        Student student = new Student(userId, "UDO2026000001", "Jean", "Mbarga",
                LocalDate.of(2002, 5, 14), null);
        ReflectionTestUtils.setField(student, "id", studentId);

        when(userRepository.findByEmail("jean@univ.test")).thenReturn(Optional.of(user));
        when(studentRepository.findByUserId(userId)).thenReturn(Optional.of(student));

        TokenResponse response = authService.login(new LoginRequest("Jean@Univ.test", "Motdepasse123"));

        assertEquals("Bearer", response.tokenType());
        Claims claims = jwtService.parse(response.accessToken());
        assertEquals(userId.toString(), claims.getSubject());
        assertEquals("jean@univ.test", claims.get("email", String.class));
        assertEquals("STUDENT", claims.get("role", String.class));
        assertEquals(studentId.toString(), claims.get("studentId", String.class));
    }
}