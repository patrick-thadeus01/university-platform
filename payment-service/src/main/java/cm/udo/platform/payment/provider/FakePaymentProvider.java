package cm.udo.platform.payment.provider;

import org.springframework.stereotype.Component;

import cm.udo.platform.payment.domain.PaymentStatuts;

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

//Sert pour le test
@Component 
public class FakePaymentProvider implements PaymentProvider {

    //implémentation de la méthode pay de l'interface PaymentProvider

    @Override
    public PaymentResult pay ( long amount, String phoneNumber ) {

        if( phoneNumber.endsWith("0000") ) {

            return new PaymentResult( PaymentStatuts.FAILED , "Paiement refusé" );
        }

        if( phoneNumber.endsWith("9999")) {

            try {
                
                Thread.sleep(8000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return new PaymentResult(PaymentStatuts.SUCCESS, "Paiement interrompu");

            }

            return new PaymentResult(PaymentStatuts.SUCCESS, null);
            
        }

        return new PaymentResult(PaymentStatuts.SUCCESS, null);

    }
}