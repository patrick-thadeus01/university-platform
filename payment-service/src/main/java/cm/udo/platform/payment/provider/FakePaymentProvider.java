package cm.udo.platform.payment.provider;

/*
 * ==========================================================================
 * FakePaymentProvider : simulateur de fournisseur
 * ==========================================================================
 * ROLE : Simuler les trois scenarios du projet.
 *
 * ACTIONS A MENER :
 *   1. Numero finissant par 0000 : FAILED (solde insuffisant).
 *   2. Numero finissant par 9999 : attendre app.provider.delay-ms (8000) puis SUCCESS.
 *   3. Autre numero : SUCCESS immediat.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.stereotype.Component
 *   - org.springframework.beans.factory.annotation.Value
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Le delai de 8 s depasse le time-out de 5 s d'enrollment-service : c'est voulu (PAYMENT_UNCERTAIN).
 */
