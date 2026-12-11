package cm.udo.platform.student.service;

/*
 * ==========================================================================
 * AuthService : inscription et connexion
 * ==========================================================================
 * ROLE : Creer les comptes et delivrer les jetons.
 *
 * ACTIONS A MENER :
 *   1. register : refuser un email deja pris (409), hacher le mot de passe (BCrypt), creer User + Student, publier student.registered.
 *   2. login : verifier l'email et le mot de passe, renvoyer un jeton avec les 4 claims ; echec : 401 (meme message pour email inconnu et mot de passe faux).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.stereotype.Service
 *   - org.springframework.transaction.annotation.Transactional
 *   - org.springframework.security.crypto.password.PasswordEncoder
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Declarer un bean PasswordEncoder (BCryptPasswordEncoder) dans SecurityConfig.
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
import cm.udo.platform.student.web.dto.RegisterResponse;
import cm.udo.platform.student.web.dto.TokenResponse;
import cm.udo.platform.student.web.error.ConflictException;
import cm.udo.platform.student.web.error.UnauthorizedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Year;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthService {

    private static final String BAD_CREDENTIALS = "Email ou mot de passe incorrect";

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StudentEventPublisher eventPublisher;
    private final String dummyHash;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       StudentEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.eventPublisher = eventPublisher;
        // Hachage factice, utilisé quand l'email est inconnu (voir login)
        this.dummyHash = passwordEncoder.encode("mot-de-passe-factice");
    }

    @Transactional
    public RegisterResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("EMAIL_ALREADY_USED",
                    "Un compte existe déjà avec cet email");
        }

        User user;
        try {
            user = userRepository.saveAndFlush(
                    new User(email, passwordEncoder.encode(req.password()), Role.STUDENT));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("EMAIL_ALREADY_USED",
                    "Un compte existe déjà avec cet email");
        }

        Student student = studentRepository.save(new Student(
                user.getId(),
                generateMatricule(),
                req.firstName().trim(),
                req.lastName().trim(),
                req.dateOfBirth(),
                req.phone()));

        // Événement student.registered : envoyé seulement si la transaction est validée
        UUID studentId = student.getId();
        String savedEmail = user.getEmail();
        String fullName = student.getFirstName() + " " + student.getLastName();
        runAfterCommit(() -> eventPublisher.publishStudentRegistered(studentId, savedEmail, fullName));

        return new RegisterResponse(student.getId(), user.getEmail());
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email).orElse(null);

        String hashToCheck = user != null ? user.getPasswordHash() : dummyHash;
        boolean passwordOk = passwordEncoder.matches(req.password(), hashToCheck);

        if (user == null || !passwordOk || !user.isEnabled()) {
            throw new UnauthorizedException(BAD_CREDENTIALS);
        }

        UUID studentId = studentRepository.findByUserId(user.getId())
                .map(Student::getId)
                .orElse(null);

        String token = jwtService.generate(user, studentId);
        return new TokenResponse(token, "Bearer", jwtService.getExpiresInSeconds());
    }

    /** Exécute l'action après le commit ; sans transaction active (tests unitaires), tout de suite. */
    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private String generateMatricule() {
        String matricule;
        do {
            int number = ThreadLocalRandom.current().nextInt(1_000_000);
            matricule = "UDO" + Year.now(ZoneOffset.UTC).getValue()
                    + String.format("%06d", number);
        } while (studentRepository.existsByMatricule(matricule));
        return matricule;
    }
}