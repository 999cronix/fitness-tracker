# Arbeitsplan Fitness-Tracker (zum Abarbeiten)

Stand: 16.12.2026, Fassung 3 (ohne KI, Feedback von Justin eingearbeitet) · Gehört zu:
- `Projektplan-Fitness-Tracker.md` (Strategie, Parameter, Quellen, Risiken)
- `Spezifikation-Fitness-Tracker.md` (**was** gebaut wird, Akzeptanzkriterien je Use-Case, Routen, Datenmodell, Technik)
- `Design-Whoop-Stil.md` (**wie** es aussieht: Farben, Schrift, Bausteine, Seitenaufbau)

Dieser Plan ist die **Reihenfolge**: von oben nach unten abarbeiten, jeden Schritt abhaken, bei der Übergabe weitergeben. „Spez A5" heißt Abschnitt A5 der Spezifikation, „Design 6" heißt Abschnitt 6 des Design-Leitfadens.

## So arbeiten wir

- **Staffel (D5):** Felix arbeitet den Plan bis zum Übergabepunkt ab, danach macht Justin beim nächsten Schritt weiter. **Vorschlag: nach Schritt 21** (Design, Übungen, Formel stehen). Wo übergeben wird, legt Felix fest.
- **Parallel arbeiten:** Justin übernimmt Etappe 0 (außer Schritt 4) und danach Etappe 4. **Schritt 15 (Migration V4) wird vorgezogen:** Felix macht ihn direkt nach Schritt 7, weil 22 und 23 seine Spalten brauchen. Schritt 24 wartet auf Schritt 7, **Schritt 26 auf 14 und 24** (beide ändern die Startseite).
- **Jeder Schritt:** eigener Branch, Pull Request, Review durch die andere Person, grünes CI, live geprüft (Definition of Done: Projektplan, Abschnitt 8). Schritte mit „Tests zuerst" beginnen mit den Tests. Jeder Schritt erfüllt die **Akzeptanzkriterien** des genannten Abschnitts der Spezifikation.
- **Aufwand:** S klein (bis etwa 2 Stunden), M mittel (halber bis ganzer Tag), L groß (mehr als ein Tag).
- **Migrationen fest nummeriert:** V4 in Schritt 15, V5 in Schritt 27. Nummern nie ändern oder wiederverwenden, bestehende Migrationen nie bearbeiten.
- **Verbindliche Schnittstellen:** Teil D der Spezifikation (Feldnamen, Beispiel-JSON, Fehlerformat). **Neue Variablen und Migrationen:** Regeln in Teil E1 (zuerst Variablen in Render setzen, dann mergen).
- **Prüfpunkte statt Stundenplan:** Spez E4 legt Termine fest (21.12., 28.12., 31.12., 03.01.), an denen der Stand geprüft und bei Rückstand gestrichen wird. Die Kürzungsreihenfolge unten gilt verbindlich.

## Übergabeprotokoll (bei jedem Wechsel)

- [ ] Alle Pull Requests gemergt oder bewusst geschlossen, `main` ist grün und live geprüft
- [ ] In diesem Plan alles Erledigte abgehakt, mit Datum
- [ ] Kurze Notiz „Übergabe" am Ende dieses Dokuments: was fertig ist, was offen ist, bekannte Fehler, Stolpersteine, geänderte Zugänge oder Variablen
- [ ] **Code-Rundgang von etwa 30 Minuten:** Der Gebende erklärt, was er gebaut hat. So kann jeder von beiden alles erklären (Präsentation, Klausur)
- [ ] Der Nehmende liest die Notiz und startet den nächsten Schritt mit einem neuen Branch


---

## Etappe 0: Rahmen (Di 15.12. bis Fr 18.12.)

Ziel: Pflichtpunkte absichern, bevor etwas Neues gebaut wird.

