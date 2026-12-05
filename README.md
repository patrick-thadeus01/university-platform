# university-platform : squelette du projet DAP 417

Plateforme universitaire integree (architecture orientee services) : `gateway`, `student-service`,
`enrollment-service`, `payment-service`, `notification-service`.

**Ce depot est le projet SANS le code metier.** Il contient toute la structure, les dependances, les
configurations, Docker, la CI/CD, l'observabilite et Terraform, ainsi que des fichiers Java qui ne contiennent
que des **commentaires** : pour chaque fichier, le role, les actions a mener, les imports a utiliser et les
pieges a eviter. Il applique le *Guide de realisation* (`docs/Guide_de_realisation_DAP417.pdf`, Referentiel v2.7).

## 1. Ce qui a ete integre

| Element | Contenu | Guide |
|---|---|---|
| **5 modules Maven** | `pom.xml` Spring Boot **3.5.16**, Java 21, toutes les dependances de chaque service (tableau 2) | Partie 4 |
| **Point d'entree + test de fumee** | `XxxApplication.java` et `XxxApplicationTests.java` par service (voir 3) | Partie 4 |
| **122 fichiers Java commentes** | `package` + un seul commentaire (role, **actions a mener**, **imports a utiliser**, **attention aux conflits**, responsable), dans `src/main` et `src/test` | Partie 4 |
| **Configuration** | `application.yml` (local), `application-docker.yml`, `application-test.yml` (H2), `logback-spring.xml` (correlation ID, Loki par profil) | Parties 4, 5, 6 |
| **Securite (configuration)** | JWT (`JWT_SECRET`), cle interne (`INTERNAL_API_KEY`), `/internal/**` jamais route par le gateway | Referentiel 1.3 |
| **Resilience (configuration)** | Time-out 2 s / 5 s, Resilience4j `paymentClient` : retry exponentiel avec alea, circuit breaker (optionnel) ; reconciliation toutes les 5 min ; simulateur de paiement | Referentiel 1.7 |
| **Messagerie / cache** | RabbitMQ (confirmations d'envoi), Redis avec prefixes `student:` et `enrollment:` et TTL | Parties 1, 4 |
| **Docker** | 5 `Dockerfile` en 2 etapes (JDK 21 puis JRE 21, utilisateur non root, curl), `docker-compose.yml` (healthchecks sur les ports de gestion), `docker-compose.prod.yml` | Parties 4, 5, 7 |
| **Observabilite** | Prometheus (5 cibles), Grafana (source + **tableau de bord de 8 panneaux**), Loki et Tempo (profil `observability-plus`), instructions des 3 alertes | Partie 6 |
| **CI/CD** | `ci.yml` : build-test, integration, docker-build, system-test, **ci-ok** ; `cd.yml` : publication GHCR, deploiement SSH optionnel ; modeles de PR et de tache | Partie 5 |
| **Terraform** | EC2 (x86, IMDSv2, disque chiffre), groupe de securite (SSH depuis une IP, 8080), cle SSH, `user_data` (Docker, Compose, swap) ; `bootstrap/` pour l'etat S3 | Partie 7 |
| **Documentation** | Contrats d'API et d'evenements, liste des diagrammes, README des tests, guide PDF | Parties 3, 5 |

### Fichiers Java commentes par service

| Service | `src/main` (dont l'Application) | `src/test` (dont le test de fumee) |
|---|---|---|
| `student-service` | 31 | 4 |
| `enrollment-service` | 40 | 4 |
| `payment-service` | 21 | 4 |
| `notification-service` | 20 | 2 |
| `gateway` | 4 | 2 |

## 2. Dependances par service

| Dependance | student | enrollment | payment | notification | gateway |
|---|:-:|:-:|:-:|:-:|:-:|
| Spring Web, Validation, springdoc 2.8.9 (Swagger) | oui | oui | oui | oui | non |
| Spring Cloud Gateway (WebFlux, BOM 2025.0.3) | non | non | non | non | oui |
| Actuator + Micrometer Prometheus | oui | oui | oui | oui | oui |
| Data JPA + PostgreSQL | oui | oui | oui | oui | non |
| Spring Security + jjwt 0.12.6 | oui | oui | oui | oui | jjwt seul |
| Spring AMQP (RabbitMQ) | oui | oui | oui | oui | non |
| Data Redis + Cache | oui | oui | non | non | non |
| Mail | non | non | non | oui | non |
| Resilience4j 2.3.0 + AOP | non | oui | non | non | non |
| Loki4j 1.5.2 (logs, actif avec le profil `loki`) | oui | oui | oui | oui | oui |
| Tests : starter-test, security-test, H2 | oui | oui | oui | oui | starter-test |

Niveau 3 (traces Tempo) : deux dependances OpenTelemetry sont **en commentaire** dans chaque `pom.xml`.
Lombok n'est pas inclus (optionnel dans le guide).

## 3. Ce qui n'est volontairement PAS dans le projet

- **Tout le code metier** : entites, depots, services, controleurs, DTO, filtres, clients, ecouteurs, taches planifiees.
  Chaque fichier correspondant existe, avec ses instructions en commentaire.
- La collection Postman systeme (Membre D), les diagrammes `.drawio`, la maquette, les alertes Grafana
  (a creer dans l'interface), les `INSERT` de `data.sql`.

**Exceptions (seul code reel du projet) :**
1. `XxxApplication.java` : 8 lignes pour que chaque service demarre, que l'image Docker se construise et que le CI soit vert.
2. `XxxApplicationTests.java` : test de fumee (`contextLoads`).
3. **Exclusion TEMPORAIRE de Spring Security** dans `application.yml` des 4 services (3 classes). Sans elle, la securite par
   defaut bloquerait `/actuator/health` et les healthchecks Docker echoueraient. **A supprimer quand `SecurityConfig` est ecrit**
   (c'est indique dans le commentaire du fichier et dans `application.yml`).

## 4. Demarrage rapide

```bash
cp .env.example .env
docker compose up -d postgres redis rabbitmq mailhog      # infrastructure seule
docker compose ps                                          # postgres, redis, rabbitmq : (healthy)
```
Ouvrir **un seul dossier de service** dans IntelliJ (File > Open > son `pom.xml`) et lancer la classe `XxxApplication`.
Verifier `http://localhost:908x/actuator/health` (9081 student, 9082 enrollment, 9083 payment, 9084 notification, 9080 gateway)
: reponse `{"status":"UP"}`. Les tests d'un service : `mvn -B verify` dans son dossier (ou l'onglet Maven d'IntelliJ).

Toute la plateforme : `docker compose up -d --build`. Avec observabilite :
`docker compose --profile observability up -d` (Prometheus 9090, Grafana 3000, mot de passe dans `.env`).
Logs dans Loki : `APP_PROFILES=docker,loki docker compose --profile observability --profile observability-plus up -d`.

## 5. Repartition et branches

| Membre | Branche | Dossiers |
|---|---|---|
| Patrick | `feature/gateway-infra` | `gateway/`, `infra/`, `.github/`, `client/` et orchestration d'`enrollment-service` (fichiers marques Responsable : Patrick) |
| B | `feature/student-service` | `student-service/` |
| C | `feature/enrollment-service` | `enrollment-service/` |
| D | `feature/payment-service`, `feature/notification-service` | `payment-service/`, `notification-service/` |

Chaque fichier Java indique son responsable lorsqu'il differe du proprietaire du service. Branches `main` et `develop`
protegees ; protection a configurer avec le controle unique **`ci-ok`**.

## 6. Ajustements par rapport au guide (a connaitre)

1. **Toutes les dependances sont deja presentes** (le guide de demarrage disait de les ajouter au fil des jours).
   Pour que les services demarrent et que `contextLoads` passe : exclusion temporaire de Spring Security (3 ci-dessus),
   profil de test sur H2, `spring.sql.init.mode: never` (a passer a `always` quand `data.sql` aura ses `INSERT`).
   Les services **a base de donnees** demandent PostgreSQL et RabbitMQ (et Redis pour student et enrollment) pour demarrer en local.
2. **Gateway inclus des maintenant** : Spring Cloud **2025.0.3**, starter `spring-cloud-starter-gateway-server-webflux`, routes sous
   `spring.cloud.gateway.server.webflux.routes`. Le guide disait que le squelette viendrait le 1er decembre.
3. **Retry : `max-attempts: 3` = 3 appels au total** (1 appel + 2 reprises, attentes d'environ 500 ms puis 1 s). Le guide parlait
   d'attentes 500 ms, 1 s, 2 s : il faut `max-attempts: 4` pour obtenir la troisieme attente.
4. **`cd.yml` copie aussi `infra/postgres/init.sql`** sur le serveur (oubli du guide : le Compose de production le monte).
5. **Controle `ci-ok`** ajoute a `ci.yml` : a exiger dans la protection de branche (les controles a matrice portent des noms
   du type `build-test (gateway)`).
6. **Tracing desactive par defaut** (`TRACING_ENABLED=false`) ; **Loki4j actif seulement avec le profil `loki`**.
7. **`system-test` ne lance Newman que si `docs/tests/system.postman_collection.json` existe** ; sinon il verifie seulement que la
   plateforme demarre. Aucun test d'integration n'existe encore : le job `integration` passe a vide.
8. **Ports publies** : en developpement, les ports 8081 a 8084 sont publies (Swagger direct) ; en production seul 8080 l'est.
   Les ports de gestion ne sont jamais publies.
9. **Region Terraform par defaut : `eu-north-1` (Stockholm)** : c'est la region imposee a un compte AWS « nouvelle experience » ouvert au Cameroun
   (compte classique : mettre `region = "eu-west-3"` dans `terraform.tfvars`). L'image Amazon Linux est maintenant cherchee avec `aws_ami`
   (et non plus par un parametre SSM) : l'utilisateur IAM n'a besoin que de `AmazonEC2FullAccess` et `AmazonS3FullAccess`.
10. **Terraform suppose un reseau par defaut (default VPC)** dans la region et le type `c7i-flex.large` disponible : voir les commandes de
   verification dans le guide (Partie 7, §7.12). Si le type n'existe pas a Stockholm, utiliser un autre type x86 eligible (`t3.small`).

## 7. Ce que je n'ai pas pu verifier (a controler au premier lancement)

Mon environnement n'avait **ni Maven, ni Docker, ni Terraform, ni acces a Maven Central** : le projet n'a donc **pas ete compile ni
demarre**. Verifie : syntaxe de tous les YAML, XML, JSON et du script shell ; les 122 fichiers Java commentes **compilent** (javac ; les 10 fichiers de demarrage, eux, demandent Spring et n'ont pas pu etre compiles) ;
coherence des ports, noms et healthchecks entre pom, Dockerfile, Compose, Prometheus et Grafana.

A confirmer au premier `mvn -B verify` / `docker compose up` / `terraform validate` :
- Les versions : **springdoc 2.8.9**, **jjwt 0.12.6**, **resilience4j 2.3.0**, **loki4j 1.5.2**, **Spring Cloud 2025.0.3**
  (si une version est introuvable, prendre la plus proche sur Maven Central).
- Le prefixe des routes du gateway `spring.cloud.gateway.server.webflux.routes` : si le gateway repond 404 partout, c'est le premier suspect.
- Les versions des actions GitHub (`checkout@v4`, `setup-java@v4`, `docker/*`) : passer a la derniere majeure indiquee par GitHub.
- Les images epinglees (prometheus v2.55.1, grafana 11.3.0, loki 3.2.1, tempo 2.6.1) et la configuration Tempo.
- Terraform : `terraform init && terraform validate` avant tout `apply` ; type d'instance eligible dans votre region (commande en Partie 7).
- Sur Mac a puce Apple : ajouter `platform: linux/amd64` au service `mailhog`.
Spring Boot 3.5 n'est plus maintenu depuis le 30 juin 2026 : a citer comme limite dans le document de conception.

## 8. Premieres actions (Sprint 1)

1. Chacun cree sa branche (`feature/...`), lance l'infrastructure et son service, puis ouvre le fichier Java de sa premiere tache.
2. Lire le commentaire du fichier : **actions a mener**, imports, attention. Ecrire le code, supprimer au fur et a mesure les
   commentaires devenus inutiles, tester dans Swagger, faire la Pull Request (modele fourni).
3. Patrick livre `JwtService`, `JwtAuthFilter`, `InternalApiKeyFilter` et `CorrelationIdFilter` le mercredi 2 decembre, puis chacun les
   copie dans son service (changer le `package`) et retire l'exclusion de Spring Security.

## Arborescence

```
university-platform/
├── README.md                         (ce fichier)
├── .env.example / .gitignore
├── docker-compose.yml                (developpement : infra + 5 services + profils observabilite)
├── docker-compose.prod.yml           (production : images GHCR, seul le port 8080 publie)
├── gateway/                          (Spring Cloud Gateway, port 8080, gestion 9080)
├── student-service/                  (port 8081, gestion 9081)
├── enrollment-service/               (port 8082, gestion 9082)
├── payment-service/                  (port 8083, gestion 9083)
├── notification-service/             (port 8084, gestion 9084)
│     chacun : pom.xml, Dockerfile, .dockerignore, src/main/java (commentaires),
│              src/main/resources (application*.yml, logback-spring.xml), src/test
├── infra/
│   ├── postgres/init.sql             (cree les 4 bases)
│   ├── prometheus/prometheus.yml     (5 cibles, ports de gestion)
│   ├── grafana/                      (provisioning, tableau de bord 8 panneaux, ALERTES.md)
│   ├── tempo/tempo.yml               (niveau 3, optionnel)
│   └── terraform/                    (EC2 + groupe de securite + cle SSH ; bootstrap/ = etat S3)
├── docs/
│   ├── Guide_de_realisation_DAP417.pdf
│   ├── contracts/api.md, events.md   (contrats du Referentiel v2.7)
│   ├── diagrams/README.md            (liste des .drawio a creer)
│   └── tests/                        (environnement Newman ; collection a ecrire)
└── .github/
    ├── workflows/ci.yml, cd.yml
    ├── pull_request_template.md
    └── ISSUE_TEMPLATE/tache.md
```
