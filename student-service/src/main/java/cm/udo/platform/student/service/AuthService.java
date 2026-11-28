package cm.udo.platform.student.service;

/*
 * ==========================================================================
 * AuthService : inscription et connexion
 * ==========================================================================
 * ROLE : Creer les comptes et delivrer les jetons.
 *
 * ACTIONS A MENER :
 *   1. register : refuser un email deja pris (409), hacher le mot de passe (BCrypt), creer User + Student, publier student.registered.
 *   2. login : verifier l'email et le mot de passe, renvoyer un jeton avec les 4 claims ; echec : 401 (meme message pour email inconnu et mot de passe faux).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.stereotype.Service
 *   - org.springframework.transaction.annotation.Transactional
 *   - org.springframework.security.crypto.password.PasswordEncoder
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Declarer un bean PasswordEncoder (BCryptPasswordEncoder) dans SecurityConfig.
 */
