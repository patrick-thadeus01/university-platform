package cm.udo.platform.payment.web;

/*
 * ==========================================================================
 * PaymentController : routes publiques
 * ==========================================================================
 * ROLE : GET /api/payments/me, /{id}, liste filtree.
 *
 * ACTIONS A MENER :
 *   1. me : STUDENT. {id} : proprietaire, FINANCE ou ADMIN (403 sinon). Liste : FINANCE ou ADMIN.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.security.access.prepost.PreAuthorize
 */
