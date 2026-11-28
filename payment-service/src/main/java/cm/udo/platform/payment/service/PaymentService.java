package cm.udo.platform.payment.service;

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
