## Ce que fait cette Pull Request
<!-- Une phrase. Lier la carte du tableau Scrum : Closes #numero -->

## Definition of Done (cocher TOUT avant de demander la relecture)
- [ ] Fonctionne dans Swagger ou Postman (cas normal, cas d'erreur, appel sans jeton)
- [ ] Au moins un test qui passe (`mvn -B verify` dans le dossier du service)
- [ ] Les noms respectent le Referentiel (docs/contracts/api.md et events.md)
- [ ] Aucun secret ni fichier .env dans le commit
- [ ] La PR vise `develop` (jamais `main`) et ne touche que le dossier de mon service
