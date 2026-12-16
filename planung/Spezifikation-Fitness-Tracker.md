# Spezifikation Fitness-Tracker

Stand: 16.12.2026 (ohne KI) · Teil A: Funktionen · B: Design · C: Technik · D: Schnittstellen · E: Betrieb und Daten

Gehört zu `Projektplan-Fitness-Tracker.md` (Strategie, Parameter, Quellen) und `Arbeitsplan-Fitness-Tracker.md` (Reihenfolge). Diese Datei sagt, **was gebaut wird und woran man erkennt, dass es fertig ist**.

**Sprache der Oberfläche:** Deutsch. Zahlen mit Komma (62,5 kg), Datum als TT.MM.JJJJ, Einheit kg.

---

# Teil A: Funktionen

## A1. Seitenkarte und Navigation

Vier Bereiche in der Hauptnavigation, dazu ein Konto-Menü. Am Handy ist die Navigation eingeklappt (Menü-Knopf) oder als untere Leiste.

| Bereich | Pfad | Inhalt | Use-Cases |
|---|---|---|---|
| Anmeldung | `/login`, `/login/callback` | Anmelden, Registrieren über Okta | UC1 |
| **Training** | `/` | Trainingsliste, neues Training (Formular), Bearbeiten | UC3, UC4, UC5 |
| Live-Training | `/training/live` | Training Satz für Satz abhaken | UC3 |
| **Pläne** | `/plans`, `/plans/new`, `/plans/:id` | Pläne ansehen, anlegen, bearbeiten, Training starten | UC9 |
| **Fortschritt** | `/progress` | Dashboard, Verlauf je Übung, Empfehlung | UC6, UC7 |
| **Übungen** | `/exercises` | Standardübungen und eigene Übungen, Wiederholungsbereich | UC2, UC7 |
| Konto-Menü | `/settings` | Name, Themenwahl, Wochenziel (1–7), Abmelden, Meine Daten löschen, Hinweis zu den gespeicherten Daten | UC1, UC10 |

Alle Seiten außer `/login` sind geschützt: Ohne Anmeldung geht es zur Anmeldeseite und danach zurück zum gewünschten Ziel.

## A2. Querschnittsfunktionen (gelten überall)

