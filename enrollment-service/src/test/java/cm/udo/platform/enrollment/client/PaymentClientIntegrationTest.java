package cm.udo.platform.enrollment.client;

/*
 * ==========================================================================
 * PaymentClientIntegrationTest : test d'integration du client de paiement
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Test @Tag("integration").
 *
 * ACTIONS A MENER :
 *   1. Succes : SUCCESS.
 *   2. Erreur 500 : verifier le retry (3 appels).
 *   3. Time-out : resultat PAYMENT_UNCERTAIN.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.junit.jupiter.api.Tag
 *   - org.springframework.test.web.client.MockRestServiceServer
 */
