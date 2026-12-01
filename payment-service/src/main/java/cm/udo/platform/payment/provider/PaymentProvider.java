package cm.udo.platform.payment.provider;

import cm.udo.platform.payment.domain.PaymentStatuts;

/*
 * ==========================================================================
 * PaymentProvider : interface du fournisseur
 * ==========================================================================
 * ROLE : Contrat : payer un montant.
 *
 * ACTIONS A MENER :
 *   1. Methode pay(phoneNumber, amount) renvoyant un resultat (SUCCESS, FAILED + motif).
 */

public interface PaymentProvider {

    //Effectue le paiement
    PaymentResult pay( long amount, String phoneNumber );

    //Renvoie le résultat du paiement si c'est un success ou un echec avec raison
    record PaymentResult ( PaymentStatuts statuts , String failureReason ) {}

}
