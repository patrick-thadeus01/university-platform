package cm.udo.platform.notification.web;

/*
 * ==========================================================================
 * NotificationController : routes de lecture
 * ==========================================================================
 * ROLE : GET /api/notifications/me et PATCH /api/notifications/{id}/read.
 *
 * ACTIONS A MENER :
 *   1. me : STUDENT. read : proprietaire uniquement (403 sinon, 404 si inconnue).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.*
 *   - org.springframework.security.access.prepost.PreAuthorize
 */
