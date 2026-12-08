package de.htwberlin.fitness_tracker.workout;

import de.htwberlin.fitness_tracker.user.AppUser;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Eine Trainingseinheit eines Nutzers an einem Tag, mit ihren Saetzen. */
@Entity
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    // Die Spalte heisst workout_date, weil "date" in SQL ein Schluesselwort ist
    @Column(name = "workout_date", nullable = false)
    private LocalDate date;

    @Column(length = 500)
    private String note;

    // Saetze gehoeren zur Einheit: Sie werden mit ihr gespeichert und geloescht
    @OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("setNumber")
    private List<WorkoutSet> sets = new ArrayList<>();

    public Workout(AppUser user, LocalDate date, String note) {
        this.user = user;
        this.date = date;
        this.note = note;
    }

    protected Workout() {
    }

    /** Setzt Datum und Notiz neu (beim Bearbeiten). */
    void changeDetails(LocalDate newDate, String newNote) {
        this.date = newDate;
        this.note = newNote;
    }

    /** Ersetzt alle Saetze. Saetze, die wegfallen, loescht Hibernate (orphanRemoval). */
    void replaceSets(List<WorkoutSet> newSets) {
        sets.clear();
        newSets.forEach(set -> set.attachTo(this));
        sets.addAll(newSets);
    }

    public Long getId() { return id; }

    public AppUser getUser() { return user; }

    public LocalDate getDate() { return date; }

    public String getNote() { return note; }

    public List<WorkoutSet> getSets() { return Collections.unmodifiableList(sets); }
}
