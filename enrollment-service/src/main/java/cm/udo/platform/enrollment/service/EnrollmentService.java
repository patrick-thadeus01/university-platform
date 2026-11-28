package cm.udo.platform.enrollment.service;

/*
 * ==========================================================================
 * EnrollmentService : creation et annulation
 * Responsable : Membre C
 * ==========================================================================
 * ROLE : Regles metier de l'inscription.
 *
 * ACTIONS A MENER :
 *   1. create : verifier l'eligibilite via StudentClient (403 si dossier non VALIDATED), refuser le doublon (409), reserver les places (409 SEATS_UNAVAILABLE), calculer le montant, statut PENDING_PAYMENT, expiration a 48 h.
 *   2. cancel : seulement si PENDING_PAYMENT (sinon 409) ; liberer les places.
 *   3. Controle du proprietaire a chaque lecture (studentId du jeton).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.stereotype.Service
 *   - org.springframework.transaction.annotation.Transactional
 *   - org.springframework.cache.annotation.CacheEvict
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Tout dans UNE transaction : reservation des places et creation de l'inscription.
 */
