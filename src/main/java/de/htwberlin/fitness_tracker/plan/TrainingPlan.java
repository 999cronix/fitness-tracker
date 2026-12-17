package de.htwberlin.fitness_tracker.plan;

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
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ein Trainingsplan eines Nutzers. */
@Entity
@Table(name = "training_plan")
public class TrainingPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false, length = 100)
    private String name;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<PlanItem> items = new ArrayList<>();

    public TrainingPlan(AppUser user, String name) {
        this.user = user;
        this.name = name;
    }

    protected TrainingPlan() {
    }

    public void rename(String newName) {
        this.name = newName;
    }

    public void replaceItems(List<PlanItem> newItems) {
        items.clear();
        newItems.forEach(item -> item.assignTo(this));
        items.addAll(newItems);
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public List<PlanItem> getItems() { return Collections.unmodifiableList(items); }
}