- [x] **1. Termine klären** (16.12., in Moodle geprüft): Finale Abgabe **So 17.01., 23:59** (Nachfrist Mo 18.01., 06:00), Screenshot-Dokumentation wird in Moodle hochgeladen.
- [x] **1b. Milestone 4 prüfen** (abgegeben, von Felix am 16.12. bestätigt) (S, Felix): War am 13.12. fällig, Nachfrist 30.12. *Fertig, wenn:* In Moodle steht die Abgabe als erfolgt.
- [ ] **2. Rest des Browser-Tests** (live am 16.12. von Felix getestet, alles funktioniert; offen nur noch `localhost`) (S): Laut Justin laufen Anmelden, Anlegen und Liste live. Offen: Bearbeiten, Löschen und Abmelden, live und auf `localhost`. *Fertig, wenn:* alles klappt oder Fehler stehen als Liste da.
- [ ] **3. Okta: Selbstregistrierung und Demo-Konto** (S, **Justin**, parallel): Felix als Admin hinzufügen, Selbstregistrierung einschalten, App neuen Nutzern zuweisen, Demo-Konto anlegen (Passwort nur in die E-Mail). Mit einer **frischen E-Mail-Adresse komplett** testen, auch ob Okta einen Passkey oder Okta Verify verlangt. *Fertig, wenn:* Ein neues Konto lässt sich registrieren, anmelden und kommt in die leere App (Spez A3).
  17.12.: **Macht Justin** (Absprache mit Felix).
- [ ] **4. Schutz für `main` und Auslieferung** (S, **Felix**, nur Repo-Besitzer): In beiden Repos `main` schützen (Pull Request und grünes CI nötig), in Render bei Auto-Deploy „After CI Checks Pass" wählen. *Fertig, wenn:* Ein direkter Push auf `main` wird abgelehnt.
  17.12.: `main` in beiden Repos geschützt (Pull Request und grüne CI nötig, gilt auch für Admins, keine Review-Pflicht). **Offen:** in Render bei beiden Diensten Auto-Deploy „After CI Checks Pass" wählen (Felix).
- [ ] **5. Sicherheit und Aufräumen** (M, **Justin**): `npm audit fix` (betrifft nur Entwicklungswerkzeuge), `baseline-on-migrate` und `baseline-version` aus `application.properties` entfernen (vor dem 29.12.), **Content-Security-Policy** fürs Frontend (muss Okta, Backend und Vuetify-Stile erlauben, Anmeldung danach live testen), abgeschlossene Branches löschen. Secret-Scan: laut Justin am 16.12. ohne Fund, Wiederholung in Schritt 49. *Fertig, wenn:* `npm audit` leer, Anmeldung läuft mit Policy.
  17.12.: `npm audit fix` (5 mittlere Warnungen nur in Testwerkzeugen bleiben, App selbst 0), Flyway-`baseline` entfernt, Content-Security-Policy gebaut, lokal committet. **Offen:** nach dem Deployen Anmeldung live testen, alte Branches löschen.
- [x] **6. Variablenliste** (17.12. im README des Backends, lokal committet; Abgleich mit dem Render-Dashboard in Schritt 49) (S): Tabelle aller Umgebungsvariablen (Name, Service, geheim ja oder nein, Wert nur im Render-Dashboard) in die README. *Fertig, wenn:* Jede Render-Variable steht in der Liste, ohne Werte.

## Etappe 1: Design-Fundament (Fr 18.12. bis Mo 21.12.)

Ziel: Alle Seiten sehen einheitlich im Whoop-Stil aus. Eine Person allein, damit es keine Konflikte gibt.

