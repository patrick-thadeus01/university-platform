package cm.udo.platform.enrollment.service;

/*
 * ==========================================================================
 * PaymentOrchestrationService : orchestration du paiement
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Piloter l'appel a payment-service et interpreter le resultat.
 *
 * ACTIONS A MENER :
 *   1. Verifier le proprietaire et le statut (409 si deja CONFIRMED).
 *   2. Generer currentPaymentKey ; la CONSERVER pendant les reprises et l'etat incertain, la RENOUVELER apres un refus definitif.
 *   3. Appeler PaymentClient.
 *   4. SUCCESS : CONFIRMED + publier enrollment.confirmed + 200.
 *   5. FAILED : paymentAttempts + 1 ; rester PENDING_PAYMENT (402 PAYMENT_FAILED) ; au 3e refus : REJECTED, liberer les places, publier enrollment.rejected.
 *   6. PENDING, time-out, erreur technique ou circuit ouvert : PAYMENT_UNCERTAIN + 202.
 *   7. Compter enrollment_pay_outcome_total (outcome = confirmed, refused, uncertain) avec Micrometer.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.stereotype.Service
 *   - io.micrometer.core.instrument.MeterRegistry, Counter
 *   - org.springframework.transaction.annotation.Transactional
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Pas d'en-tete Idempotency-Key cote etudiant : la cle est geree ici.
 */
