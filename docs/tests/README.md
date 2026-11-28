# Tests systeme (Newman)

- `ci.postman_environment.json` : environnement utilise par le CI (gateway sur http://localhost:8080).
- `system.postman_collection.json` : **a ecrire par le Membre D** (scenarios S1 a S4 + verification de MailHog).
  Tant que ce fichier est absent, le job `system-test` du CI deploie la plateforme et attend que le gateway soit healthy,
  mais ne lance pas Newman.

Scenarios attendus : inscrire un etudiant et valider son dossier ; S1 paiement valide -> 200 CONFIRMED ;
S2 numero en 0000 -> 402 ; S3 numero en 9999 -> 202 puis CONFIRMED apres la reconciliation ; S4 dossier d'un autre -> 403 et sans jeton -> 401 ;
emails presents dans MailHog (http://localhost:8025/api/v2/messages).
