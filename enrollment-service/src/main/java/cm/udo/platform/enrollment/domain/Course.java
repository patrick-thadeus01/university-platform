package cm.udo.platform.enrollment.domain;

/*
 * ==========================================================================
 * Course : unite d'enseignement
 * ==========================================================================
 * ROLE : Entite du catalogue avec reservation de places.
 *
 * ACTIONS A MENER :
 *   1. Champs : id, code, title, level, semester, credits, fee (long, XAF), capacity, reservedSeats, version.
 *   2. @Version pour le verrou optimiste : deux reservations simultanees ne depassent jamais la capacite.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id, Version, Column
 */