- [x] **7. Vuetify, Variablen, Schrift** (16.12. gemergt und live) (M, nach 5): Vuetify einbauen (Test-Konfiguration `server.deps.inline: ['vuetify']`), `tokens.css` und `base.css` mit allen Farben dunkel und hell aus Design 3, Inter lokal über `@fontsource-variable/inter`, Vuetify-Themes `dark` und `light` aus denselben Variablen. *Fertig, wenn:* Build, Lint und die 27 Tests laufen, Beispielseite zeigt Schwarz und Limette, im Netzwerk-Tab keine Anfrage an fremde Schriftserver.
- [x] **8. Rahmen und Navigation** (16.12. gemergt und live) (M): `AppShell` mit vier Bereichen (Training, Pläne, Fortschritt, Übungen) und Konto-Menü; Handy untere Navigation, ab 600 px Seitenleiste (Spez A1, B4); Themenwahl System/Dunkel/Hell (Standard Dunkel, gemerkt); Routen als leere Seiten; geschützte Routen mit Rücksprung nach der Anmeldung. *Fertig, wenn:* Alle Bereiche erreichbar, Wechsel des Themas ohne Neuladen, Router-Tests grün.
- [x] **9. Basis-Bausteine und Fehlerbehandlung** (16.12. gemergt und live) (M): `LoadingState`, `EmptyState`, `ErrorState`, `ConfirmDialog`, Snackbar über `ui`-Store; `apiRequest` bildet Fehlercodes auf deutsche Meldungen ab (Spez A2), 401 führt zur Anmeldung; **Backend:** `GET /health` (öffentlich) und ein `@RestControllerAdvice` mit einheitlichem Fehler-JSON (Format Spez D1); Server-Aufwecken: nach 5 s Hinweis „Der Server wacht auf" und Wiederholung. *Fertig, wenn:* Jeder Baustein hat Tests, ein ausgeschalteter Server zeigt den Hinweis statt eines Fehlers.
- [x] **10. Bestehende Seiten gestalten** (16.12. gemergt und live) (M): Anmeldung (mit Hinweis „Neu hier? Registriere dich auf der nächsten Seite"), Trainingsliste, Formular im neuen Stil mit allen Zuständen (Design 7). *Fertig, wenn:* Keine ungestaltete Seite, jeder Zustand sichtbar, bestehende Tests angepasst und grün.
- [ ] **10b. Angemeldet bleiben, einen Monat** (S, Wunsch von Felix, 16.12.): Zuerst in Okta beim App-Eintrag den Grant „Refresh Token" einschalten und in der Regel des Autorisierungsservers `default` die Laufzeit auf 30 Tage setzen (auch die Frist bei Nichtbenutzung). **Erst danach** im Frontend den Scope `offline_access` ergänzen, sonst schlägt die Anmeldung fehl. *Fertig, wenn:* Nach Schließen des Browsers und am nächsten Tag ist man noch angemeldet, „Abmelden" beendet die Anmeldung sofort.
  17.12.: **Macht Justin** (Absprache mit Felix).
- [ ] **10c. Idee (16.12., noch nicht entschieden): App-Sperre am Handy.** PIN zusätzlich zur Okta-Anmeldung, oder besser Passkey (Face ID, Fingerabdruck) über Okta. Eine eigene PIN ist nur ein Sichtschutz. Hängt mit 10b zusammen. Dazu später: Anmeldeseite gestalten.
  17.12.: **Macht Justin** (Absprache mit Felix).
- [ ] **11. Test-Helfer, Kontrast, Ausgangswerte** (16.12.: Test-Helfer `src/test/setup.ts` und Kontraste erledigt, Lighthouse offen) (S): Gemeinsamer Test-Helfer für Vuetify, Kontraste der Variablen messen und im Plan protokollieren (Design 3.3), Lighthouse-Barrierefreiheit als Ausgangswert notieren. *Fertig, wenn:* Messwerte stehen im Plan, Farben bei Bedarf angepasst.

  **Gemessene Kontraste (16.12., Schritt 11)**, jeweils der schlechteste Wert auf den drei Flächen (Mindestwert 4,5:1):

  | Farbe | Dunkel | Hell |
  |---|---|---|
  | `on-surface` | 18,42 | 16,93 |
  | `text-muted` | 8,98 | 7,37 |
  | `text-soft` | 5,34 | 5,26 |
  | `brand-text` | 10,19 | 6,10 |
  | `success` | 11,44 | 4,73 |
  | `warning` | 13,77 | 5,13 |
  | `error` | 4,63 | 5,51 |

  Lighthouse-Ausgangswert: noch nicht gemessen (braucht die laufende, angemeldete App; vor Schritt 41 nachholen).

Prüfpunkte mit Datum und Streichregeln: Spez E4.

## Etappe 2: Übungen und Trainingsliste (Sa 19.12. bis Di 22.12.)

Ziel: UC2, UC4, UC5 vollständig, UC3 vorbereitet (Spez A4, A5, A6).

- [x] **12. Seite „Übungen"** (16.12. gemergt und live) (M): Liste mit Suche und Kategorie-Filter, Marke „Standard", Anlegen (Name, Kategorie), Löschen mit Bestätigung, Meldungen für 403/409/429; `exercises`-Store. *Fertig, wenn:* Akzeptanzkriterien Spez A4 erfüllt (Wiederholungsbereich folgt in Schritt 20), Tests grün.
- [x] **13. Formular verbessern** (16.12. gemergt und live) (M): `ExerciseSelect` mit „Neue Übung" als Dialog, `SetRow` mit ± Knöpfen und passender Zahlentastatur, „Satz duplizieren", Entwurf im Browser (`useDraft`, je Nutzer), Komma und Punkt. *Fertig, wenn:* Akzeptanzkriterien Spez A5 (Formular, ohne Aufwärmsatz und Empfehlung) erfüllt.
- [x] **14. Trainingsliste mit Logik** (16.12. gemergt und live; die Karte heißt weiter `WorkoutItem`) (M): `WorkoutCard` mit gruppierten Sätzen und Volumen, Suche, Filter nach Übung und Zeitraum, Sortierung, „Mehr laden" (20), Löschen mit `ConfirmDialog`. *Fertig, wenn:* Akzeptanzkriterien Spez A6 erfüllt, Filter ohne neue Anfrage, Komponenten- und Composable-Tests grün (Kriterium „dynamisches Frontend").

