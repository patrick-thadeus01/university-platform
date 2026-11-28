package cm.udo.platform.enrollment.client;

/*
 * ==========================================================================
 * StudentClient : appel a student-service
 * Responsable : Membre C
 * ==========================================================================
 * ROLE : GET /internal/students/{id}/eligibility.
 *
 * ACTIONS A MENER :
 *   1. Appeler avec la cle interne ; reponse {studentId, dossierStatus, eligible}.
 *   2. Time-out 2 s / 3 s ; erreur reseau : 503 ou refus de l'inscription (ne pas creer d'inscription sans verification).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.client.RestClient
 *   - org.springframework.web.service.annotation.HttpExchange, GetExchange
 */
