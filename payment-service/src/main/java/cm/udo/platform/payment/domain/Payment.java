package cm.udo.platform.payment.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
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


//Entité Payment
@Entity @Table(name = "payments")
public class Payment {

    //Type énuméré
    public enum PaymentStatus { PENDING, SUCCESS, FAILED }
    public enum PaymentMethod { MOBILE_MONEY }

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

    public UUID getId() {
        return id;
    }

    public UUID getEnrollmentId() {
        return enrollmentId;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getProviderRef() {
        return providerRef;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setEnrollmentId(UUID enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public void setStudentId(UUID studentId) {
        this.studentId = studentId;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public void setProviderRef(String providerRef) {
        this.providerRef = providerRef;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public void setRequestHash(String requestHash) {
        this.requestHash = requestHash;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

 // + getters/setters (ou Lombok @Getter @Setter)
}