## Etappe 3: Empfehlung per Formel, UC7 (Di 22.12. bis Mo 28.12.)

Ziel: Das Backend berechnet das nächste Gewicht. Parameter und Quellen: Projektplan, Abschnitt 13. Anzeige: Spez A8.

- [x] **15. Migration V4** (16.12. gemergt und live) (S, **Tests zuerst**): `workout_set.is_warmup` (Standard `false`), Tabelle `exercise_goal` (Nutzer, Übung, `reps_min`, `reps_max`, Regel 1 ≤ min < max ≤ 30), `app_user.weekly_goal` (1 bis 7, Standard 3). **Wird direkt nach Schritt 7 gemacht.** Zusätzlich weitere Standardübungen (Spez E3, jede Kategorie mindestens drei), **mit `name_key`** (Name in Kleinbuchstaben, Pflichtspalte seit V3). *Fertig, wenn:* Migration läuft auf leerer **und** gefüllter Datenbank, Repository-Tests grün, Satz-Anfrage und -Antwort enthalten `warmup`.
- [x] **16. Rechenklasse** (16.12. gemergt und live. Festgelegt: „verfehlt" = ein Arbeitssatz unter der unteren Grenze; „zweimal in Folge" nur beim selben Gewicht) (L, **Tests zuerst**): `RecommendationCalculator` ohne Datenbankzugriff, alle Werte in einer Konfigurationsklasse (Bereich 8 bis 12, zwei Einheiten in Folge, 2,5 % und 5 %, Rundung 1,25 kg, minus 5 % nach zwei verfehlten Einheiten, Pausenstufen, Aufwärmsätze, Arbeitsgewicht über geschätztes 1RM). *Fertig, wenn:* etwa 30 Testfälle laut Projektplan Abschnitt 13 grün, Ergebnis mit Aktion, Gewicht, Ziel-Wiederholungen, Grund (ein deutscher Satz je Ergebnistyp), Datum.
- [x] **17. Service und Route** (16.12. gemergt und live) (M): `RecommendationService`, `GET /exercises/{id}/recommendation`. *Fertig, wenn:* fremde Übung 404, ohne Verlauf ein Hinweis, Service- und Controller-Tests grün.
- [x] **18. Route für den Bereich pro Übung** (16.12. gemergt und live; die Übungsliste liefert zusätzlich repsMin, repsMax, goalCustom) (S): `GET`, `PUT`, `DELETE /exercises/{id}/goal` mit Validierung. *Fertig, wenn:* Grenzen werden mit 400 abgelehnt, nur eigene Daten.
- [x] **19. Aufwärmsatz und Empfehlung im Formular** (16.12. gemergt und live) (M, Frontend): Kontrollkästchen „Aufwärmsatz" an jeder Satz-Zeile, Anzeige in der Liste, `RecommendationCard` als Hinweis bei der Übungswahl mit „Übernehmen". *Fertig, wenn:* Akzeptanzkriterien Spez A5 und A8 (Anzeige) erfüllt, Tests grün.
- [x] **20. Bereichs-Editor** (16.12. gemergt und live) (M, Frontend): In der Übungsseite „Ändern" (leert die Felder), „Zurücksetzen", Voreinstellungen (Standard 8 bis 12, Kraft 1 bis 6, Muskelaufbau breit 6 bis 15). *Fertig, wenn:* Änderung ändert die Empfehlung, ungültige Werte werden angezeigt und abgelehnt, Tests grün.
- [x] **21. Erklärung für die README** (17.12. umgesetzt, im Pull Request zusammen mit 22) (S): Abschnitt „Wie die Empfehlung berechnet wird" mit Parametern, Quellen und dem Hinweis, dass die Schwellen Praxis-Heuristiken sind. *Fertig, wenn:* Text steht in der README.

