# Alertes Grafana (a creer dans l'interface : Alerting > Alert rules)

Les alertes ne sont pas provisionnees automatiquement. Source de donnees : Prometheus.

| Alerte | Condition | Pendant |
|---|---|---|
| Service arrete | `up == 0` | 1 min |
| Erreurs serveur | `sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) > 0.1` | 2 min |
| Paiements incertains | `sum(increase(enrollment_pay_outcome_total{outcome="uncertain"}[10m])) > 3` | 0 min |

Les emails d'alerte arrivent dans MailHog (http://localhost:8025) : le service grafana du Compose est
deja configure avec GF_SMTP_HOST=mailhog:1025. Creer un "contact point" de type Email (adresse quelconque).
