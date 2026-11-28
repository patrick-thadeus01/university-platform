package cm.udo.platform.student.web;

/*
 * ==========================================================================
 * InternalStudentController : route interne d'eligibilite
 * ==========================================================================
 * ROLE : GET /internal/students/{id}/eligibility (appelee par enrollment-service).
 *
 * ACTIONS A MENER :
 *   1. Renvoyer {studentId, dossierStatus, eligible} ; 404 si etudiant inconnu.
 *   2. Protegee par la cle interne uniquement.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.RestController, GetMapping, PathVariable
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ne jamais exposer cette route par le gateway.
 */