> **Mögliche Übergabe (Vorschlag): nach Schritt 21.** Stand von `main`: Design im Whoop-Stil, Übungsseite, Trainingsliste mit Logik, Formular, Formel und Empfehlung sichtbar.

## Etappe 4: Fortschritt, UC6 (parallel möglich, sobald Schritt 7 und 15 gemergt sind)

Ziel: Spez A7 und Design 6 bis 8.

- [x] **22. Auswertungen im Backend** (17.12. umgesetzt, Pull Request offen; `summary` nimmt optional `exerciseId` für `bestE1rmKg`, Schnitt über die vier Wochen vor der laufenden) (M, **Tests zuerst**): `StatsCalculator` und Routen `GET /stats/volume`, `/stats/e1rm`, `/stats/frequency`, `/stats/summary` (Formate: Spez D4) (ISO-Woche, Aufwärmsätze zählen nicht, Epley nur bis 12 Wiederholungen, Wochen ohne Training als 0). *Fertig, wenn:* Rechentests mit festen Daten exakt, nur eigene Daten.
- [x] **23. Wochenziel** (17.12. umgesetzt, lokal committet, noch ohne Pull Request) (S): `GET/PUT /me/settings` (Wochenziel 1 bis 7) und eine Zeile in den Einstellungen. *Fertig, wenn:* Validierung getestet, Wert wird gespeichert.
- [x] **24. Ring, Bogen, Diagramme** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; der kleine Mini-Verlauf in der Kachel fehlt noch) (M, Frontend): `RingGauge`, `ArcGauge`, `StatCard`, `ChartCard`, Chart.js-Diagramme in den Farben aus Design 8, Textalternative und Leer-Zustand, Animation abschaltbar. *Fertig, wenn:* Bausteine einzeln getestet, Themenwechsel färbt Diagramme um.
- [x] **25. Fortschrittsseite** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; Übungsauswahl ist ein normales Auswahlfeld ohne eigenes Suchfeld) (L, Frontend, nach 22 und 24): Kacheln (Stufe 1), Trend beim Antippen (Stufe 2), Verlaufstabelle, Empfehlung und Zeitraum-/Übungsauswahl (Stufe 3). *Fertig, wenn:* Akzeptanzkriterien Spez A7 erfüllt. *Kürzbar:* Diagramme vereinfachen.
- [x] **26. Startseite im Whoop-Stil** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; „Training starten" springt zum Formular, der Live-Modus kommt erst in Schritt 31) (M, nach 14 und 24): Wochenziel-Ring, Volumen-Bogen, vier Kennzahl-Kacheln über der Trainingsliste, Knopf „TRAINING STARTEN". *Fertig, wenn:* Werte stimmen mit Schritt 22 überein, Leer-Zustand gestaltet.

