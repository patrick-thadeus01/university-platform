package cm.udo.platform.payment.service;

/*
 * ==========================================================================
 * PaymentServiceTest : tests unitaires
 * ==========================================================================
 * ROLE : Idempotence et simulateur.
 *
 * ACTIONS A MENER :
 *   1. Meme cle deux fois : un seul paiement.
 *   2. Numero 0000 : FAILED.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.junit.jupiter.api.Test
 *   - org.mockito.Mockito
 */
