# Contrats d'evenements RabbitMQ (Referentiel v2.6)

Exchange `university.events` (topic, durable). Messages persistants.
Enveloppe : `{eventId, eventType, occurredAt, correlationId, payload}`.
Le `payload` contient `studentId`, `email`, `fullName` plus les champs metier.

| Evenement | Producteur | Consommateurs | Notification creee |
|---|---|---|---|
| student.registered | student-service | notification-service | WELCOME |
| payment.completed | payment-service | enrollment-service, notification-service | PAYMENT_RECEIPT |
| payment.failed | payment-service | enrollment-service, notification-service | PAYMENT_FAILED |
| enrollment.confirmed | enrollment-service | notification-service | ENROLLMENT_CONFIRMED |
| enrollment.rejected | enrollment-service | notification-service | ENROLLMENT_REJECTED |

Files : `enrollment.payment-events.queue` (liee a `payment.*`) et `notification.events.queue`
(liee a `student.*`, `payment.*`, `enrollment.*`), chacune avec sa file d'erreurs `*.dlq`.

Regle : chaque consommateur deserialise vers SA PROPRE classe (type mapper INFERRED), jamais vers une classe d'un autre service.
`enrollment-service` n'agit sur un evenement de paiement que si l'inscription est `PAYMENT_UNCERTAIN`.