## Etappe 5: Trainingspläne, UC9 (Mo 28.12. bis Do 31.12.)

Ziel: Spez A10.

- [x] **27. Datenbank und Grenzen** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; V5 auf gefüllter PostgreSQL 16 geprüft) (M, **Tests zuerst**): **Migration V5** `training_plan` und `plan_item`, höchstens 50 Pläne pro Nutzer und 30 Positionen pro Plan, Satzanzahl 1 bis 20. *Fertig, wenn:* Migration läuft, Repository- und Grenzwert-Tests grün.
- [x] **28. Routen** (17.12. umgesetzt, lokal committet, noch ohne Pull Request) (M, nach 17): `GET/POST /plans`, `GET/PUT/DELETE /plans/{id}`, `POST /plans/from-workout/{id}`, `GET /plans/{id}/start` (Entwurf mit empfohlenen Gewichten). *Fertig, wenn:* fremde Pläne 404, ohne Verlauf nur Satzanzahl, Übung in einem Plan lässt sich nicht löschen (409).
- [x] **29. Seite „Pläne", Stufe 1** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; Klickweg mit echtem Backend noch offen) (M, Frontend): „Als Plan speichern" an jedem Training, Liste, Umbenennen, Löschen, „Training starten" öffnet das vorbereitete Formular. *Fertig, wenn:* Weg Plan, Start, Speichern klappt im Browser, Tests grün.
- [x] **30. Plan-Editor, Stufe 2** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; „Bearbeiten" ersetzt „Umbenennen") (M, Frontend, **nur wenn Zeit**): Übungen wählen, Reihenfolge ändern, Satzanzahl. *Fertig, wenn:* Neuer Plan ohne bestehendes Training anlegbar. Fehlt die Zeit, entfällt der Schritt.

## Etappe 6: Live-Modus, UC3 (Do 31.12. bis Sa 02.01., **nur wenn Zeit**)

- [x] **31. Logik** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; am echten Handy noch nicht ausprobiert) (M, **Tests zuerst**): `useLiveSession` (Sätze, aktuelle Übung, Vorbelegung mit Empfehlung, laufende Sicherung im Browser, Beenden nur mit mindestens einem Satz) und `useRestTimer` (rechnet mit der Uhrzeit, 30 bis 300 s). *Fertig, wenn:* Neuladen und Tabwechsel getestet.
- [x] **32. Seite** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; am echten Handy noch nicht ausprobiert) (L, Frontend): `/training/live` im Vollbild mit Großzahl, `RestTimer` als Ring, Start aus Plan oder frei, „Training beenden" speichert über dieselbe Route wie das Formular. *Fertig, wenn:* Akzeptanzkriterien Spez A5 (Live-Modus) erfüllt.

## Etappe 7: Datenbank erneuern (Di 29.12., Pflichttermin)

- [ ] **33. Render-Datenbank erneuern** (S): Neue Datenbank anlegen, drei Variablen setzen, Migrationen laufen lassen, einmal komplett testen. Alte Daten werden nicht gesichert, das Demo-Konto bekommt seine Daten erst nach dem Freeze (Schritt 46). *Fertig, wenn:* Die Live-App läuft auf der neuen Datenbank.

