package de.htwberlin.fitness_tracker.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Ein Nutzer der App. Angelegt wird er automatisch bei seiner ersten Anfrage mit gueltigem Token.
 * Name, E-Mail und Passwort verwaltet Okta; hier steht nur die Okta-Nutzer-ID.
 */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nutzer-ID aus dem Okta-Token (Claim "sub"), eindeutig pro Nutzer. */
    @Column(name = "auth_subject", nullable = false, unique = true)
    private String authSubject;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Wie viele Trainings pro Woche der Nutzer anstrebt (1 bis 7). */
    @Column(name = "weekly_goal", nullable = false)
    private int weeklyGoal = 3;

    public AppUser(String authSubject, Instant createdAt) {
        this.authSubject = authSubject;
        this.createdAt = createdAt;
    }

    protected AppUser() {
    }

    public Long getId() { return id; }

    public String getAuthSubject() { return authSubject; }

    public Instant getCreatedAt() { return createdAt; }

    public int getWeeklyGoal() { return weeklyGoal; }

    public void changeWeeklyGoal(int goal) { this.weeklyGoal = goal; }
}
