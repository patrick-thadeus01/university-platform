package cm.udo.platform.enrollment.scheduler;

/*
 * ==========================================================================
 * ReconciliationJob : reconciliation des paiements incertains
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Corriger les inscriptions bloquees en PAYMENT_UNCERTAIN.
 *
 * ACTIONS A MENER :
 *   1. @Scheduled toutes les app.reconciliation.interval-ms (300000 par defaut, 20000 en CI).
 *   2. Selectionner les PAYMENT_UNCERTAIN de plus de app.reconciliation.min-age-seconds (120 s).
 *   3. GET /internal/payments/by-enrollment/{id} : SUCCESS donne CONFIRMED ; FAILED ou 404 donne PENDING_PAYMENT ; PENDING : attendre.
 *   4. Compter enrollment_reconciliation_resolved_total (result = confirmed, reopened, still_pending).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.scheduling.annotation.Scheduled
 *   - org.springframework.stereotype.Component
 *   - io.micrometer.core.instrument.MeterRegistry
 */
