# Fitness-Tracker

Web-App, die Fitnessdaten an einem Ort zusammenfasst, speichert und auswertet: Gym, Laufen, Schlaf, Kalorien und mehr.

## Projektbeschreibung

Nutzer sammeln ihre Daten rund um Fitness in einer App:

- **Training**: Gym-Workouts (Übung, Gewicht, Wiederholungen) und Läufe
- **Schlaf und Ernährung**: Schlafdauer, Kalorien

Die Daten werden dauerhaft gespeichert und ausgewertet. Mehrere Accounts werden unterstützt.

## Auswertung: Formeln und KI

| Teil | Aufgabe |
|---|---|
| **Formeln (Backend)** | Tracking und Berechnungen laufen deterministisch im Backend, z. B. Progress, nächstes Trainingsgewicht und Kalorien. Sie sind per Unit-Test prüfbar. |
| **KI** | Prüft die berechneten Ergebnisse und gibt Hinweise. Grundlage sind Prompts und Wissen (Knowledge), die wir ihr mitgeben. Die KI erklärt die Berechnungen nicht und rechnet nicht selbst. |

## Funktionen

| Bereich | Inhalt | Status |
|---|---|---|
| Workouts | Einträge anlegen, anzeigen und löschen | umgesetzt: `GET`, `POST` und `DELETE /workouts` |
| Tracking und Berechnung | Progress, nächste Übung, Kalorien per Formel | geplant |
| Accounts | Mehrere Nutzer, Anmeldung | geplant |
| App-Anbindung | Daten aus Fitness- und Ernährungs-Apps über APIs (z. B. Strava, Whoop, YAZIO), sofern ein Zugang verfügbar ist | geplant |
| KI-Hinweise | Prüfung der Ergebnisse, Hinweise anhand von Prompts und Knowledge | geplant |

## Architektur

- **Backend**: Spring Boot (Java), REST-API mit JSON
- **Frontend**: Vue.js, eigenes Repository
- **Datenbank**: PostgreSQL

## Stand

- Spring-Boot-Backend mit Entity `WorkoutEntry` (id, date, exercise, weightKg, reps), gespeichert in PostgreSQL (Spring Data JPA, Hibernate)
- `GET /workouts` liefert die neuesten Einträge (höchstens 500), `POST /workouts` legt einen Eintrag an (mit Validierung)
- `DELETE /workouts/{id}` löscht einen Eintrag: Antwort 204 ohne Inhalt, oder 404, wenn es die id nicht gibt
- CORS erlaubt dem Frontend `GET`, `POST` und `DELETE`; die erlaubten Adressen kommen aus der Umgebungsvariable `ALLOWED_ORIGINS` (lokal `http://localhost:5173`)
- Läuft auf Render (Docker), Frontend: https://github.com/999cronix/fitness-tracker-frontend

## Datenbank

Die Zugangsdaten stehen nicht im Code, sondern kommen aus Umgebungsvariablen (siehe `src/main/resources/application.properties`):

| Variable | Bedeutung |
|---|---|
| `DB_URL` | `jdbc:postgresql://<hostname>:5432/<datenbank>` (ohne Benutzer und Passwort) |
| `DB_USER` | Datenbank-Benutzer |
| `DB_PASSWORD` | Passwort |

Es gibt keine Standardwerte. Fehlt eine Variable, startet die Anwendung nicht. So landen die Einträge nie still in einer Datenbank im Arbeitsspeicher. Auf Render setzt man die Variablen im Backend-Service unter „Environment". Die Tests laufen gegen eine H2-Datenbank im Arbeitsspeicher, die `build.gradle` für sie setzt.

## Starten

Voraussetzung: Java 25 und eine PostgreSQL-Datenbank (lokal oder auf Render).

    git clone https://github.com/999cronix/fitness-tracker.git
    cd fitness-tracker
    export DB_URL=jdbc:postgresql://localhost:5432/fitness
    export DB_USER=<benutzer>
    export DB_PASSWORD=<passwort>
    ./gradlew bootRun

Danach im Browser öffnen: http://localhost:8080/workouts

Tests: `./gradlew test`

## Team

- 999cronix
- JustinM27
