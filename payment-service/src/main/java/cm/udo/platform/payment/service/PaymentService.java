package cm.udo.platform.payment.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cm.udo.platform.payment.domain.Payment;
import cm.udo.platform.payment.domain.PaymentMethod;
import cm.udo.platform.payment.domain.PaymentStatus;
import cm.udo.platform.payment.messaging.PaymentEventPublisher;
import cm.udo.platform.payment.provider.PaymentProvider;
import cm.udo.platform.payment.repository.PaymentRepository;
import cm.udo.platform.payment.web.error.GlobalExceptionHandler.NotFoundException;
import io.micrometer.core.instrument.MeterRegistry;

/*
 * ==========================================================================
 * PaymentService : traitement idempotent des paiements
 * Responsable : Membre D
 * ==========================================================================
 * ROLE : Coeur du service.
 *
 * ACTIONS A MENER :
 *   1. Calculer l'empreinte (requestHash) du corps recu.
 *   2. Cle connue + meme empreinte : renvoyer le resultat existant (200), sans nouveau debit. Cle connue + empreinte differente : 409.
 *   3. Cle inconnue : enregistrer d'ABORD le paiement PENDING (cree 201).
 *   4. Appeler PaymentProvider ; mettre a jour le statut.
 *   5. Publier payment.completed ou payment.failed ; compter payments_processed_total (status) et payment_idempotent_replay_total.
 *   6. Gerer la course entre deux requetes de meme cle (violation d'unicite : relire l'existant).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.stereotype.Service
 *   - org.springframework.transaction.annotation.Transactional
 *   - io.micrometer.core.instrument.MeterRegistry
 *   - org.springframework.dao.DataIntegrityViolationException
 */