*Die Schritte 34 bis 37 (KI) sind am 16.12. entfallen. Die Nummern bleiben frei, damit Verweise stimmen.*

## Etappe 8: Meine Daten löschen, UC10 (Fr 01.01. bis So 03.01.)

- [x] **38. Backend** (17.12. umgesetzt, lokal committet, noch ohne Pull Request) (M, **Tests zuerst**): `DELETE /me/data` in einer Transaktion (Trainings, Pläne, eigene Übungen, Bereiche; Standardübungen und Konto bleiben). *Fertig, wenn:* Test mit zwei Nutzern zeigt, dass nur die eigenen Daten verschwinden.
- [x] **39. Einstellungsseite** (17.12. umgesetzt, lokal committet, noch ohne Pull Request) (S, Frontend): `/settings` mit Name, Themenwahl, Wochenziel, Hinweis zu den gespeicherten Daten, „Alle meine Daten löschen" mit Eingabe des Wortes LÖSCHEN. *Fertig, wenn:* Akzeptanzkriterien Spez A11 erfüllt.

> **Feature-Freeze: So 03.01.** Ab hier kein neues Feature mehr. Gate: Alle Use-Cases sind einmal durchgespielt, `main` ist grün und live.

## Etappe 9: Feinschliff und Doku (Mo 04.01. bis So 10.01.)

- [x] **40. Zustände und Handy** (17.12. umgesetzt, lokal committet, noch ohne Pull Request; bei 375 px mit erfundenen Daten geprüft, am echten Handy noch nicht) (M): Laden, Fehler, leere Listen und schmale Ansicht (375 px) in **jeder** Seite prüfen und angleichen (Design 10).
- [ ] **41. Barrierefreiheit und Kontrast** (S): Kontraste erneut messen, Tastaturbedienung, Lighthouse-Wert mit Ausgangswert aus Schritt 11 vergleichen (Ziel ≥ 95).
  17.12.: Kontraste und Beschriftungen auf sechs Seiten in Hell und Dunkel ohne Fund (375 px, erfundene Daten), Seitentitel ergänzt, lokal committet. **Offen:** Lighthouse an der Live-App und einmal mit der Tab-Taste durchklicken.
