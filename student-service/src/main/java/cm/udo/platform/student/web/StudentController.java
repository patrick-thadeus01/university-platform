package cm.udo.platform.student.web;

/*
 * ==========================================================================
 * StudentController : routes du dossier
 * ==========================================================================
 * ROLE : GET/PUT /api/students/me, POST /api/students/me/dossier/submit, GET /api/students/{id}, PATCH /api/students/{id}/dossier-status.
 *
 * ACTIONS A MENER :
 *   1. Annoter chaque route avec @PreAuthorize selon le Referentiel 1.4 (STUDENT, REGISTRAR, ADMIN).
 *   2. Deleguer a StudentService ; renvoyer 200/400/401/403/404/409 selon la route.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.*
 *   - org.springframework.security.access.prepost.PreAuthorize
 *   - jakarta.validation.Valid
 */
