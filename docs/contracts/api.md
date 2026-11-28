# Contrats d'API (Referentiel v2.6)

Tous les appels passent par le gateway (`http://localhost:8080`) sous `/api`.
Les routes `/internal/**` ne sont PAS exposees par le gateway et exigent l'en-tete `X-Internal-Key`.
Format d'erreur unique : `{timestamp, status, code, message, path}`.

## student-service (8081)
| Methode et URL | Role | Corps / resultat | Codes |
|---|---|---|---|
| POST /api/auth/register | public | {email, password, firstName, lastName, dateOfBirth, phone} -> {studentId, email} | 201, 400, 409 |
| POST /api/auth/login | public | {email, password} -> {accessToken, expiresIn} | 200, 401 |
| GET /api/students/me | STUDENT | dossier | 200, 401 |
| PUT /api/students/me | STUDENT | champs modifiables | 200, 400, 401 |
| POST /api/students/me/dossier/submit | STUDENT | INCOMPLETE -> SUBMITTED | 200, 409 |
| GET /api/students/{id} | REGISTRAR, ADMIN ; STUDENT si studentId = id | dossier | 200, 401, 403, 404 |
| PATCH /api/students/{id}/dossier-status | REGISTRAR | {status: VALIDATED\|REJECTED, comment} | 200, 400, 403, 404 |
| GET /internal/students/{id}/eligibility | cle interne | {studentId, dossierStatus, eligible} | 200, 401, 404 |

## enrollment-service (8082)
| Methode et URL | Role | Corps / resultat | Codes |
|---|---|---|---|
| GET /api/courses | STUDENT, REGISTRAR | liste des UE (cache 1 h) | 200 |
| POST /api/enrollments | STUDENT | {academicYear, level, courseIds[]} -> {enrollmentId, status: PENDING_PAYMENT, amountDue} | 201, 400, 403, 409 |
| GET /api/enrollments/me | STUDENT | inscriptions | 200 |
| GET /api/enrollments/{id} | proprietaire, REGISTRAR, ADMIN | inscription | 200, 403, 404 |
| POST /api/enrollments/{id}/pay | STUDENT proprietaire | {method, phoneNumber} -> statut (aucun en-tete d'idempotence cote etudiant) | 200 CONFIRMED ; 402 PAYMENT_FAILED ; 202 PAYMENT_UNCERTAIN ; 403 ; 404 ; 409 |
| DELETE /api/enrollments/{id} | STUDENT proprietaire | annulation (PENDING_PAYMENT seulement) | 204, 403, 404, 409 (optionnel) |
| GET /api/results/me?academicYear= | STUDENT | resultats (cache 5 min) | 200 (optionnel) |
| POST /api/results | REGISTRAR | {studentId, courseId, academicYear, score} | 201, 400, 404 (optionnel) |

## payment-service (8083)
| Methode et URL | Role | Corps / resultat | Codes |
|---|---|---|---|
| POST /internal/payments + `Idempotency-Key` | cle interne | {enrollmentId, studentId, amount, currency, method, phoneNumber} -> {paymentId, status} | 201 ; 200 (rejeu) ; 409 ; 400 |
| GET /internal/payments/by-enrollment/{enrollmentId} | cle interne | dernier paiement | 200, 404 |
| GET /api/payments/me | STUDENT | paiements | 200 |
| GET /api/payments/{id} | proprietaire, FINANCE, ADMIN | paiement | 200, 403, 404 |
| GET /api/payments?status=&from=&to= | FINANCE, ADMIN | liste filtree | 200 |
| POST /api/payments/reconciliation/run ; GET .../reports | FINANCE, ADMIN | rapprochement fournisseur | 202 ; 200 (optionnel) |

## notification-service (8084)
| Methode et URL | Role | Corps / resultat | Codes |
|---|---|---|---|
| GET /api/notifications/me | STUDENT | notifications | 200 |
| PATCH /api/notifications/{id}/read | proprietaire | marque comme lue | 200, 403, 404 |

Simulateur de paiement : numero finissant par `0000` = refus ; `9999` = reponse apres 8 s ; autre = succes.
