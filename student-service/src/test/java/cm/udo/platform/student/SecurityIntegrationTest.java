package cm.udo.platform.student;

/*
 * ==========================================================================
 * SecurityIntegrationTest : test d'integration securite
 * Responsable : Membre B (Sprint 3)
 * ==========================================================================
 * ROLE : Test marque @Tag("integration"), lance par le job integration du CI.
 *
 * ACTIONS A MENER :
 *   1. 401 sans jeton ; 403 sur le dossier d'un autre ; 200 sur le sien (contexte complet, profil test).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.junit.jupiter.api.Tag
 *   - org.springframework.boot.test.context.SpringBootTest
 *   - org.springframework.test.context.ActiveProfiles
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Nommer la classe *IntegrationTest si le CI filtre par nom.
 */