| Funktion | Regel |
|---|---|
| **Aufwecken des Servers** | Der kostenlose Backend-Dienst schläft nach einer Pause und braucht rund eine Minute. Die App ruft beim Start eine öffentliche, leere Route `GET /health` auf. Dauert eine Anfrage länger als 5 Sekunden, steht dort „Der Server wacht auf, einen Moment bitte" und die Anfrage wird wiederholt. |
| **Fehleranzeige** | Einheitlich: Meldung im oberen Bereich oder als Einblendung, mit klarem deutschen Text je Status (400 ungültig, 401 neu anmelden, 403 nicht erlaubt, 404 nicht gefunden, 409 Konflikt, 429 Limit erreicht, 500 und Netzfehler „Bitte später erneut versuchen"). |
| **401 Token abgelaufen** | Meldung „Du bist nicht mehr angemeldet" und Weiterleitung zur Anmeldung. Das Token wird automatisch erneuert, bevor es abläuft. |
| **Ladezustand** | Jede Liste und jede Seite zeigt einen Ladehinweis. Knöpfe sind während des Sendens gesperrt (kein doppeltes Absenden). |
| **Leerer Zustand** | Jede Liste zeigt bei null Einträgen einen Hinweis und einen Knopf zur nächsten sinnvollen Aktion. Konten starten **leer**, es gibt keine Beispieldaten. |
| **Bestätigung vor dem Löschen** | Jede Löschaktion fragt vorher nach. |
| **Eigene Daten** | Jede Abfrage und Änderung ist an den angemeldeten Nutzer gebunden. Fremde Daten ergeben 404. Das wird pro Route getestet. |
| **Eingaben** | Prüfung im Frontend (sofort, mit Hinweis am Feld) **und** im Backend (maßgeblich). |

---

## A3. UC1 Registrieren, Anmelden, Abmelden

**Ziel:** Nutzer haben ein eigenes Konto und sehen nur ihre Daten (Multi-User).

**Ablauf**
1. Nicht angemeldet: `/login` mit „Mit Okta anmelden" und dem Hinweis „Neu hier? Registriere dich auf der nächsten Seite."
2. Okta (Anmelden oder Registrieren), Rücksprung auf `/login/callback`, dann Weiterleitung zum ursprünglichen Ziel.
3. Beim ersten Aufruf legt das Backend den Nutzer automatisch an (vorhanden).
4. Konto-Menü: Name oder E-Mail anzeigen, „Abmelden" beendet die Sitzung bei Okta und führt zur Anmeldeseite.

**Fehlerfälle:** Okta nicht erreichbar oder Fehler im Rücksprung → Seite mit „Anmeldung fehlgeschlagen" und „Erneut versuchen". Fehlende Okta-Einstellung → Hinweis „Okta ist nicht eingerichtet".

**Akzeptanzkriterien**
- [ ] Ein neues Konto lässt sich registrieren und landet in der leeren App.
- [ ] Nutzer A sieht und ändert nie Daten von Nutzer B (Backend-Test pro Route).
- [ ] Ohne Anmeldung führt jede geschützte Seite zur Anmeldung und danach zurück.
- [ ] Nach „Abmelden" ist kein Token mehr gespeichert, geschützte Seiten sind gesperrt.
- [ ] Token ohne `uid` oder von einer fremden App wird mit 401 abgelehnt (vorhanden, getestet).

**Stand:** Anmelden und Abmelden gebaut, Registrieren hängt an der Okta-Einstellung (D4), Hinweis auf der Anmeldeseite fehlt.

---

## A4. UC2 Übungen verwalten

**Ziel:** Nutzer wählen Übungen aus einem Katalog und legen eigene an.

**Ablauf (Seite `/exercises`)**
- Liste mit Suchfeld und Filter nach Kategorie. Standardübungen tragen die Marke „Standard" und sind nicht löschbar. Eigene Übungen haben „Löschen".
- „Neue Übung": Name (1 bis 100 Zeichen, pro Nutzer eindeutig ohne Rücksicht auf Groß- und Kleinschreibung), Kategorie (Brust, Rücken, Beine, Schultern, Arme, Rumpf, Ganzkörper, Sonstiges).
- Pro Übung der **Wiederholungsbereich** (siehe UC7): Anzeige „8 bis 12 (Standard)", „Ändern", „Zurücksetzen".
- Im Trainingsformular gibt es neben dem Übungsfeld „Neue Übung" als Dialog, ohne die Seite zu verlassen (kürzbar).

**Regeln:** höchstens 200 eigene Übungen (sonst 429). Löschen einer Übung, die in einem Training oder Plan steckt, ergibt 409 mit dem Hinweis „Die Übung wird noch verwendet". Umbenennen ist nicht vorgesehen.

**Akzeptanzkriterien**
- [ ] Eigene Übung anlegen, sofort im Auswahlfeld des Formulars sichtbar.
- [ ] Doppelter Name (auch „bankdrücken" statt „Bankdrücken") wird abgelehnt (409).
- [ ] Standardübung nicht löschbar (403), verwendete Übung nicht löschbar (409), beides mit verständlicher Meldung.
- [ ] Fremde Übungen sind nicht sichtbar.

**Stand:** Backend gebaut (Liste, Anlegen, Löschen). **Oberfläche fehlt komplett.**

---

## A5. UC3 Training erfassen

### Formular (Standard)

**Felder:** Datum (Standard heute, nicht in der Zukunft), Notiz (optional, bis 500 Zeichen), 1 bis 50 Sätze. Pro Satz: Übung (Auswahl, Pflicht), Gewicht in kg (0 bis 1000, Schritt 0,25), Wiederholungen (1 bis 1000), **Aufwärmsatz** (Kontrollkästchen, neu).

**Funktionen**
- Satz hinzufügen, entfernen und **duplizieren** („wie der letzte Satz", spart Tipparbeit).
- **Empfehlung als Hinweis:** Wählt der Nutzer eine Übung, erscheint darunter „Empfehlung: 62,5 kg × 8, Gewicht erhöhen" mit „Übernehmen". Es wird nie automatisch überschrieben.
- **Entwurf:** Der Zustand des Formulars bleibt bei Neuladen oder Seitenwechsel erhalten (lokal im Browser) und wird nach dem Speichern gelöscht. Es gibt „Entwurf verwerfen".
- Beim Speichern: Eingaben prüfen, Knopf sperren, Erfolgsmeldung, Liste aktualisiert sich.

**Akzeptanzkriterien**
- [ ] Ein Training mit mehreren Übungen und Sätzen wird gespeichert und erscheint oben in der Liste.
- [ ] Ungültige Eingabe (leeres Gewicht, 0 Wiederholungen, kein Satz) zeigt Hinweise am Feld, es wird nichts gesendet.
- [ ] „Übernehmen" trägt Gewicht und Wiederholungen der Empfehlung ein und lässt sie änderbar.
- [ ] Nach Neuladen ist der Entwurf noch da, nach dem Speichern nicht mehr.
- [ ] Aufwärmsätze werden gespeichert und in der Liste gekennzeichnet.

### Live-Modus (`/training/live`)

**Zweck:** Training während des Trainings Satz für Satz erfassen, am Handy bedienbar.

**Ablauf**
1. Start: leer („Freies Training") oder aus einem Plan (UC9). Beim Plan sind die Übungen in Reihenfolge und die Satzanzahl vorbereitet.
2. Anzeige der aktuellen Übung mit Satznummer. Felder Gewicht und Wiederholungen sind vorbelegt (Empfehlung, sonst letzter Satz). Knopf „Satz abschließen" hakt den Satz ab.
3. Nach jedem Satz läuft optional ein **Pausentimer** (Standard 90 Sekunden, einstellbar 30 bis 300). Er rechnet mit der Uhrzeit, damit er auch im Hintergrund stimmt.
4. Übung wechseln, Satz hinzufügen, Satz als Aufwärmsatz markieren, abgeschlossenen Satz korrigieren.
5. „Training beenden" speichert alles als normales Training mit heutigem Datum (dieselbe Route wie das Formular).

**Regeln:** Der Fortschritt wird laufend lokal im Browser gesichert, damit Neuladen, Sperren des Handys oder ein Verbindungsabbruch nichts löscht. „Abbrechen" verwirft mit Bestätigung. Die Dauer wird angezeigt, aber nicht gespeichert.

**Akzeptanzkriterien**
- [ ] Ein Training lässt sich vollständig im Live-Modus erfassen und erscheint danach in der Liste.
- [ ] Nach Neuladen mitten im Training ist alles wieder da.
- [ ] Der Pausentimer zeigt nach einem Wechsel des Browser-Tabs die richtige Restzeit.
- [ ] Beenden ohne einen abgeschlossenen Satz wird abgelehnt mit einem Hinweis.

**Stand:** Formular gebaut (ohne Aufwärmsatz, Empfehlung, Duplizieren, Entwurf). Live-Modus fehlt. **Kürzbar:** Der Live-Modus ist die erste Kürzung nach dem Dashboard, falls die Zeit knapp wird.

---

## A6. UC4 und UC5 Training bearbeiten und löschen, Trainingsliste

**Startseite oben:** Wochenziel-Ring (Trainings dieser Woche von Ziel), Volumen-Bogen (Woche gegen 4-Wochen-Schnitt), vier Kennzahl-Kacheln (Trainings, Volumen, Sätze, bestes 1RM der Woche), Knopf „TRAINING STARTEN"; Aussehen siehe `Design-Whoop-Stil.md`, Abschnitte 6 und 7. Ohne Daten stattdessen Leer-Zustand.

**Trainingsliste (Startseite):** Jedes Training als Karte mit Datum, Notiz, den Übungen mit ihren Sätzen (gruppiert, zum Beispiel „Bankdrücken: 60 × 10, 60 × 9") und dem Gesamtvolumen (Gewicht mal Wiederholungen der Arbeitssätze).

**Logik im Frontend (zählt für „dynamisches Frontend")**
- Suchfeld (Notiz und Übungsname), Filter nach Übung und Zeitraum, Sortierung nach Datum auf- und absteigend.
- Zuerst 20 Trainings, „Mehr laden" für den Rest (das Backend liefert höchstens 500).
- Berechnete Werte (Volumen, Anzahl Sätze) kommen aus `computed`.

**Bearbeiten:** „Bearbeiten" öffnet das Formular mit den vorhandenen Werten. Datum, Notiz und Sätze sind änderbar, „Speichern" aktualisiert, „Abbrechen" verwirft.
**Löschen:** Bestätigungsdialog, danach Meldung „Training gelöscht". Kein Rückgängig.
**„Als Plan speichern":** Aktion an jedem Training (UC9).

**Akzeptanzkriterien**
- [ ] Bearbeiten ändert das Training und die Liste zeigt die neuen Werte, ohne Neuladen.
- [ ] Löschen verlangt eine Bestätigung, Abbrechen löscht nichts.
- [ ] Filter und Suche ändern die Liste sofort ohne neue Anfrage an das Backend.
- [ ] Ein fremdes Training lässt sich weder ändern noch löschen (404).

**Stand:** Bearbeiten und Löschen gebaut. Suche, Filter, Sortierung, „Mehr laden", Volumen und Bestätigungsdialog fehlen.

---

## A7. UC6 Fortschritt

**Ziel:** Nutzer sehen, ob sie besser werden.

**Seite `/progress`**
- Auswahl „Übung" (mit Suche) und „Zeitraum" (4, 12, 26 Wochen, alles).
- **Kennzahlen:** Trainings diese Woche, Volumen diese Woche, bestes geschätztes 1RM der gewählten Übung.
- **Diagramme (drei, bewusst nicht mehr):**
  1. **Volumen pro Woche** (Balken, alle Übungen oder die gewählte)
  2. **1RM-Verlauf je Übung** (Linie, Tooltip mit Datum, Gewicht und Wiederholungen)
  3. **Trainings pro Woche** (Balken)
- **Verlaufstabelle der gewählten Übung:** Datum, Arbeitsgewicht, Wiederholungen, geschätztes 1RM.
- Darunter die **Empfehlung** der Übung (UC7).

**Berechnung (Backend, mit festen Regeln)**
- Woche: ISO-Woche, Montag bis Sonntag, auf Basis des Trainingsdatums (nur Datum ohne Uhrzeit, deshalb keine Zeitzonenprobleme).
- Volumen: Summe aus Gewicht mal Wiederholungen aller **Arbeitssätze** (ohne Aufwärmsätze).
- Geschätztes 1RM: nach Epley (Gewicht × (1 + Wiederholungen / 30)), nur für Sätze mit höchstens 12 Wiederholungen, je Tag der beste Wert.
- Wochen ohne Training erscheinen mit 0 (durchgehende Achse).

**Akzeptanzkriterien**
- [ ] Mit festen Testdaten stimmen Volumen, 1RM und Trainings pro Woche exakt (Backend-Test).
- [ ] Aufwärmsätze zählen nicht ins Volumen.
- [ ] Ohne Daten zeigt die Seite einen Hinweis mit Link „Erstes Training anlegen", keine leeren Diagramme.
- [ ] Wechsel von Übung und Zeitraum aktualisiert die Diagramme ohne Neuladen der Seite.
- [ ] Nutzer sehen nur eigene Daten.

**Stand:** offen.

---

## A8. UC7 Empfehlung (Formel)

**Ziel:** Das Backend sagt, welches Gewicht und welche Wiederholungen beim nächsten Mal dran sind. Parameter, Regeln und Quellen stehen im Projektplan, Abschnitt 13.

**Anzeige:** Karte pro Übung mit Gewicht, Ziel-Wiederholungen, **Grund in einem Satz** (zum Beispiel „Alle Sätze in zwei Einheiten bei 12 Wiederholungen, daher plus 2,5 %") und dem Datum der Einheit, auf der es beruht. Zu sehen an drei Stellen: im Trainingsformular (Hinweis), auf der Fortschrittsseite, im Plan-Start.

**Wiederholungsbereich pro Übung:** Standard 8 bis 12. „Ändern" leert die Felder, damit man eigene Werte eingibt, „Zurücksetzen" stellt den Standard wieder her. Voreinstellungen: „Standard 8 bis 12", „Kraft 1 bis 6", „Muskelaufbau breit 6 bis 15". Erlaubt ist 1 ≤ unten < oben ≤ 30.

**Mögliche Ergebnisse:** Gewicht erhöhen · Wiederholungen steigern · Gewicht halten · Gewicht senken · keine Empfehlung (zu wenig Daten) · Pause (Hinweis mit Abschlag).

**Akzeptanzkriterien**
- [ ] Die etwa 30 Testfälle des Rechners sind grün (Grenzen, gemischte Sätze, Pausen, Rundung, Kategorien, Aufwärmsätze).
- [ ] Ohne Verlauf erscheint ein klarer Hinweis, keine Zahl.
- [ ] Änderung des Wiederholungsbereichs ändert die Empfehlung beim nächsten Abruf.
- [ ] Ungültige Bereiche (zum Beispiel unten größer als oben) werden mit 400 abgelehnt.
- [ ] Der Grund ist ein verständlicher deutscher Satz für jeden Ergebnistyp.

**Stand:** offen (Datenmodell braucht V4: Aufwärmsatz und Bereich pro Übung).

---

## A9. UC8 (entfallen)

Die KI-Prüfung wurde am 16.12. gestrichen. Die Nummer bleibt frei. Es gibt damit **neun Use-Cases**: UC1 bis UC7, UC9, UC10.

## A10. UC9 Trainingspläne

**Ziel:** Nutzer legen Pläne an („Oberkörper A") und starten Trainings daraus.

**Seite `/plans`:** Karten mit Name und Anzahl Übungen. Aktionen: „Training starten", „Bearbeiten", „Löschen", „Neuer Plan".
**Plan-Editor:** Name (1 bis 100 Zeichen), Positionen: Übung wählen, **Satzanzahl** (1 bis 20), Reihenfolge ändern (Pfeil-Knöpfe, Ziehen optional), Entfernen. Der Wiederholungsbereich bleibt an der Übung.
**„Als Plan speichern":** aus einem vorhandenen Training (Stufe 1). Übungen und Satzanzahl werden übernommen, ohne Gewichte.
**Training starten:** Auswahl „Formular" oder „Live-Modus". Der Entwurf enthält je Übung die Satzzeilen mit **empfohlenem Gewicht** und Ziel-Wiederholungen (ohne Verlauf nur die Satzanzahl).

**Regeln:** höchstens 50 Pläne pro Nutzer, höchstens 30 Positionen pro Plan. Eine Übung, die in einem Plan steckt, lässt sich nicht löschen (409).

**Akzeptanzkriterien**
- [ ] „Als Plan speichern" erzeugt einen Plan mit den richtigen Übungen und Satzzahlen.
- [ ] Der Start eines Plans liefert Satzzeilen mit empfohlenem Gewicht, ohne Verlauf nur die Satzanzahl.
- [ ] Fremde Pläne sind unsichtbar (404), Grenzen greifen (429 oder 400).
- [ ] Ein Training, das aus einem Plan gestartet wurde, wird als normales Training gespeichert.

**Stufen:** 1 Speichern, Liste, Löschen, Starten · 2 Editor (kürzbar) · 3 mehrere Trainingstage (nicht geplant).
**Stand:** offen.

---

## A11. UC10 Meine Daten löschen

**Ziel:** Nutzer können ihre Daten selbst entfernen (Datenschutz, Demo-Konto zurücksetzen, Tests).

**Ablauf (Seite `/settings`):** Abschnitt „Daten". „Alle meine Daten löschen" öffnet einen Dialog mit Erklärung („Trainings, Pläne, eigene Übungen und Wiederholungsbereiche werden unwiderruflich gelöscht. Dein Konto bei Okta bleibt.") und verlangt die Eingabe des Wortes **LÖSCHEN**. Danach wird die App leer angezeigt.

**Akzeptanzkriterien**
- [ ] Alle eigenen Trainings, Pläne, eigenen Übungen und Bereiche sind danach weg, Standardübungen bleiben.
- [ ] Die Daten anderer Nutzer bleiben unberührt (Test mit zwei Nutzern).
- [ ] Ohne Bestätigungswort wird nichts gelöscht.
- [ ] Der Nutzer bleibt angemeldet.

**Stand:** offen.

---

## A12. Übersicht der Routen (Soll)

Fett: neu. Alle geschützt außer `/health`.

| Bereich | Routen |
|---|---|
| Betrieb | **`GET /health`** (öffentlich, leer) |
| Trainings | `GET /workouts`, `POST /workouts`, `PUT /workouts/{id}`, `DELETE /workouts/{id}` (Satz neu mit `warmup`) |
| Übungen | `GET /exercises`, `POST /exercises`, `DELETE /exercises/{id}`, **`GET/PUT/DELETE /exercises/{id}/goal`**, **`GET /exercises/{id}/recommendation`** |
| Auswertung | **`GET /stats/volume`**, **`GET /stats/e1rm`**, **`GET /stats/frequency`**, **`GET /stats/summary`** |
| Pläne | **`GET/POST /plans`**, **`GET/PUT/DELETE /plans/{id}`**, **`GET /plans/{id}/start`**, **`POST /plans/from-workout/{id}`** |
| Konto | **`DELETE /me/data`**, **`GET/PUT /me/settings`** (Wochenziel) |

## A13. Datenmodell (Soll)

| Tabelle | Neu oder geändert | Felder (Auszug) | Migration |
|---|---|---|---|
| `workout_set` | geändert | + `is_warmup` (Standard `false`) | V4 |
| `exercise_goal` | neu | Nutzer, Übung, `reps_min`, `reps_max` | V4 |
| `training_plan` | neu | Nutzer, Name | V5 |
| `plan_item` | neu | Plan, Übung, Position, Satzanzahl | V5 |
| `app_user` | geändert | + `weekly_goal` (1–7, Standard 3) | V4 |

## A14. Nicht-funktionale Anforderungen

- **Sicherheit:** Zugriff nur auf eigene Daten, jede Route getestet. Keine Zugangsdaten im Code.
- **Erreichbarkeit der Bedienung:** Beschriftete Felder, Tastaturbedienung, ausreichende Kontraste, Fokus sichtbar.
- **Browser:** aktuelles Chrome und Safari, Handy (Chrome und Safari).
- **Leistung:** Listen sind paginiert, Diagramme laden die Daten gebündelt aus dem Backend. Nach dem Aufwachen des Servers ist jede Seite in unter 3 Sekunden bedienbar (nicht belegt, im Testprotokoll prüfen).
- **Tests:** jede Regel mit einem Test, Rechenlogik mit Grenzfällen, Zugriffsschutz pro Route.

---

# Teil B: Design

## B1. Recherche und Ableitung

Kurzrecherche (Drittquellen wie Design-Blogs und Mobbin, keine offiziellen Markenrichtlinien, Hex-Werte nur ungefähr):

| App | Beobachtung |
|---|---|
| Strong | dunkle Oberfläche, grüne und blaue Akzente, im Studio gut lesbar |
| Strava | dunkel bis neutral, ein kräftiges Orange als einzige Farbe |
| Whoop | fast schwarz, Grün/Limette für Erholung und Bereitschaft |
| Fitbod | Anthrazit, Weiß, Korall (ca. #F26A5E) nur für wichtige Aktionen |
| Allgemein | Dunkel als Hauptfläche, **eine** kräftige Akzentfarbe, Akzent sparsam, auf Dunkel leicht entsättigt, Tiefe über Flächenhelligkeit statt Schatten |

Quellen: [DesignRush](https://www.designrush.com/best-designs/apps/trends/fitness-app-design-examples), [Mobbin Fitbod](https://mobbin.com/colors/brand/fitbod), [Whoop-Analyse](https://www.925studios.co/blog/whoop-design-breakdown), [Muzli Trends 2026](https://muz.li/blog/whats-changing-in-mobile-app-design-ui-patterns-that-matter-in-2026/), [Farbleitfaden](https://www.inspoai.io/blogs/fitness-app-color-palette).

**Entscheidung (Felix, überarbeitet):** Farben und Design **wie Whoop** (schwarze Bühne, Limette als Markenfarbe, Grün/Gelb/Rot nur als Signal, Blau für Daten). Standard **Dunkel**, dazu **Hell-Modus**, **mobile-first**. Die ursprüngliche Blau-Palette entfällt. Die vollständige Analyse und alle Werte stehen in **`Design-Whoop-Stil.md`**; sie hat bei Widerspruch Vorrang vor B2, B3 und B7.

## B2. Farben und B3. Typografie

siehe `Design-Whoop-Stil.md`, Abschnitte 3 bis 5 (Variablen in `src/styles/tokens.css`, Schrift Inter lokal, Radius 8, Linien statt Schatten, 4-px-Raster, Bewegung mit Abschaltung).

## B4. Layout und Navigation

| Bildschirm | Aufbau |
|---|---|
| **Handy (< 600 px)** | Obere Leiste mit Seitentitel und Konto-Symbol; **untere Navigation** mit vier Symbolen (Training, Pläne, Fortschritt, Übungen); Hauptaktion „Neues Training" als schwebender Knopf; Dialoge als untere Blätter (Bottom Sheet) |
| **Tablet/Laptop (≥ 600 px)** | Seitliche Navigationsleiste links (ab 1024 px mit Text), Inhalt zentriert, Dialoge mittig |
| **Live-Modus** | Vollbild ohne Navigation, große Zahlenfelder, ein Satz im Fokus, Pausentimer oben |

## B5. Bausteine (Vuetify plus eigenes CSS)

Wiederverwendbare Komponenten, jede mit eigenem Test:

| Baustein | Zweck |
|---|---|
| `AppShell` | Navigation, obere Leiste, Themenwechsel, Meldungen |
| `PageHeader` | Titel plus Aktion |
| `StatCard` | Kennzahl mit Beschriftung und Trendsymbol |
| `RingGauge` / `ArcGauge` | Wochenziel-Ring und Volumen-Bogen (siehe Design-Whoop-Stil, 6) |
| `WorkoutCard` | Training in der Liste (Datum, Übungen, Sätze, Volumen) |
| `ExerciseSelect` | Suchbare Auswahl mit „Neue Übung" |
| `SetRow` | Zeile für einen Satz (Gewicht, Wiederholungen, Aufwärmen) mit Schrittknöpfen ± |
| `RecommendationCard` | Empfehlung, Grund, Aktion |
| `ChartCard` | Rahmen für ein Diagramm mit Titel, Zustand und Textalternative |
| `ConfirmDialog` | einheitliche Bestätigung (auch mit Wort „LÖSCHEN") |
| `EmptyState` / `ErrorState` / `LoadingState` | die drei Zustände mit Text und Aktion |
| `RestTimer` | Pausentimer |

Eigenes CSS (für das Kriterium „Styling"): `tokens.css` (Variablen), `base.css` (Reset, Typografie), Komponenten-CSS in den `.vue`-Dateien, keine Inline-Farben.

## B6. Die Eingabe: Details, die im Studio zählen

- Zahlenfelder mit `inputmode="decimal"` bzw. `numeric` (passende Tastatur), Gewicht-Schritt 0,25 mit ±-Knöpfen (± 2,5 kg).
- Feld wählt beim Antippen den Inhalt aus.
- Komma und Punkt werden beide akzeptiert.
- Letzter Wert ist vorbelegt, nie ein leeres Feld, wenn es einen Vorwert gibt.

## B7. Diagramme

- Farben und Stil der Diagramme: `Design-Whoop-Stil.md`, Abschnitt 8.
- Bibliothek: **Chart.js** über `vue-chartjs` (MIT, klein genug, auf Dunkel/Hell steuerbar). Alternative nur bei Problemen im Test.
- Farben aus den Design-Variablen, Gitterlinien `--border`, Achsentext `--text-muted`, Tooltip mit Datum, Wert und Einheit.
- Balken (Volumen, Trainings pro Woche) mit Wochenbeschriftung „KW 12"; Linie (1RM) mit Punkten, Wochen ohne Daten als Lücke.
- Immer **Textalternative** (`aria-label` plus Tabelle in einem aufklappbaren Bereich) und ein sichtbarer Leer-Zustand.
- Beim Themenwechsel werden Farben neu gelesen.

## B8. Zustände und Rückmeldungen

| Zustand | Darstellung |
|---|---|
| Laden | Skelett-Platzhalter, bei Server-Aufwachen Hinweistext |
| Leer | Symbol, ein Satz, Knopf zur nächsten Aktion |
| Fehler | Karte mit Text und „Erneut versuchen" |
| Erfolg | Einblendung unten (Snackbar) 4 s, für Screenreader mit `role="status"` |
| Gefährlich | Löschen immer rot, nie als Hauptknopf, mit Bestätigung |

## B9. Barrierefreiheit

- Kontraste wie B2; sichtbarer Fokusrahmen (2 px: dunkel `--brand`, hell `--brand-text`); komplette Tastaturbedienung; Beschriftungen an jedem Feld; Fehlermeldungen mit `role="alert"` und Verknüpfung zum Feld; Symbole mit Textalternative; Zoom bis 200 % ohne Verlust.
- Prüfung: Lighthouse-Barrierefreiheit ≥ 95 auf den Hauptseiten, Stichprobe mit Tastatur und mit VoiceOver.

## B10. Abnahme Design (Checkliste)

- [ ] Dunkel ist Standard, Umschalter funktioniert und merkt sich die Wahl.
- [ ] Alle Seiten in Dunkel und Hell ohne unlesbare Stelle (Screenshots beider Modi).
- [ ] Handy (375 px), Tablet (768 px), Laptop (1280 px) ohne waagerechtes Scrollen.
- [ ] Kontraste gemessen und protokolliert.
- [ ] Keine festen Farbwerte außerhalb von `tokens.css`.
- [ ] Alle Zustände (Laden, leer, Fehler) pro Seite sichtbar.
- [ ] Lighthouse Barrierefreiheit ≥ 95.

# Teil C: Technik

Vorschläge mit Begründung; jede Zeile ist änderbar, bevor die Umsetzung startet.

## C1. Frontend-Architektur

| Thema | Entscheidung | Grund |
|---|---|---|
| Aufbau | Nach Funktion: `api/`, `composables/`, `components/`, `views/`, `stores/`, `styles/`, `types/`, `utils/` | passt zum bestehenden Stand |
| Zustand | **Pinia nur für Gemeinsames:** `auth`, `exercises` (Katalog, wird überall gebraucht), `ui` (Thema, Meldungen). Alles andere lokal in Composables | wenig Overhead, trotzdem „dynamisches Frontend" sichtbar |
| Composables | `useWorkouts`, `useStats`, `useRecommendation`, `useLiveSession`, `useRestTimer`, `useDraft` | Logik testbar ohne Oberfläche |
| API-Schicht | Eine Funktion `apiRequest` (Token, Fehlerabbildung, Wiederholung beim Aufwachen), je Bereich eine Datei | schon vorhanden, wird erweitert |
| Router | Geschützte Routen per `meta.requiresAuth`, Rücksprung nach Anmeldung, Lazy Loading je Seite | schnellere Startzeit |
| Entwürfe | `localStorage`, Schlüssel je Nutzer-ID, Version im Schlüssel | Live-Modus und Formular |
| Themen | Vuetify-Theme plus `tokens.css`, Wahl in `localStorage`, Standard Dunkel | siehe Teil B |
| Fehler | Globaler Handler plus Meldung über `ui`-Store | einheitlich |
| TypeScript | strikt, keine `any`, Typen der API in `types/` | weniger Fehler |

## C2. Backend-Architektur

| Thema | Entscheidung |
|---|---|
| Aufbau | Package-by-feature bleibt: `workout`, `exercise`, `stats`, `recommendation`, `plan`, `ai`, `user`, `config` |
| Rechenlogik | `RecommendationCalculator` und `StatsCalculator` als reine Klassen ohne Datenbank (leicht testbar) |
| Fehler | Ein `@RestControllerAdvice` mit einheitlichem JSON (`status`, `message`) |
| Migrationen | V4 (Aufwärmen, Bereich), V5 (Pläne); nie bestehende Dateien ändern |
| Abfragen | Auswertungen per JPQL/SQL im Repository, keine Schleifen über alle Trainings im Speicher; Index auf (Nutzer, Datum) |
| `DELETE /me/data` | eine Transaktion, Reihenfolge nach Fremdschlüsseln |
| Betrieb | `GET /health` öffentlich, ohne Daten |
| Dokumentation | Kurze OpenAPI-Beschreibung (springdoc) nur falls Zeit, sonst Routentabelle im README |

## C3. Teststrategie

| Ebene | Werkzeug | Umfang |
|---|---|---|
| Backend Einheit | JUnit | Rechner mit Grenzfällen (~30 + Auswertung ~15) |
| Backend Integration | MockMvc + H2 | je Route: Erfolg, Validierung, **fremder Nutzer = 404**, Limit |
| Frontend Einheit | Vitest | Composables, Hilfsfunktionen, Rechenlogik im Frontend |
| Frontend Komponenten | Vitest + Vue Test Utils | je Baustein Zustände (Laden, leer, Fehler, Erfolg) |
| Ende-zu-Ende | Playwright, **nur lokal und optional** | ein Durchlauf pro Hauptfall für die Screenshots; nicht in CI, damit sie nicht flackert |
| CI | GitHub Actions, beide Repos | Tests, Typprüfung, Lint, Build bei jedem Push und PR; Merge nur grün |
| Abdeckung | Anzeige, kein Zwang; Richtwert 80 % für Rechenlogik | Qualität statt Zahl |

Stand heute: 60 Backend- und 27 Frontend-Tests; Ziel etwa 200 bzw. 100.

## C4. Sicherheit und Betrieb

- Keine Geheimnisse im Repo (Okta nur öffentliche Werte); `.env`-Beispiel nur mit Platzhaltern.
- Abhängigkeitsprüfung per Dependabot oder `npm audit`/Gradle-Prüfung vor Feature-Freeze.
- Eingabelängen und Limits überall (Backend maßgeblich), keine Rohfehler im Response.
- Logging: ohne Personendaten.
- Datenbank: Neuanlage der kostenlosen Render-DB am **29.12.** (Ablauf), vorher Migration und Variablen vorbereiten; Datensicherung ist wegen Testdaten nicht nötig.

## C5. Git und Zusammenarbeit

- Branches `feature/<kurz>`, Pull Request, Prüfung durch die andere Person, Merge bei grüner CI.
- Commit-Nachrichten auf Deutsch oder Englisch einheitlich (Vorschlag: Deutsch, Imperativ).
- Übergabe nach dem Staffel-Modell mit Notizen im Arbeitsplan.

## C6. README und Screenshot-Dokumentation

**README (beide Repos):** Idee in drei Sätzen, Live-Adressen, Bedienung in Schritten pro Use-Case, Architekturbild, Formel mit Quellen und ehrlicher Einordnung, Datenschutz-Hinweis, lokal starten, Tests ausführen, Konfigurationsvariablen (nur Namen), Demo-Zugang **nur per E-Mail**.
**PDF-Dokumentation:** ein Screenshot (Dunkel, Handy und Laptop, wo sinnvoll) je Use-Case mit zwei Sätzen Erklärung; Reihenfolge wie die Use-Cases; Erzeugung nach dem Feature-Freeze mit dem Demo-Konto.
**Präsentation (6 Minuten):** Problem → Live-Demo (Training erfassen, Empfehlung, Fortschritt) → Technik in einer Folie → Tests/CI → Fazit; beide gleich lang, zweimal geprobt.

## C7. Offene Punkte

- Chart.js als Diagrammbibliothek (B7) und Pinia-Umfang (C1) bestätigen.
- Abgabefrist geklärt (16.12., Moodle): So 17.01., 23:59, Nachfrist Mo 06:00.
- Arbeitsplan ist auf diese Spezifikation umgeschrieben (Fassung 2, 52 Schritte).

---

# Teil D: Schnittstellen (verbindlich für Frontend und Backend)

Grundregeln: JSON, UTF-8, Datum als `YYYY-MM-DD`, Gewichte in kg als Zahl, Feldnamen in `camelCase`. Alle Routen außer `/health` brauchen `Authorization: Bearer <Token>`. Die Typen im Frontend (`src/types/`) und die Records im Backend folgen genau diesen Namen. Änderungen nur per Pull Request, der beide Seiten und diesen Teil anpasst.

## D1. Fehlerformat (ab Schritt 9 für alle Routen)

```json
{ "status": 400, "message": "Eingaben sind ungültig.", "fieldErrors": { "sets[0].reps": "muss mindestens 1 sein" } }
```
`fieldErrors` fehlt, wenn es keine Feldfehler gibt. `message` ist deutsch und ohne technische Details. Heute (vor Schritt 9) liefert das Backend Springs Standardfehler ohne `message`; das Frontend richtet sich bis dahin nach dem Statuscode.

| Status | Bedeutung |
|---|---|
| 400 | Eingabe ungültig |
| 401 | nicht angemeldet oder Token ungültig |
| 403 | nicht erlaubt (zum Beispiel Standardübung löschen) |
| 404 | nicht gefunden **oder fremde Daten** |
| 409 | Konflikt (Name vergeben, Übung noch in Verwendung) |
| 429 | Limit erreicht (Anzahl) |
| 500 | unerwarteter Fehler |

## D2. Bestehend (Stand heute, bleibt kompatibel)

```json
// GET /exercises  ->  [ { "id": 1, "name": "Bankdrücken", "category": "CHEST", "custom": false } ]
// POST /exercises { "name": "Fliegende", "category": "CHEST" } -> 201 ExerciseResponse
// GET /workouts   ->  [ { "id": 7, "date": "2026-12-14", "note": "", "sets": [
//        { "id": 31, "setNumber": 1, "exerciseId": 1, "exerciseName": "Bankdrücken", "weightKg": 60.0, "reps": 10 } ] } ]
// POST/PUT /workouts { "date": "2026-12-14", "note": "", "sets": [ { "exerciseId": 1, "weightKg": 60.0, "reps": 10 } ] }
```
**Erweiterung ab Schritt 15:** Satz bekommt `"warmup": false` (in Anfrage optional, Standard `false`; in Antwort immer vorhanden). Übungen kommen ab Schritt 18 zusätzlich mit `"repsMin"` und `"repsMax"` (Standard 8 und 12, `"goalCustom": false/true`).

## D3. Empfehlung

`GET /exercises/{id}/recommendation` → 200
```json
{ "action": "INCREASE_WEIGHT", "weightKg": 62.5, "targetReps": 8,
  "repsMin": 8, "repsMax": 12,
  "reason": "In den letzten zwei Einheiten alle Sätze bei 12 Wiederholungen. Daher plus 2,5 %.",
  "basedOnDate": "2026-12-14" }
```
`action`: `INCREASE_WEIGHT`, `INCREASE_REPS`, `HOLD`, `DECREASE`, `NO_DATA` (dann `weightKg` und `basedOnDate` = `null`, `reason` erklärt, was fehlt), `AFTER_BREAK` (Pause, Abschlag steht im `reason`). Die Frontend-Farbe folgt `action`: grün erhöhen, gelb halten oder Pause, rot senken, neutral ohne Daten.

`GET /exercises/{id}/goal` → `{ "repsMin": 8, "repsMax": 12, "custom": false }` · `PUT` mit `{ "repsMin": 6, "repsMax": 10 }` → 200 gleiche Form, 400 bei Verstoß gegen 1 ≤ min < max ≤ 30 · `DELETE` → 204, danach Standard.

## D4. Auswertungen

Gemeinsame Parameter: `weeks` (4, 12, 26 oder `0` für alles, Standard 12), `exerciseId` (optional; ohne = alle Übungen).
```json
// GET /stats/volume?weeks=12      -> { "weeks": [ { "weekStart": "2026-12-07", "volumeKg": 12450.0 } ] }
// GET /stats/frequency?weeks=12   -> { "weeks": [ { "weekStart": "2026-12-07", "workouts": 3 } ] }
// GET /stats/e1rm?exerciseId=1&weeks=12
//   -> { "points": [ { "date": "2026-12-07", "e1rmKg": 87.5, "weightKg": 70.0, "reps": 6 } ] }
// GET /stats/summary   -> { "workoutsThisWeek": 2, "weeklyGoal": 3, "volumeThisWeekKg": 8200.0,
//                           "volumeAvg4WeeksKg": 9100.0, "setsThisWeek": 28, "bestE1rmKg": 87.5 }
```
`weekStart` ist immer der Montag, Wochen ohne Training sind mit 0 enthalten, aufsteigend sortiert. `/stats/e1rm` verlangt `exerciseId` (sonst 400). `/stats/summary` speist die Startseite (Spez A6, Design 6).

## D5. Einstellungen und Daten löschen

`GET /me/settings` → `{ "weeklyGoal": 3 }` · `PUT` mit `{ "weeklyGoal": 4 }` (1 bis 7, sonst 400) → 200.
`DELETE /me/data` mit Body `{ "confirm": "LÖSCHEN" }` → 204; falsches Wort → 400. Das Wort wird auch im Backend geprüft.

## D6. Pläne

```json
// GET /plans -> [ { "id": 3, "name": "Oberkörper A", "items": [ { "exerciseId": 1, "exerciseName": "Bankdrücken", "position": 1, "sets": 3 } ] } ]
// POST/PUT /plans { "name": "Oberkörper A", "items": [ { "exerciseId": 1, "sets": 3 } ] }   (Reihenfolge = Position)
// POST /plans/from-workout/{workoutId} { "name": "Oberkörper A" } -> 201 Plan
// GET /plans/{id}/start -> { "note": "", "sets": [ { "exerciseId": 1, "exerciseName": "Bankdrücken",
//        "weightKg": 62.5, "reps": 8, "warmup": false, "recommended": true } ] }
```
Im Start-Entwurf ist `weightKg` `null` und `recommended` `false`, wenn keine Empfehlung vorliegt. Der Entwurf wird **nicht** gespeichert, er füllt Formular oder Live-Modus; gespeichert wird per `POST /workouts`.

## D8. Betrieb

`GET /health` → 200 `{ "status": "UP" }`, öffentlich, ohne Datenbankzugriff, nur zum Aufwecken.

---

# Teil E: Regeln für Betrieb, Datenschutz und Daten

## E1. Neue Variablen und Migrationen (aus dem Okta-Vorfall gelernt)

1. **Zuerst die Variablen in Render setzen, dann mergen.** Eine Migration läuft vor dem Start der App; fehlt eine Pflichtvariable, startet die App nicht und der Dienst bleibt auf dem alten Stand oder die Daten sind weg.
2. Jede neue Variable hat im Code einen sicheren Standard oder lässt die App bewusst nicht starten, nie stilles Weiterlaufen mit falschem Wert.
3. Vor jedem Merge mit Migration: Migration lokal gegen eine **gefüllte** Datenbank testen.
4. Neue Variablen sofort in die Variablenliste der README (ohne Wert).

Geplante neue Variablen: keine.

## E2. Datenschutz-Hinweis in der App

Auf der Einstellungsseite und in der README: gespeichert werden Okta-Kennung, E-Mail-Adresse, Trainings, Pläne, eigene Übungen. Es gehen keine Daten an weitere Dienste. Löschen jederzeit über „Alle meine Daten löschen". Ein Impressum ist bei einem nicht öffentlichen Studienprojekt voraussichtlich nicht nötig; **nicht geprüft**, im Zweifel den Prof fragen.

## E3. Übungskatalog

Heute 16 Standardübungen (V2). Für eine überzeugende Demo kommen in Migration V4 weitere dazu, damit jede Kategorie mindestens drei hat: zum Beispiel Fliegende, Kabelrudern, Hip Thrust, Wadenheben, Frontdrücken, Hammer Curls, Crunches, Russian Twist, Burpees. Namen und Kategorien werden im Schritt festgelegt; nur Übungen mit Gewicht und Wiederholungen, **zeitbasierte Übungen (zum Beispiel Plank) bleiben eine bekannte Einschränkung** (Wiederholungen = Sekunden, im README erwähnt).

## E4. Prüfpunkte statt Stundenrechnung

Es gibt keine Stundenplanung. Stattdessen feste Prüfpunkte, an denen anhand des Standes entschieden wird, was gestrichen wird. Die Entscheidung steht jeweils mit Datum in den Übergabe-Notizen des Arbeitsplans.

| Datum | Prüfung | Wenn nicht erreicht |
|---|---|---|
| Mo 21.12. | Schritte 7 bis 11 (Design-Fundament) fertig | Schritt 10 auf Anmeldung und Trainingsliste beschränken |
| Mo 28.12. | Schritte 12 bis 21 (Formel sichtbar) fertig | Schritte 30 bis 32 nicht beginnen |
| Do 31.12. | Etappen 4 und 5 (Fortschritt, Pläne Stufe 1) fertig | Schritt 25 vereinfachen, Schritt 29 begrenzen |
| So 03.01. | alle Use-Cases durchgespielt, `main` grün | Freeze trotzdem: Unfertiges wird entfernt oder abgeschaltet, nicht halb ausgeliefert |

Die Reihenfolge der Streichungen steht im Arbeitsplan unter „Kürzungsreihenfolge".
