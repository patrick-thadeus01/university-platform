package cm.udo.platform.enrollment.config;

/*
 * ==========================================================================
 * RestClientConfig : clients HTTP vers student et payment
 * Responsable : Patrick
 * ==========================================================================
 * ROLE : Deux RestClient avec time-out distincts.
 *
 * ACTIONS A MENER :
 *   1. Construire les clients a partir du RestClient.Builder fourni par Spring (necessaire pour la propagation des traces).
 *   2. student : connexion 2 s, reponse 3 s. payment : connexion 2 s, reponse 5 s (valeurs dans app.clients.*).
 *   3. Ajouter l'en-tete X-Internal-Key et recopier X-Correlation-Id (intercepteur).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.client.RestClient
 *   - org.springframework.http.client.JdkClientHttpRequestFactory, ClientHttpRequestInterceptor
 *   - java.net.http.HttpClient
 *   - java.time.Duration
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Time-out obligatoire : sans lui un service lent bloque tous les appels.
 */
