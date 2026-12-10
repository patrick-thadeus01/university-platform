package cm.udo.platform.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cm.udo.platform.payment.domain.Payment;
import cm.udo.platform.payment.domain.PaymentMethod;
import cm.udo.platform.payment.domain.PaymentStatus;
import cm.udo.platform.payment.messaging.PaymentEventPublisher;
import cm.udo.platform.payment.provider.PaymentProvider;
import cm.udo.platform.payment.repository.PaymentRepository;
import io.micrometer.core.instrument.MeterRegistry;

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

// On dit à JUnit : "utilise Mockito pour ce test"
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    // @Mock = On crée un FAUX repository. Il ne touche pas la vraie base de données
    @Mock
    PaymentRepository repository;

    // @Mock = On crée un FAUX provider (MTN / Orange). Il n'appelle pas vraiment MTN
    @Mock
    PaymentProvider provider;

    // @Mock = On crée un FAUX publisher. Il n'envoie pas vraiment d'événement
    @Mock
    PaymentEventPublisher publisher;

    // @Mock = On crée un FAUX compteur. Il ne compte rien vraiment
    @Mock
    MeterRegistry compteur;

    // @InjectMocks = On crée le VRAI PaymentService, mais on lui donne les 4 FAUX d'en haut
    @InjectMocks
    PaymentService paymentService;

    // Une petite méthode privée pour ne pas réécrire la même demande 10 fois
    // Elle fabrique une demande d'exemple. On lui donne juste le numéro de téléphone
    private PaymentService.DemandePaiement demandeExemple(String phone) {

        // On crée une nouvelle DemandePaiement avec les 8 champs dans l'ordre exact
        return new PaymentService.DemandePaiement(
            UUID.randomUUID(), // 1. enrollmentID : un faux ID d'inscription, généré au hasard
            UUID.randomUUID(), // 2. studentID : un faux ID d'étudiant, généré au hasard
            5000L,             // 3. amount : le montant, 5000. Le L veut dire que c'est un Long
            "XAF",             // 4. currency : la monnaie, Franc CFA
            PaymentMethod.MOBILE_MONEY, // 5. method : la méthode de paiement, MTN
            phone,             // 6. phoneNumber : le numéro qu'on passe en paramètre
            "test@test.com",   // 7. email : un faux email
            "Jean Test"        // 8. fullName : un faux nom
        );
        
    }

    // @Test = Ceci est un test. VS Code va mettre une petite flèche verte à côté
    @Test
    void memeCleDeuxFois_unSeulPaiement() {
        // ===== 1. ARRANGE : On prépare le test =====

        // On fabrique une demande avec un numéro normal
        var demande = demandeExemple("237690000001");
        // On choisit une clé d'idempotence, c'est elle qui empêche le double paiement
        String cle = "cle-123";

        // On fabrique un faux paiement déjà existant en base
        var paiementExistant = new Payment();
        // On lui met la même clé, comme si on l'avait déjà payé avant
        paiementExistant.setIdempotencyKey(cle);
        // On dit au FAUX repository : "quand on te demande cette clé, retourne ce paiement"
        when(repository.findByIdempotencyKey(cle))
            // Optional.of = "oui, j'ai trouvé quelque chose"
            .thenReturn(Optional.of(paiementExistant));

        // ===== 2. ACT : On appelle la vraie méthode 2 fois =====

        // Premier appel avec la clé cle-123
        var resultat1 = paymentService.traiterPaiement(demande, cle);
        // Deuxième appel avec LA MÊME clé cle-123
        var resultat2 = paymentService.traiterPaiement(demande, cle);

        // ===== 3. ASSERT : On vérifie que c'est bon =====

        // On vérifie que les 2 résultats ont le même ID de paiement, donc c'est le même
        assertEquals(resultat1.paiement().getId(), resultat2.paiement().getId());
        // On vérifie que le 2ème résultat n'est PAS nouveau, c'est un rejeu, pas une création
        assertFalse(resultat2.estNouveau());
        // On vérifie que le repository n'a JAMAIS fait de save(), donc on n'a pas créé 2 fois
        verify(repository, never()).save(any());
    }

    // Deuxième test : le numéro 0000 doit échouer
    @Test
    void numero0000_doitEchouer() {
        // ===== 1. ARRANGE =====

        // On fabrique une demande avec le numéro spécial 0000 qui doit échouer
        var demande = demandeExemple("237690000000");

        // On dit au FAUX repository : "quand on te demande n'importe quelle clé, dis que tu n'as rien trouvé"
        when(repository.findByIdempotencyKey(any()))
            // Optional.empty() = "non, je n'ai rien trouvé"
            .thenReturn(Optional.empty());

        // ===== 2. ACT =====

        // On appelle la méthode avec la demande 0000
        var resultat = paymentService.traiterPaiement(demande, "cle-0000");

        // ===== 3. ASSERT =====

        // On vérifie que le statut du paiement est FAILED, pas SUCCESS
        assertEquals(PaymentStatus.FAILED, resultat.paiement().getStatus());
    }
}