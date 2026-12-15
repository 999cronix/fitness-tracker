package de.htwberlin.fitness_tracker.exercise;

import de.htwberlin.fitness_tracker.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.Locale;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Eine Uebung, z. B. Bankdruecken. Ohne Besitzer ist es eine Standarduebung fuer alle,
 * mit Besitzer eine eigene Uebung, die nur dieser Nutzer sieht.
 */
@Entity
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** Der Name in Kleinbuchstaben. Die Datenbank haelt ihn pro Besitzer eindeutig (Migration V3). */
    @Column(name = "name_key", nullable = false, length = 100)
    private String nameKey;

    // Als Text speichern (VARCHAR), damit PostgreSQL und H2 dasselbe Schema haben
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private ExerciseCategory category;

    /** null bedeutet Standarduebung. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    public Exercise(String name, ExerciseCategory category, AppUser owner) {
        this.name = name;
        this.nameKey = name.toLowerCase(Locale.ROOT);
        this.category = category;
        this.owner = owner;
    }

    protected Exercise() {
    }

    /** @return true, wenn es eine Standarduebung ohne Besitzer ist */
    public boolean isStandard() {
        return owner == null;
    }

    /** @return true, wenn der Nutzer die Uebung verwenden darf (Standarduebung oder eigene) */
    public boolean isVisibleFor(AppUser user) {
        return isStandard() || isOwnedBy(user);
    }

    /** @return true, wenn der Nutzer der Besitzer ist */
    public boolean isOwnedBy(AppUser user) {
        return owner != null && owner.getId().equals(user.getId());
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public ExerciseCategory getCategory() { return category; }
}
