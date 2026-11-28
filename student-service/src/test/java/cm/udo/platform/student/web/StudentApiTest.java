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
