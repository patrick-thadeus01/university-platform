package cm.udo.platform.payment;

/*
 * ==========================================================================
 * IdempotencyIntegrationTest : test d'integration idempotence
 * Responsable : Membre D (Sprint 3)
 * ==========================================================================
 * ROLE : Test @Tag("integration").
 *
 * ACTIONS A MENER :
 *   1. Deux appels simultanes avec la meme cle : un seul enregistrement.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.junit.jupiter.api.Tag
 *   - org.springframework.boot.test.context.SpringBootTest
 */
