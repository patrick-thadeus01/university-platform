package cm.udo.platform.enrollment.domain;

/*
 * ==========================================================================
 * Enrollment : inscription
 * ==========================================================================
 * ROLE : Entite centrale du processus.
 *
 * ACTIONS A MENER :
 *   1. Champs : id, studentId, academicYear, level, status : EnrollmentStatus, totalAmount (long), expiresAt, paymentAttempts, currentPaymentKey, createdAt, version.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id, Version, Enumerated
 *   - java.time.Instant
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - studentId est un simple identifiant : aucune association JPA vers un autre service.
 */
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "student_id", nullable = false, updatable = false)
    private UUID studentId;

    @Column(name = "academic_year", nullable = false)
    private String academicYear;

    @Column(nullable = false)
    private String level;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus status;

    @Column(name = "total_amount", nullable = false)
    private long totalAmount;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "payment_attempts", nullable = false)
    private int paymentAttempts;

    @Column(name = "current_payment_key")
    private String currentPaymentKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Enrollment() {
    }

    public Enrollment(
            UUID id,
            UUID studentId,
            String academicYear,
            String level,
            EnrollmentStatus status,
            long totalAmount,
            Instant expiresAt,
            int paymentAttempts,
            String currentPaymentKey,
            Instant createdAt
    ) {
        this.id = id;
        this.studentId = studentId;
        this.academicYear = academicYear;
        this.level = level;
        this.status = status;
        this.totalAmount = totalAmount;
        this.expiresAt = expiresAt;
        this.paymentAttempts = paymentAttempts;
        this.currentPaymentKey = currentPaymentKey;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public void setStudentId(UUID studentId) {
        this.studentId = studentId;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public int getPaymentAttempts() {
        return paymentAttempts;
    }

    public void setPaymentAttempts(int paymentAttempts) {
        this.paymentAttempts = paymentAttempts;
    }

    public String getCurrentPaymentKey() {
        return currentPaymentKey;
    }

    public void setCurrentPaymentKey(String currentPaymentKey) {
        this.currentPaymentKey = currentPaymentKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
