package cm.udo.platform.enrollment.domain;

/*
 * ==========================================================================
 * Course : unite d'enseignement
 * ==========================================================================
 * ROLE : Entite du catalogue avec reservation de places.
 *
 * ACTIONS A MENER :
 *   1. Champs : id, code, title, level, semester, credits, fee (long, XAF), capacity, reservedSeats, version.
 *   2. @Version pour le verrou optimiste : deux reservations simultanees ne depassent jamais la capacite.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - jakarta.persistence.Entity, Id, Version, Column
 */
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String level;

    @Column(nullable = false)
    private String semester;

    @Column(nullable = false)
    private int credits;

    @Column(nullable = false)
    private long fee;

    @Column(nullable = false)
    private int capacity;

    @Column(name = "reserved_seats", nullable = false)
    private int reservedSeats;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Course() {
    }

    public Course(
            UUID id,
            String code,
            String title,
            String level,
            String semester,
            int credits,
            long fee,
            int capacity,
            int reservedSeats
    ) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.level = level;
        this.semester = semester;
        this.credits = credits;
        this.fee = fee;
        this.capacity = capacity;
        this.reservedSeats = reservedSeats;
    }

    public boolean hasAvailableSeats(int requestedSeats) {
        return requestedSeats > 0 && (this.reservedSeats + requestedSeats) <= this.capacity;
    }

    public void reserveSeats(int seats) {
        if (!hasAvailableSeats(seats)) {
            throw new IllegalStateException("Capacité insuffisante pour l'UE " + this.code);
        }
        this.reservedSeats += seats;
    }

    public void releaseSeats(int seats) {
        if (seats < 0 || seats > this.reservedSeats) {
            throw new IllegalArgumentException("Nombre de places à libérer invalide");
        }
        this.reservedSeats -= seats;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public long getFee() {
        return fee;
    }

    public void setFee(long fee) {
        this.fee = fee;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getReservedSeats() {
        return reservedSeats;
    }

    public void setReservedSeats(int reservedSeats) {
        this.reservedSeats = reservedSeats;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}