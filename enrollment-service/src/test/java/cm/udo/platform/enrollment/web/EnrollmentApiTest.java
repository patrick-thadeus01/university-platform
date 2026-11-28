package cm.udo.platform.enrollment.web;

/*
 * ==========================================================================
 * EnrollmentApiTest : tests d'API
 * ==========================================================================
 * ROLE : Codes HTTP.
 *
 * ACTIONS A MENER :
 *   1. 403 sur l'inscription d'un autre etudiant.
 *   2. 409 sur doublon.
 *   3. 401 sans jeton.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.test.web.servlet.MockMvc
 *   - org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
 */
