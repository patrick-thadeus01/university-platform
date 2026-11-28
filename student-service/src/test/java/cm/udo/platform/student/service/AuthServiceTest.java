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