@Service 
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentProvider provider;
    private final PaymentEventPublisher publisher;
    private final MeterRegistry compteur;

    //Constructeur
	public PaymentService(PaymentRepository repository, PaymentProvider provider, PaymentEventPublisher publisher,
			MeterRegistry compteur) {
		this.repository = repository;
		this.provider = provider;
		this.publisher = publisher;
		this.compteur = compteur;
	}

    public record DemandePaiement(
        UUID enrollmentID,
        UUID studentID,
        Long amount,
        String currency,
        PaymentMethod method,
        String phoneNumber,
        String email,
        String fullName
    ) { }


    // @Transactional = si ça plante au milieu, la base annule tout. Obligatoire pour un paiement.
    @Transactional
    public ResultatPaiement traiterPaiement(DemandePaiement demande, String cleIdempotence) {


        /***************  1. CALCULER L'EMPREINTE : on transforme toute la demande en un code SHA-256 *************/

        // Si on change même 1 chiffre, l'empreinte change. Ça permet de détecter un conflit.
        String empreinteActuelle = calculerEmpreinte(demande);



        /************  2. CHERCHER SI CETTE CLÉ EXISTE DÉJÀ EN BASE ***************/

        // cleIdempotence = clé unique envoyée par le front, ex: "pay-123"
        var paiementExistantOpt = repository.findByIdempotencyKey(cleIdempotence);

        // Si la clé existe déjà, on est dans un cas de doublon
        if (paiementExistantOpt.isPresent()) {
            var paiementExistant = paiementExistantOpt.get(); // On récupère l'ancien paiement

            // 2a. Même clé mais corps différent -> quelqu'un réutilise la clé pour un autre paiement
            // On refuse avec 409 Conflict
            if (!paiementExistant.getRequestHash().equals(empreinteActuelle)) {
                throw new ConflitException("Cette clé est déjà utilisée pour un autre paiement");
            }

            // 2b. Même clé + même corps -> C'est un REPLAY, double-clic
            // On ne redébite PAS, on renvoie l'ancien paiement
            compteur.counter("payment_idempotent_replay_total").increment(); // +1 dans les stats de doublons évités
            return new ResultatPaiement(paiementExistant, false); // false = pas nouveau, le Controller renverra 200
        }



        /************  3. CLÉ INCONNUE : c'est un vrai nouveau paiement, on crée d'abord en PENDING *************/

        Payment nouveauPaiement = new Payment(); // On crée un objet vide
        nouveauPaiement.setEnrollmentId(demande.enrollmentID()); // On copie l'ID inscription
        nouveauPaiement.setStudentId(demande.studentID()); // On copie l'ID étudiant
        nouveauPaiement.setAmount(demande.amount()); // On copie le montant
        nouveauPaiement.setCurrency(demande.currency()); // On copie la devise
        nouveauPaiement.setMethod(demande.method()); // On copie la méthode, ici MOBILE_MONEY
        nouveauPaiement.setIdempotencyKey(cleIdempotence); // On stocke la clé pour les prochains doublons
        nouveauPaiement.setRequestHash(empreinteActuelle); // On stocke l'empreinte pour détecter les conflits
        nouveauPaiement.setStatus(PaymentStatus.PENDING); // On met PENDING, on n'a pas encore débité

        try {

            // On sauve en base AVANT de débiter, pour bloquer les autres requêtes qui arriveraient en même temps
            nouveauPaiement = repository.save(nouveauPaiement);

        } catch (DataIntegrityViolationException erreurDoublon) {

            // 3b. COURSE : 2 requêtes sont arrivées exactement en même temps, l'autre a gagné
            // La base a refusé la 2ème, on rattrape l'erreur au lieu de crasher
            Payment paiementConcurrent = repository.findByIdempotencyKey(cleIdempotence)
                    .orElseThrow(() -> erreurDoublon); // On relit celui que l'autre a créé, si on ne le trouve pas on relance l'erreur
            // Si l'autre paiement a une empreinte différente, c'est un conflit
            if (!paiementConcurrent.getRequestHash().equals(empreinteActuelle)) {
                throw new ConflitException("Cette clé est déjà utilisée pour un autre paiement");
            }
            // Sinon c'est un replay, on renvoie l'autre paiement sans redébiter
            compteur.counter("payment_idempotent_replay_total").increment();
            return new ResultatPaiement(paiementConcurrent, false); // false = déjà existant

        }




        /***********  4. APPELER LE FOURNISSEUR : c'est LÀ seulement qu'on débite vraiment ************/
        
        // On envoie le montant et le numéro au fournisseur (MTN, Orange, ou Fake pour l'université)
        var resultatFournisseur = provider.pay(
                nouveauPaiement.getAmount(),
                demande.phoneNumber()
        );

        // Si le fournisseur dit SUCCESS, on met SUCCESS
        if (resultatFournisseur.statuts() == PaymentStatus.SUCCESS) {

            nouveauPaiement.setStatus(PaymentStatus.SUCCESS);

        } else {

            // Sinon on met FAILED + la raison, ex: "solde insuffisant"
            nouveauPaiement.setStatus(PaymentStatus.FAILED);
            nouveauPaiement.setFailureReason(resultatFournisseur.failureReason());
        
        }

        // On re-sauve en base avec le nouveau statut
        nouveauPaiement = repository.save(nouveauPaiement);



        /************  5. COMPTER + PUBLIER L'ÉVÉNEMENT ************/

        // On incrémente le compteur pour les stats, avec le statut en étiquette
        // Ça ne va PAS en base, ça va en mémoire pour Prometheus / Actuator
        compteur.counter("payments_processed_total", "status", nouveauPaiement.getStatus().name()).increment();

        // Si SUCCESS, on publie "paiement terminé" pour envoyer le mail de confirmation
        if (nouveauPaiement.getStatus() == PaymentStatus.SUCCESS) {
            publisher.publishCompleted(nouveauPaiement, demande.email(), demande.fullName());
        } else {
            // Sinon on publie "paiement raté"
            publisher.publishFailed(nouveauPaiement, demande.email(), demande.fullName());
        }

        // On renvoie le paiement + true = c'est nouveau, le Controller renverra 201 Created
        return new ResultatPaiement(nouveauPaiement, true);
    }



    // --- MÉTHODE PRIVÉE : calcule l'empreinte SHA-256 ---
    private String calculerEmpreinte(DemandePaiement demande) {

        // On colle tous les champs avec "|" entre eux pour faire un seul texte
        // Si un seul champ change, le texte change, donc l'empreinte change
        String texteAHasher = demande.enrollmentID() + "|" + demande.studentID() + "|" + demande.amount() + "|" + demande.currency() + "|" + demande.method() + "|" + demande.phoneNumber();
        
        try {

            // On demande l'algorithme SHA-256 à Java
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // On transforme le texte en bytes UTF-8 et on le hashe
            byte[] bytes = digest.digest(texteAHasher.getBytes(StandardCharsets.UTF_8));
            // On transforme les bytes en texte hexa lisible, ex: "a3f5..."
            return HexFormat.of().formatHex(bytes);

        } catch (Exception e) {

            // Si SHA-256 n'existe pas (ça n'arrive jamais), on transforme en RuntimeException
            throw new RuntimeException(e);
        
        }

    }

    // --- PETITE BOÎTE DE RETOUR : le paiement + est-ce que c'est nouveau ? ---
    // Record = pas besoin de getters, Java les crée tout seul
    public record ResultatPaiement(Payment paiement, boolean estNouveau) {}



    // --- EXCEPTION PERSO POUR LE 409 CONFLICT ---
    // Quand on la jette, ton Controller va la transformer en réponse HTTP 409
    public static class ConflitException extends RuntimeException {

        public ConflitException(String message) {

            super(message); // On envoie le message au parent RuntimeException

        }
    }


    // Dernier paiement d'une inscription (réconciliation) : 404 s'il n'y en a pas
    public Payment getByEnrollment(UUID enrollmentId) {
        return repository.findFirstByEnrollmentIdOrderByCreatedAtDesc(enrollmentId)
                .orElseThrow(() -> new NotFoundException("Aucun paiement pour cette inscription"));
    }


    // Un paiement par identifiant : 404 s'il n'existe pas
    public Payment getById(UUID id) {

        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Paiement introuvable"));

    }


    // Paiements d'un étudiant
    public List<Payment> listForStudent(UUID studentId) {

        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);

    }


    // Recherche filtrée : chaque filtre est facultatif
    public List<Payment> search(PaymentStatus status, Instant from, Instant to) {

        // Pas de date donnée : on prend une date très ancienne / très lointaine
        Instant start = (from != null) ? from : Instant.EPOCH;
        Instant end = (to != null) ? to : Instant.parse("2100-01-01T00:00:00Z");
    
        if (start.isAfter(end)) {

            throw new IllegalArgumentException("from doit être avant to");   // -> 400

        }

        if (status != null) {

            return repository.findByStatusAndCreatedAtBetweenOrderByCreatedAtDesc(status, start, end);

        }

        return repository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);

    }

}