- [ ] **42. Testlücken schließen** (M): Abdeckungsbericht erzeugen (Backend und Frontend), Lücken in Formel, Zugriffsschutz (je Route „fremder Nutzer") und Fehlerfällen füllen, CI-Status in die README. *Fertig, wenn:* Abdeckung dokumentiert, CI auf `main` grün.
  17.12.: Abdeckung dokumentiert (Backend 98 % Zeilen, 192 Tests; Frontend 93 %, 201 Tests), Zugriffsschutz je Route getestet, CI-Badge in beiden READMEs, lokal committet. **Offen:** CI auf `main` grün, erst nach dem Merge prüfbar.
- [x] **43. Fehlerbehandlung und Logging prüfen** (17.12. geprüft, lokal committet, noch ohne Pull Request; das Render-Log wurde nicht angesehen) (S): einheitliche Fehlerantworten, sinnvolle HTTP-Codes, keine Tokens oder Personendaten im Log.
- [x] **44. README final** (17.12. geschrieben, lokal committet, noch ohne Pull Request; „bei Okta registrieren" gilt erst nach Schritt 3) (M): Benutzerteil (Registrieren, Anmelden, jeder Use-Case in wenigen Sätzen), Technikteil (Architektur, Variablen ohne Werte, Tests starten), Hinweis zu den Daten (Spez C6).
- [ ] **45. Manuelles Testprotokoll** (M): Jeder durchläuft die Use-Cases des anderen in Chrome, Safari und am Handy, Aufwachzeit nach Schlaf messen (Ziel unter 3 s nach dem Aufwachen), Fehler eintragen und beheben.
- [ ] **46. Demo vorbereiten** (S): Demo-Konto mit Daten (nur in diesem Konto), Demo-Skript für 6 Minuten (Training erfassen, Empfehlung, Fortschritt), Notfallplan (Aufnahme oder Screenshots, falls Internet oder Render ausfallen).

## Etappe 10: Stabilisieren und Abgabe (Mo 11.01. bis So 17.01.)

Nur noch Fehlerkorrekturen, jede einzeln mit Test.

- [ ] **47. Screenshot-PDF** (M, fertig Mi 13.01., gesendet **Do 14.01.**): ein Bild pro Use-Case mit Erklärung „wo und wie umgesetzt", Dunkel (und ein Hell-Beispiel), Handy und Laptop wo sinnvoll. *Fertig, wenn:* PDF verschickt, Weg laut Schritt 1.
- [ ] **48. Probe 1 und 2** (S): 6 Minuten, beide gleich lang, mit Wechsel. Zweite Probe mit Zeitmessung.
- [ ] **49. Sicherheit erneut** (S, Fr 15.01.): Secret-Scan inklusive Historie, `npm audit`, Variablenliste mit Render abgleichen.
- [ ] **50. Letzter Live-Check** (S, Sa 16.01.): Backend aufwecken, jeden Use-Case live durchspielen, Datenbank-Ablauf prüfen, Demo-Konto prüfen.
- [ ] **51. Abgabe-Checkliste** (S, Sa 16.01.): Projektplan, Abschnitt 11, vollständig abhaken.
- [ ] **52. Abgabe** (So 17.01., 23:59 intern, laut Folie Mo 18.01.): Alles abgegeben, Präsentationstermin bestätigt.

---

## Nicht Teil dieses Plans (nur bei großem Vorsprung und nur vor dem Freeze)

Körpergewicht, Cardio, KI-Funktionen, Concept2-Import, Wochenplan mit mehreren Trainingstagen.

## Kürzungsreihenfolge bei Zeitnot (verbindlich)

**Von Anfang an „nur wenn Zeit":** Schritte 30 (Plan-Editor), 31 und 32 (Live-Modus). Sie werden erst begonnen, wenn alle anderen Schritte bis 32 fertig sind.
Reicht es trotzdem nicht: 1. Schritt 25 vereinfachen (nur Kacheln und eine Linie), 2. Schritt 29 auf „Als Plan speichern" und „Training starten" begrenzen.
Die Schritte 16 und 17 (Formel) bleiben, sie sind der Kern der Idee. Schritt 38 und 39 sind klein und bleiben.

## Übergabe-Notizen

### 16.12.2026, Felix an Justin (paralleler Start)

**Stand**
- Plan auf Fassung 3: **keine KI** (UC8 und Schritte 34 bis 37 entfallen), dein Feedback ist eingearbeitet.
- Schritt 1 erledigt: Abgabe **So 17.01., 23:59**, Screenshot-Dokumentation in Moodle.
- Schritt 7 liegt als [Pull Request 2](https://github.com/999cronix/fitness-tracker-frontend/pull/2) im Frontend. Bitte **reviewen und mergen**, danach `npm install`.

**Du kannst sofort**
- Schritt 3 (Okta: Selbstregistrierung, Demo-Konto, Felix als Admin), mit frischer E-Mail-Adresse testen.
- Schritt 5 (`npm audit fix`, Content-Security-Policy, `baseline` entfernen). Erst **nach dem Merge von Pull Request 2** vom neuen `main` abzweigen, sonst gibt es Konflikte in `package.json`.
- Schritt 6 (Variablenliste).

**Danach:** Etappe 4 (Schritte 22 bis 24), sobald Schritt 15 (Migration V4, macht Felix als Nächstes) gemergt ist.

**Felix macht:** 1b (Milestone 4 prüfen), Rest von 2, Schritt 4, Schritt 15, dann Schritt 8.
