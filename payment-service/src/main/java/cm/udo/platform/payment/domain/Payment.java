package cm.udo.platform.payment.domain;

/*
 * ==========================================================================
 * Payment : paiement
 * ==========================================================================
 * ROLE : Entite JPA avec cle d'idempotence unique.
 *
 * ACTIONS A MENER :
 *   1. Champs : id, enrollmentId, studentId, amount (long), currency, method, status, providerRef, failureReason, idempotencyKey, requestHash, createdAt, updatedAt.
 *   2. Contrainte d'UNICITE sur idempotencyKey (@Column(unique = true)).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id, Column, Enumerated
 *   - java.time.Instant
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - La contrainte d'unicite est ce qui garantit l'absence de double debit.
 */

//Type énuméré
public enum PaymentStatus { PENDING, SUCCESS, FAILED }
public enum PaymentMethod { MOBILE_MONEY }

//Entité Payment
@Entity @Table(name = "payments")
public class Payment {

    //Clé primaire
    @Id @GeneratedValue 
    private UUID id;

    private UUID enrollmentId;

    private UUID studentId;

    private long amount;

    private String currency;

    @Enumerated(EnumType.STRING) 
    private PaymentMethod method;

    @Enumerated(EnumType.STRING) 
    private PaymentStatus status;

    private String providerRef;

    private String failureReason;

    //Clé fournie par l'eétudiant: évite qu'un étudiant ne paye 2 fois
    @Column(unique = true, nullable = false) 
    private String idempotencyKey;

    private String requestHash;

    private Instant createdAt;

    private Instant updatedAt;

 // + getters/setters (ou Lombok @Getter @Setter)
}