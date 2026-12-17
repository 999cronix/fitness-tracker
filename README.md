# Fitness-Tracker

[![CI](https://github.com/999cronix/fitness-tracker/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/999cronix/fitness-tracker/actions/workflows/ci.yml)

Ein Trainingstagebuch für das Gym: Sätze mit Gewicht und Wiederholungen erfassen, am Handy auch live während des Trainings. Die App sagt per nachvollziehbarer Formel, welches Gewicht beim nächsten Mal dran ist. Fortschritt, Wochenziel und Trainingspläne zeigen, ob man dranbleibt.

Projekt im Modul Webtechnologien (Prof. Dr. Arif Wider, Übungsgruppe 1, HTW Berlin).

## Online

- App: https://fitness-tracker-frontend-otf9.onrender.com
- Backend-API: https://fitness-tracker-backend-3hpk.onrender.com

Beide laufen auf Render. Nach einer Pause schläft der kostenlose Server; die erste Anfrage dauert dann rund eine Minute, die App zeigt so lange einen Hinweis.

## Bedienung

**Anmelden:** „Mit Okta anmelden“ führt zur Anmeldeseite von Okta, dort kann man sich auch registrieren. Abmelden geht über das Konto-Symbol oben rechts.

**Training eintragen** (Seite „Training“)

1. „Training starten“ oder direkt das Formular „Neues Training“ benutzen.
2. Je Satz Übung, Gewicht und Wiederholungen eintragen. „Duplizieren“ kopiert einen Satz, „Aufwärmsatz“ nimmt ihn aus Auswertung und Empfehlung heraus.
3. „Speichern“. Ein nicht gespeicherter Entwurf bleibt auch nach dem Neuladen erhalten.

In der Liste darunter kann man suchen, filtern, bearbeiten und löschen.

**Live-Modus:** „Live-Modus“ starten, Satz für Satz mit „Satz abschließen“ abhaken. Danach läuft der Pausentimer (30 bis 300 Sekunden). „Training beenden“ speichert alles als normales Training.

**Empfehlung:** Unter der gewählten Übung steht Gewicht und Wiederholungen für heute mit Begründung. „Übernehmen“ trägt beides ein.

**Pläne:** Auf „Pläne“ mit „Neuer Plan“ anlegen oder an einem Training „Als Plan speichern“ wählen. „Training starten“ füllt das Formular vor, „Im Live-Modus“ startet direkt live.

**Fortschritt:** Übung und Zeitraum wählen. Die Kacheln schalten das Diagramm um; zu einer Übung gibt es den Verlauf als Tabelle.

**Übungen:** Eigene Übungen anlegen und löschen und je Übung mit „Ändern“ den Wiederholungsbereich festlegen.

**Einstellungen:** Darstellung (Dunkel, Hell, wie das Gerät), Wochenziel (1 bis 7) und „Alle meine Daten löschen“.

## Deine Daten

- **In der Datenbank:** die Nutzer-ID von Okta (kein Name, keine E-Mail, kein Passwort), das Wochenziel und was du selbst einträgst: Trainings, Pläne, eigene Übungen und Wiederholungsbereiche.
- **Im Browser:** die Anmeldung, der Entwurf eines Trainings, das laufende Live-Training, die Darstellung und die Pausenlänge.
- **Bei Okta:** das Konto mit E-Mail und Name.
- **Löschen:** Einstellungen → „Alle meine Daten löschen“ entfernt alle selbst eingetragenen Daten. Das Konto bei Okta bleibt.

Die App ist ein Studienprojekt. Die Empfehlung ersetzt keine Beratung durch Trainer oder Arzt.

## Wie die Empfehlung berechnet wird

Die App schlägt für jede Übung Gewicht und Wiederholungen für das nächste Training vor (doppelte Progression). Die Rechnung läuft ohne KI in einer reinen Rechenklasse (`RecommendationCalculator`), ist also nachvollziehbar und per Unit-Test geprüft.

**Welche Sätze zählen**

- Alle Trainings eines Tages gelten als eine Einheit.
- Markierte Aufwärmsätze zählen nicht. Unmarkierte Sätze unter 65 % des schwersten Satzes zählen ebenfalls nicht.
- Arbeitsgewicht ist das Gewicht des Satzes mit dem höchsten geschätzten Maximum nach Epley (`Gewicht × (1 + Wiederholungen / 30)`, nur Sätze bis 12 Wiederholungen; gibt es keinen, das schwerste Gewicht). Bewertet werden nur die Sätze mit diesem Gewicht.

**Regeln** (Wiederholungsbereich Standard 8 bis 12, je Übung einstellbar von 1 bis 30)

| Letzte Einheit | Empfehlung |
|---|---|
| Alle Sätze an der Obergrenze, in zwei Einheiten in Folge mit demselben Gewicht, höchstens 14 Tage auseinander | Gewicht erhöhen: 2,5 % (Brust, Schultern, Arme, Rumpf, Sonstige) oder 5 % (Beine, Rücken, Ganzkörper), gerundet auf 1,25 kg, mindestens ein Schritt. Ziel ist die Untergrenze |
| Alle Sätze an der Obergrenze, aber noch nicht bestätigt | Gewicht halten |
| Alle Sätze im Bereich | Gleiches Gewicht, eine Wiederholung mehr |
| Ein Satz unter der Untergrenze | Gewicht halten |
| Zweimal in Folge unter der Untergrenze beim selben Gewicht | Gewicht 5 % senken |

**Pausen** (Tage seit der letzten Einheit dieser Übung): ab 10 Tagen setzt die Steigerung aus. Ab 15 Tagen sinkt das Gewicht um 5 %, ab 29 um 10 %, ab 57 um 15 % und ab 85 um 20 %. Übungen ohne Zusatzgewicht bleiben bei 0 kg. Ohne gespeicherte Arbeitssätze gibt es keine Zahl, nur einen Hinweis.

**Einordnung:** Die Studien stützen die Richtung der Regeln. Die genauen Schwellen und Prozentwerte (zum Beispiel 65 %, 14 Tage, die Pausenstufen) sind Praxis-Heuristiken ohne direkte Studien. Alle Werte stehen gesammelt in `RecommendationSettings`.

**Quellen:** ACSM 2009, Progression Models in Resistance Training (PMID 19204579: Wiederholungsbereiche, 2 bis 10 % mehr Last) · Schoenfeld 2021 (PMID 33671664: Wiederholungsbereiche) · Bosquet 2013 (PMID 23347054) und Grgic 2022 (PMID 36360927: Kraftverlust in Pausen) · Coleman 2024 (PMID 38274324: Trainingspausen)

## Architektur

```mermaid
flowchart LR
    B["Browser<br/>Vue 3 + Vuetify"] -- "Anmeldung" --> O["Okta"]
    B -- "JSON mit Token (HTTPS)" --> S["Spring Boot<br/>Controller → Service → Repository"]
    S -- "Token prüfen" --> O
    S --> D[("PostgreSQL<br/>Flyway")]
```

Das Frontend liegt in einem eigenen Repo: https://github.com/999cronix/fitness-tracker-frontend. Das Backend speichert keine Passwörter, es prüft nur das Token, das Okta ausstellt.

Der Code ist nach Themen in Pakete aufgeteilt. In jedem Paket nimmt der Controller die Anfrage an, der Service enthält die Regeln (z. B. wem etwas gehört), das Repository spricht mit der Datenbank.

| Paket | Inhalt |
|---|---|
| `config` | Security (Token-Prüfung, nur Tokens der eigenen Okta-App mit `uid`), CORS, Sicherheits-Header, Grenze für die Body-Größe |
| `user` | `AppUser`; wird bei der ersten Anfrage mit gültigem Token automatisch angelegt. Erkannt wird der Nutzer an Oktas fester Nutzer-ID (Claim `uid`), nicht an der E-Mail, die sich ändern kann |
| `exercise` | Übungskatalog und eigener Wiederholungsbereich |
| `recommendation` | Empfehlung für das nächste Training |
| `plan` | Trainingspläne |
| `stats` | Auswertungen (Volumen, Häufigkeit, geschätztes Maximum) |
| `workout` | Trainingseinheiten (`Workout`) mit Sätzen (`WorkoutSet`) |

## Datenmodell

    AppUser 1──n Workout 1──n WorkoutSet n──1 Exercise
    AppUser 1──n Exercise   (eigene Übungen; ohne Besitzer = Standardübung)
    AppUser 1──n ExerciseGoal n──1 Exercise   (eigener Wiederholungsbereich)
    AppUser 1──n TrainingPlan 1──n PlanItem n──1 Exercise

Die Tabellen legt Flyway mit den Skripten in `src/main/resources/db/migration` an. Hibernate ändert das Schema nicht selbst, es prüft beim Start nur, ob es zu den Entities passt (`ddl-auto=validate`). Eine Änderung am Datenmodell braucht deshalb immer ein neues Skript (`V6__...sql`); bestehende Skripte werden nie geändert.

## API

Außer `GET /health` braucht jede Anfrage den Header `Authorization: Bearer <Token von Okta>`. Ohne gültiges Token antwortet das Backend mit **401**. Fremde Einheiten und Übungen verhalten sich wie nicht vorhandene (**404**). Fehler kommen als JSON mit `status`, `message` und `fieldErrors`.

| Methode | Pfad | Antwort |
|---|---|---|
| `GET` | `/health` | 200, `{"status":"UP"}` |
| `GET` | `/workouts` | 200, die neuesten eigenen Einheiten mit Sätzen (höchstens 500) |
| `POST` | `/workouts` | 201; 400 bei ungültiger Eingabe oder unbekannter Übung; 429 ab 10.000 Einheiten pro Nutzer oder 20.000 insgesamt |
| `PUT` | `/workouts/{id}` | 200, ersetzt Datum, Notiz und alle Sätze; 404 wenn es nicht die eigene ist |
| `DELETE` | `/workouts/{id}` | 204; 404 wenn es nicht die eigene ist |
| `GET` | `/exercises` | 200, Standardübungen und eigene Übungen, alphabetisch |
| `POST` | `/exercises` | 201; 409 wenn der Name schon vergeben ist (Groß-/Kleinschreibung egal); 429 ab 200 eigenen Übungen |
| `DELETE` | `/exercises/{id}` | 204; 403 bei Standardübungen; 409 wenn sie noch in einem Training vorkommt |
| `GET` | `/exercises/{id}/recommendation` | 200, Empfehlung mit `action`, `weightKg`, `targetReps`, `repsMin`, `repsMax`, `reason`, `basedOnDate` |
| `GET` | `/stats/volume`, `/stats/frequency` | 200, je Woche Volumen bzw. Anzahl Trainings; `weeks` = 4, 12 (Standard), 26 oder 0 (alles), optional `exerciseId` |
| `GET` | `/stats/e1rm?exerciseId=` | 200, je Trainingstag das beste geschätzte Maximum (Epley, bis 12 Wiederholungen) |
| `GET` | `/stats/summary` | 200, Kennzahlen der laufenden Woche; `bestE1rmKg` ist der beste Wert der Woche, mit `exerciseId` der beste Wert dieser Übung |
| `GET`, `POST` | `/plans` | eigene Trainingspläne; 429 ab 50 Plänen |
| `GET`, `PUT`, `DELETE` | `/plans/{id}` | ein Plan mit Positionen (höchstens 30, je 1 bis 20 Sätze); 404 wenn es nicht der eigene ist |
| `POST` | `/plans/from-workout/{id}` | 201, Plan aus einem Training (ohne Gewichte), Body `{"name":"..."}` |
| `GET` | `/plans/{id}/start` | 200, Satzzeilen mit empfohlenem Gewicht, wird nicht gespeichert |
| `DELETE` | `/me/data` | 204, löscht alle eigenen Trainings, Pläne, Übungen und Bereiche; Konto bleibt |
| `GET`, `PUT` | `/me/settings` | 200, `{"weeklyGoal":3}`; 400 außerhalb von 1 bis 7 |
| `GET` | `/exercises/{id}/goal` | 200, eigener Wiederholungsbereich oder Standard |
| `PUT` | `/exercises/{id}/goal` | 200, Body `{"repsMin":1,"repsMax":6}`; 400 außerhalb von 1 bis 30 oder wenn unten nicht kleiner als oben |
| `DELETE` | `/exercises/{id}/goal` | 204, danach gilt wieder 8 bis 12 |

Beispiel für den Body von `POST` und `PUT /workouts` (die Reihenfolge der Sätze ergibt `setNumber`):

```json
{
  "date": "2026-12-07",
  "note": "Push-Tag",
  "sets": [
    { "exerciseId": 1, "weightKg": 40, "reps": 10, "warmup": true },
    { "exerciseId": 1, "weightKg": 60, "reps": 8 },
    { "exerciseId": 1, "weightKg": 62.5, "reps": 6 }
  ]
}
```

Grenzen: Datum höchstens einen Tag in der Zukunft (Zeitzonen), Notiz bis 500 Zeichen, 1 bis 50 Sätze, Gewicht 0 bis 1000 kg, 1 bis 1000 Wiederholungen. CORS erlaubt `GET`, `POST`, `PUT` und `DELETE` mit den Headern `Authorization` und `Content-Type`, nur von den Adressen in `ALLOWED_ORIGINS`.

## Umgebungsvariablen

Keine davon steht im Code (siehe `src/main/resources/application.properties`):

| Variable | Bedeutung |
|---|---|
| `DB_URL` | `jdbc:postgresql://<hostname>:5432/<datenbank>` (ohne Benutzer und Passwort) |
| `DB_USER` | Datenbank-Benutzer |
| `DB_PASSWORD` | Passwort |
| `AUTH_ISSUER_URI` | Okta-Autorisierungsserver, z. B. `https://<okta-domain>/oauth2/default` |
| `AUTH_AUDIENCE` | Zielgruppe der Tokens, bei Okta standardmäßig `api://default` |
| `AUTH_CLIENT_ID` | Client-ID der Okta-App des Frontends. Tokens anderer Apps desselben Okta-Servers werden abgelehnt |
| `ALLOWED_ORIGINS` | Erlaubte Frontend-Adressen, kommagetrennt (lokal `http://localhost:5173`) |

Außer `ALLOWED_ORIGINS` gibt es keine Standardwerte. Fehlt eine Variable, startet die Anwendung nicht. So landen die Einträge nie still in einer Datenbank im Arbeitsspeicher. Auf Render setzt man die Variablen im Backend-Service unter „Environment“.

Die Tests brauchen weder PostgreSQL noch Okta: Sie laufen gegen H2 im Arbeitsspeicher und schicken gefälschte Tokens (`spring-security-test`). Die Werte dafür setzt `build.gradle`.

### Alle Variablen auf Render

Die Werte stehen nur im Render-Dashboard, nie im Repo.

| Variable | Dienst | Geheim |
|---|---|---|
| `DB_URL` | Backend | nein, aber nur im Dashboard |
| `DB_USER` | Backend | ja |
| `DB_PASSWORD` | Backend | ja |
| `AUTH_ISSUER_URI` | Backend | nein |
| `AUTH_AUDIENCE` | Backend | nein |
| `AUTH_CLIENT_ID` | Backend | nein |
| `ALLOWED_ORIGINS` | Backend | nein |
| `VITE_API_URL` | Frontend | nein, steht im ausgelieferten Code |
| `VITE_OKTA_ISSUER` | Frontend | nein, steht im ausgelieferten Code |
| `VITE_OKTA_CLIENT_ID` | Frontend | nein, steht im ausgelieferten Code |

## Starten

Voraussetzung: Java 25, eine PostgreSQL-Datenbank (lokal oder auf Render) und eine Okta-Anwendung.

    git clone https://github.com/999cronix/fitness-tracker.git
    cd fitness-tracker
    export DB_URL=jdbc:postgresql://localhost:5432/fitness
    export DB_USER=<benutzer>
    export DB_PASSWORD=<passwort>
    export AUTH_ISSUER_URI=https://<okta-domain>/oauth2/default
    export AUTH_AUDIENCE=api://default
    export AUTH_CLIENT_ID=<client-id-der-okta-app>
    ./gradlew bootRun

Die API läuft dann unter http://localhost:8080. Im Browser direkt aufgerufen antwortet sie mit 401, weil das Token fehlt (außer unter `/health`); das Frontend schickt es mit.

## Tests und Abdeckung

```bash
./gradlew test
```

Die Tests laufen gegen H2 im Arbeitsspeicher, ohne Okta und ohne echte Datenbank. Danach liegt der Abdeckungsbericht in `build/reports/jacoco/test/html/index.html`.

Stand 17.12.2026: 192 Tests, 98 % der Zeilen und 94 % der Verzweigungen abgedeckt. Der Zugriffsschutz aller Routen steht in `AccessTest`: ohne Anmeldung 401, fremde Daten 404.

## Team

- 999cronix
- JustinM27
