package cm.udo.platform.student.service;

/*
 * ==========================================================================
 * StudentService : gestion du dossier
 * ==========================================================================
 * ROLE : Lire, modifier, soumettre et valider les dossiers.
 *
 * ACTIONS A MENER :
 *   1. getMe (avec @Cacheable), updateMe (avec @CacheEvict), submitDossier (INCOMPLETE vers SUBMITTED, sinon 409).
 *   2. setStatus (REGISTRAR) : VALIDATED ou REJECTED avec commentaire ; vider le cache.
 *   3. getById : autorise si role REGISTRAR ou ADMIN, ou si studentId du jeton = id demande ; sinon 403 (le 404 vient APRES).
 *   4. eligibility : eligible = dossier VALIDATED.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.cache.annotation.Cacheable, CacheEvict
 *   - org.springframework.stereotype.Service
 *   - org.springframework.transaction.annotation.Transactional
 */
