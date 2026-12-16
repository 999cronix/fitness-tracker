# Projektplan Fitness-Tracker (Fassung 2)

Stand: 15.12.2026 · Team: Felix, Justin · Basis: Projektideen (07.12.), Projektkonzept (05.10.), Bewertungsfolien (Thema 8 Folie 3 und 33, Thema 11 Folie 5 und 6), Codestand auf `main` (Backend `cff5b0d`, Frontend `5dd4048`).

Diese Fassung ersetzt die Reihenfolge aus den Projektideen. Die Ideensammlung bleibt als Steinbruch bestehen.

## 1. Ziel und Leitlinien

Dafür gilt:
1. **Erst alle Pflichtpunkte absichern** (Abschnitt 3), denn sie entscheiden über das Bestehen.
2. **Die präsentierte Idee umsetzen:** Das Backend berechnet das nächste Gewicht per Formel. Die ursprünglich genannte KI-Prüfung ist am 16.12. gestrichen (D3).
3. **Qualität vor Umfang.** Laut Folie reichen 7 Use-Cases für 1,0. Mehr bringt nichts, Fehler kosten Punkte.
4. **Ab dem Feature-Freeze nur noch kleine, getestete Änderungen** (Folie 6: „immer nur eine Änderung nach der anderen und zwischendurch testen").
5. **README und Präsentation versprechen nur, was geliefert wird.**

## 2. Termine

| Termin | Was | Quelle |
|---|---|---|
| Di 15.12. | Heute, Start Phase 0 | – |
| Di 29.12. | **Render-Datenbank erneuern** (die kostenlose läuft nach 30 Tagen ab, Anlage war am 29.11.) | Render-Hinweis |
| So 03.01. | **Feature-Freeze** | eigener Vorschlag |
| Do 14.01. | Screenshot-PDF fertig und gesendet | eigener Vorschlag |
| Sa 16.01. | Letzter Live-Check, Abgabe-Checkliste | eigener Vorschlag |
| **So 17.01., 23:59** | interner Abgabetermin (laut Konzept) | Projektkonzept |
| Mo 18.01., 23:59 | Abgabe laut Folie, Präsentation 19. bis 23.01. | Thema 11 Folie 5 |

**Widerspruch:** Das Konzept nennt 17.01. mit Präsentation 18. bis 22.01., die Folie 18.01. mit 19. bis 23.01. Bis zur Klärung in Moodle gilt **So 17.01.** als Abgabe.

## 3. Pflichtvorgaben vom Prof (Bestehen, Note 3,0)

| Nr | Vorgabe (Folie 5) | Stand | Was noch zu tun ist | Fällig |
|---|---|---|---|---|
| P1 | Web-App auf Render, öffentlich erreichbar | erfüllt | Nach jedem Merge Live-Check, Aufwecken vor der Präsentation | laufend |
| P2 | Entitäten in der Datenbank, von Nutzern über die Oberfläche erstellbar | erfüllt | Datenbank am 29.12. erneuern | 29.12. |
| P3 | Frontend- und Backend-Tests, automatisch von GitHub ausgeführt (CI/CD) | erfüllt (`ci.yml` in beiden Repos, 60 und 27 Tests) | `main` schützen (nur mit grünem CI), Render-Deploy nach grünem CI (zu prüfen), CI-Status in die README | 18.12. |
| P4 | Keine Credentials im Klartext auf GitHub | laut Justin am 16.12. kein Fund, auch in der Historie | keine Zugangsdaten in README oder Beispieldateien, Scan wiederholen | 15.01. |
| P5 | App setzt grob die präsentierte Idee um, mit Spring, Vue, Postgres | teilweise | Formel-Empfehlung bauen (UC7); Wegfall der KI-Prüfung in der Präsentation kurz begründen | 03.01. |
| P6 | PDF mit Screenshot-Dokumentation vor der Deadline an den Dozenten geschickt | offen | Pro Use-Case ein Screenshot mit Erklärung, Weg (E-Mail oder Moodle) klären | 14.01. |
| P7 | Demonstration in der Übung, README erklärt die Bedienung | offen | Benutzerteil in der README (nicht nur Technik) | 10.01. |
| P8 | 6 Minuten proben, beide präsentieren gleich lang | offen | Ablauf und Aufteilung festlegen, zweimal proben | 15.01. |

Dazu die Moodle-Aufgabe Finalabgabe: Frontend- und Backend-Tests mit GitHub Actions, App öffentlich unter der Frontend-Adresse, **selbsterklärend benutzbar**, Screenshot pro Use-Case, der zeigt, wo und wie er umgesetzt ist.

## 4. Bewertungsdimensionen (3,0 bis 1,0) und Maßnahmen

| Dimension | Ziel | Maßnahmen | Nachweis |
|---|---|---|---|
| **Funktionsumfang** | 9 Use-Cases, zwei davon Reserve | Abschnitt 5 | Screenshot-PDF |
| **Styling** | durchgängig gestaltet, „sieht vernünftig aus" | UI-Bibliothek oder eigene Design-Variablen, einheitliches Layout, Handy-Ansicht, Kontraste, Lade-, Fehler- und Leerzustände | Screenshots, eigener Check mit Lighthouse |
| **Dynamisches Frontend** | spürbare Logik im Client | Suchen, Filtern, Sortieren im Client, Eingabeprüfung vor dem Senden, `computed`-Werte für Diagramme, wiederverwendbare Komponenten und Composables, Router-Wächter (vorhanden) | Code-Struktur, Tests |
| **Tests und Continuous Delivery** | Tests mit Aussagekraft, Auslieferung nur nach grünem CI | Formel zuerst testen (Grenzwerte), Service- und Controller-Tests, Sicherheitstests, Frontend-Komponententests, Testabdeckung sichtbar machen | CI-Läufe, Abdeckungsbericht |
| **Backend-Struktur** | klar getrennte Schichten | Controller → Service → Repository (vorhanden), DTOs, zentrale Fehlerbehandlung (`@RestControllerAdvice`), sinnvolle HTTP-Codes, Logging ohne Tokens und Personendaten, Formelklasse ohne Datenbankzugriff | Code-Review |
| **Zusatzpunkte** | drei von vier | Authentisierung (Okta, erledigt), Multi-User (erledigt), Eingabevalidierung (erledigt, auf neue Routen ausdehnen). Externe API entfällt mit der KI. | README, Demo |
| **Minuspunkte vermeiden** | keine | Secret-Scan, keine Klartext-Passwörter (Okta speichert sie), Fehlerfreiheit durch Freeze und manuelles Testprotokoll | Checkliste Abschnitt 11 |

## 5. Use-Cases (Ziel: 9, 7 genügen)

| UC | Use-Case | Stand | Hinweis |
|---|---|---|---|
| UC1 | Registrieren und Anmelden (Okta) | Anmelden gebaut; Registrieren siehe D4 (Selbstregistrierung muss in Okta eingeschaltet werden) | Anmelden live laut Justin getestet, Abmelden noch prüfen |
| UC2 | Übungen verwalten: Katalog, eigene Übung anlegen und löschen | **nur Backend gebaut, Oberfläche fehlt** | Seite „Übungen" siehe Spezifikation A4 |
| UC3 | Training mit Sätzen anlegen: Formular und **Live-Modus** | Formular gebaut, Live-Modus fehlt | Spezifikation A5 |
| UC4 | Training bearbeiten | gebaut | |
| UC5 | Training löschen | gebaut | |
| UC6 | Fortschritt sehen: Verlauf pro Übung und Dashboard (Volumen pro Woche, geschätztes 1RM) | offen | Berechnung im Backend, Aufbereitung und Filter im Frontend |
| UC7 | **Empfehlung:** nächstes Gewicht und nächste Wiederholungen per Formel | offen | Kern der Idee, siehe D1 |
| UC9 | **Trainingsplan** anlegen und ein Training daraus starten (Vorlage mit Übungen und Satzanzahl, beim Start sind die empfohlenen Gewichte schon eingetragen) | offen | wurde am 15.12. gewünscht, in Stufen und mit Kürzungsreihenfolge, siehe Abschnitt 16 |
| UC10 | **Meine Daten löschen** (Trainings, Pläne, eigene Übungen) | offen | klein, Spezifikation A11 |

**Kürzungsreihenfolge bei Zeitnot (UC7 wird nicht gekürzt):** Plan-Editor und Live-Modus sind von Anfang an „nur wenn Zeit". Danach: Dashboard vereinfachen, dann die Pläne-Seite auf Speichern und Starten begrenzen.

**Optional, nur bei Vorsprung und nur vor dem Freeze:** Körpergewicht, Cardio, KI-Funktionen, Import aus Concept2. Sie bringen keine zusätzlichen Punkte, wenn die 7 stehen. Nach dem Freeze kommt nichts davon mehr dazu.

## 6. Querschnittsaspekte (nicht vom Prof genannt, aber nötig)

**Betrieb**
- Render-Datenbank am 29.12. neu anlegen. Danach drei Variablen setzen, die Migrationen legen das Schema und die Standardübungen neu an, **alle Daten gehen verloren**. Es wird nichts gesichert; Demo-Daten kommen erst nach dem Freeze ins Demo-Konto.
- Der kostenlose Backend-Dienst braucht nach einer Pause rund eine Minute zum Start. Vor der Präsentation und vor jeder Vorführung aufrufen.
- Okta-Plan erlaubt laut Justin 10 aktive Nutzer. Das reicht für Demo und Test, aber nicht für beliebig viele Testkonten.
- Neue Variablen und Migrationen nach den Regeln in Spezifikation Teil E1 (erst Variablen setzen, dann mergen).
- Eine Tabelle aller Umgebungsvariablen führen (Name, Service, geheim ja/nein, Wert nur im Render-Dashboard).

**Sicherheit**
- Secret-Scan (Historie eingeschlossen), `npm audit` und Gradle-Abhängigkeiten prüfen (die Meldungen zu `cross-spawn`, `glob`, `minimatch` sind noch offen), keine Zugangsdaten in Beispieldateien.
- Logs ohne Tokens, E-Mail-Adressen und Passwörter.

**Zusammenarbeit**
- Alles über Branch und Pull Request, der andere reviewt, `main` ist geschützt. Der Satz „wir committen direkt auf `main`" aus den Projektideen gilt nicht mehr.
- **Staffel (D5):** Felix arbeitet den Arbeitsplan (`Arbeitsplan-Fitness-Tracker.md`) bis zu einem Übergabepunkt ab, Justin macht danach weiter. Zur Übergabe gehört ein Code-Rundgang, damit beide beide Teile erklären können (Präsentation und Klausur).
- Das Design-Fundament macht eine Person allein, um Konflikte zu vermeiden.

**Dokumentation und Demo**
- README: Benutzerteil (Anmelden, jeder Use-Case in wenigen Sätzen), Technikteil (Architektur, Variablen ohne Werte, Tests starten), CI-Status.
- Demo-Skript für 6 Minuten, Demo-Konto mit vorbereiteten Daten, Notfallplan (Screenshots oder Aufnahme) falls Internet oder Render ausfallen.

**Qualitätssicherung**
- Manuelles Testprotokoll: pro Use-Case ein Durchlauf in Chrome, Safari und auf dem Handy, vor dem Freeze und vor der Abgabe.
- Fehlerzustände gezielt testen: Backend schläft, Token abgelaufen, leere Liste, ungültige Eingabe.

## 7. Phasenplan

| Phase | Zeitraum | Inhalt | Ergebnis |
|---|---|---|---|
| 0 Rahmen | Di 15.12. bis Fr 18.12. | Login im Browser testen, D4 umsetzen (Selbstregistrierung und Demo-Konto in Okta, Felix wird dort Admin, Registrierung einmal komplett testen), Entscheidungen D1 bis D6, `main` schützen, Render-Deploy nach CI prüfen, Secret-Scan, `npm audit fix`, Branches aufräumen, Moodle-Termine klären | Pflichtpunkte P1 bis P4 abgesichert |
| 1 Design-Fundament | Fr 18.12. bis Mo 21.12. | Vuetify, Whoop-Stil (`Design-Whoop-Stil.md`), Navigation, Grundbausteine, Fehlerformat, Zustände | alle bestehenden Seiten gestaltet |
| 2 Kern | Sa 19.12. bis Mo 28.12. (24. bis 26.12. Puffer) | UC2 Übungsseite, UC3/UC4/UC5 Formular und Liste mit Logik, UC7 Formel (Tests zuerst), parallel UC6 Auswertung und Startseite | UC2 bis UC7 fertig (Arbeitsplan Schritte 12 bis 26) |
| 2b Pläne und Live | Mo 28.12. bis Sa 02.01. | UC9 Pläne (Stufe 1; Stufe 2 nur wenn Zeit), Live-Modus (nur wenn Zeit), UC10 Daten löschen | UC9 und UC10 fertig (Schritte 27 bis 32, 38, 39) |
| **Termin** | Di 29.12. | Render-Datenbank erneuern, Variablen setzen, Live-Test | Daten- und Betriebsrisiko erledigt |
| **Freeze** | So 03.01. | Kein neues Feature mehr | |
| 4 Feinschliff und Doku | Mo 04.01. bis So 10.01. | Lade- und Fehlerzustände, Handy, Barrierefreiheit, Testlücken, README-Benutzerteil, Testprotokoll, Fehlersuche | stabile App |
| 5 Stabilisieren | Mo 11.01. bis Fr 15.01. | nur Fehlerkorrekturen, Screenshot-PDF fertig (13.01.) und gesendet (14.01.), zweimal proben, Secret-Scan erneut | abgabebereit |
| Abgabe | Sa 16.01. und So 17.01. | Live-Check, Checkliste Abschnitt 11, Datenbank prüfen | abgegeben |

Zeitpuffer: Weihnachten und Klausurvorbereitung (Klausur zählt 50 %) sind nicht eingeplant. Der Plan hat deshalb nach hinten Luft: Phase 3 darf auf Kosten der Reserve-Use-Cases wachsen, nicht auf Kosten der Pflichtpunkte.

## 8. Definition of Done (pro Feature)

- Branch und Pull Request, Review durch die andere Person
- neue Logik hat Tests, CI ist grün
- gestaltet, mit Lade-, Fehler- und Leerzustand
- Eingaben im Frontend und im Backend geprüft, sinnvolle HTTP-Codes
- keine Zugangsdaten im Code oder in Beispieldateien
- README und Screenshot aktualisiert, falls für Nutzer sichtbar
- nach dem Merge live geprüft

## 9. Offene Entscheidungen (mit Empfehlung)

| Nr | Frage | Empfehlung | Bis |
|---|---|---|---|
| D1 | Regel der Formel (UC7) | **Entschieden (15.12.)** mit Parametern und Quelleneinordnung in Abschnitt 13. Bereich 8 bis 12 pro Übung einstellbar, Steigerung nach zwei Einheiten in Folge, prozentuale Schritte, Aufwärmsatz-Markierung, Pausenregeln. | erledigt |
| D2 | UI-Bibliothek oder eigenes CSS | **Entschieden (15.12.): Vuetify 4.** Befund in Abschnitt 14 (PrimeVue 5 wegen Lizenzschlüssel ausgeschieden, Element Plus als Rückfall). Einrichtung in Phase 1: `vite-plugin-vuetify`, Test-Konfiguration `server.deps.inline: ['vuetify']`, eigene Design-Variablen und eigenes Layout bleiben Pflicht. | erledigt |
| D3 | KI-Anbieter | **Entschieden (16.12.): keine KI.** Die kostenlose Gemini-Stufe ist für Nutzer in der EU laut Bedingungen nicht erlaubt, eine bezahlte Anbindung wird nicht gebaut. | erledigt |
| D4 | Wie kommt der Prüfer in die App? | **Entschieden (15.12.): Selbstregistrierung in Okta einschalten, dazu ein Demo-Konto als Notlösung** (Passwort nur in der E-Mail). Neue Konten bleiben leer, kein Beispieldaten-Knopf. Trainingspläne ergänzen das (UC9). Schritte in Abschnitt 16. | umsetzen bis 18.12. |
| D5 | Wer baut welchen Teil | **Entschieden (15.12.): Staffel.** Felix arbeitet den nummerierten Arbeitsplan bis zu einem Übergabepunkt ab, Justin macht beim nächsten Schritt weiter. Vorschlag für den Übergabepunkt: nach Schritt 21 (Formel). Details und Übergabeprotokoll im Arbeitsplan. | Übergabepunkt festlegen bis 21.12. |
| D6 | Abgabetermin | **Geklärt (16.12., Moodle): So 17.01., 23:59**, Nachfrist Mo 06:00; Screenshot-Dokumentation als Moodle-Abgabe. | erledigt |
| D7 | Aussehen | **Entschieden (15.12.): Whoop-Stil**, dunkel als Standard, Hell-Modus, mobile-first, Limette als Markenfarbe. Siehe `Design-Whoop-Stil.md`. | erledigt |

## 10. Risiken

| Risiko | Gegenmaßnahme |
|---|---|
| Zu viel Umfang, Fehler kurz vor der Abgabe | Freeze am 03.01., Reserve-Use-Cases nur vor dem Freeze |
| Datenbank läuft ab | Termin 29.12., Betriebsliste |
| Prüfer kommt nicht ins System | D4 früh klären |
| Render schläft in der Präsentation | vorher aufrufen, Notfallaufnahme |
| Zugangsdaten landen in GitHub | Secret-Scan, Review-Punkt in der Definition of Done |
| Merge-Konflikte kurz vor Schluss | kleine Pull Requests, Design-Fundament von einer Person, Feature-Freeze |
| Eine Person kann Teile nicht erklären | Code-Rundgang bei jeder Übergabe, gegenseitige Reviews, Probe mit Wechsel |

## 11. Abnahme-Checkliste vor der Abgabe (15. bis 17.01.)

- [ ] Frontend und Backend live, Aufwecken getestet
- [ ] CI auf `main` grün, Tests laufen in beiden Repos
- [ ] Secret-Scan (inklusive Historie) sauber, keine Zugangsdaten in README
- [ ] Alle gebauten Use-Cases (mindestens 7 von 9) einmal durchgespielt (Chrome, Safari, Handy)
- [ ] Screenshot-PDF mit einem Bild pro Use-Case (Wo und wie umgesetzt) gesendet
- [ ] README mit Benutzerteil, Technikteil, CI-Status
- [ ] Zugang für den Prüfer geklärt und getestet
- [ ] Datenbank läuft bis nach der Präsentation (Ablauf prüfen)
- [ ] Präsentation zweimal geprobt, 6 Minuten, beide gleich lang
- [ ] Abgabetermin in Moodle bestätigt

## 12. Nicht belegt, noch zu prüfen

- Genauer Abgabetermin (Widerspruch zwischen Konzept und Folie)
- Ob Render den Deploy erst nach grünem CI auslösen kann und ob unser Okta-Plan Selbstregistrierung erlaubt
- Aussagen aus den Projektideen zu Strava, Coros und Concept2 (API-Bedingungen, Preise) sind nicht nachgeprüft, deshalb kein Bestandteil der Pflichtstufen
- Weg der Screenshot-Abgabe: Folie 3 sagt E-Mail, Folie 5 „an den Dozenten geschickt", die Moodle-Aufgabe Finalabgabe führt sie unter „Abzugeben"

## 13. D1: Formel für die Empfehlung (UC7), entschieden am 15.12.2026

**Grundlage:** Literaturrecherche (15.12.) und eigene Quellenprüfung.

**Geprüft:** 16 PubMed-Nummern und 6 PMC-Nummern aus dem Bericht existieren, Autor, Jahr, Zeitschrift und Thema stimmen. Der ACSM-Abstract (PMID 19204579) bestätigt wörtlich: 8 bis 12 RM für Einsteiger, 1 bis 6 RM für schwere Phasen, **2 bis 10 % mehr Last, wenn die gewünschte Wiederholungszahl um ein bis zwei übertroffen wird**.

**Nicht geprüft:** die Volltexte (Effektstärken und Prozentwerte aus den Studien), die Formulierung „in zwei aufeinanderfolgenden Einheiten" (steht nicht im ACSM-Abstract, kommt aus der „2-für-2-Regel") und die Aufteilung nach Muskelgruppen bei ACSM.

**Der Bericht räumt selbst ein:** Alle Schwellen der Software (nach wie vielen Einheiten senken, um wie viel Prozent, Mindestdaten, Pausentage) sind **Praxis-Heuristiken ohne direkte Studien**. Das schreiben wir genauso in die README, mit Quellen für die Richtung und ohne falsche Genauigkeit.

**Aufbau:** Eine reine Rechenklasse ohne Datenbankzugriff, ein Service, der die letzten Einheiten holt, eine Route für die Empfehlung. Alle Werte stehen in einer Konfigurationsklasse. Das Ergebnis enthält Aktion, Gewicht, Ziel-Wiederholungen, Grund und das Datum der Einheit, auf der es beruht. 

### Parameter (Standardwerte, alle änderbar)

| Parameter | Wert | Einordnung |
|---|---|---|
| Wiederholungsbereich (Standard) | 8 bis 12 | ACSM 2009 für Einsteiger (geprüft). Pro Übung einstellbar (1 bis 30). Voreinstellungen im Editor: „Standard 8 bis 12", „Kraft 1 bis 6" (ACSM, schwere Phase), „Muskelaufbau breit 6 bis 15" (Schoenfeld 2021) |
| Steigerung ausgelöst | in **zwei Einheiten in Folge** erreichen alle Arbeitssätze die Obergrenze | Double Progression, ACSM-Idee, „zwei Einheiten" aus der 2-für-2-Regel (Praxis) |
| Schrittgröße | prozentual vom Arbeitsgewicht: Oberkörper und Isolation **2,5 %**, Beine, Rücken, Ganzkörper **5 %**; gerundet auf **1,25 kg**, mindestens ein Rundungsschritt | Spanne 2 bis 10 % aus ACSM (geprüft), Zuordnung nach Kategorie und Rundung sind eigene Entscheidungen, konservativ gewählt |
| Erste verfehlte Einheit | Gewicht wiederholen | Praxis |
| Zweite verfehlte Einheit in Folge | Gewicht **minus 5 %** | Praxis-Heuristik, Bericht: keine Studie zu Schwelle und Prozent |
| Aufwärmsätze | neues Feld `is_warmup` am Satz (Kontrollkästchen in der Oberfläche); unmarkierte Sätze unter **65 %** des schwersten Satzes der Einheit zählen automatisch nicht | Datenhygiene, Praxis |
| Arbeitsgewicht | Gewicht des Satzes mit dem höchsten geschätzten 1RM (Epley, nur Sätze mit höchstens 12 Wiederholungen); nur Sätze mit **diesem** Gewicht werden bewertet, Back-off- und Drop-Sätze zählen nicht | Epley und Brzycki sind bis etwa 10 Wiederholungen gleich genau (Brzycki 1993, Angleri 2017 laut Bericht) |
| Mindestdaten für Steigerung | mindestens 2 Einheiten derselben Übung mit höchstens 14 Tagen Abstand, sonst Gewicht bestätigen | Praxis |
| Pausen (Tage seit der letzten Einheit dieser Übung) | bis 9 Tage normal; 10 bis 14: Steigerung einmal aussetzen; 15 bis 28: keine Steigerung, **minus 5 %**; 29 bis 56: **minus 10 %**; 57 bis 84: **minus 15 %**; über 84: **minus 20 %** und Hinweis auf einen leichten Einstiegssatz | Richtung belegt (Bosquet 2013, Grgic 2022, Coleman 2024), genaue Prozentwerte und Tage sind Praxis |
| Nähe zum Muskelversagen (RIR) | wird **nicht** erfasst und nicht verwendet | spart Eingabeaufwand, optional später |

### Rechenablauf

1. Letzte Einheiten der Übung holen, Aufwärmsätze entfernen (Markierung, sonst unter 65 %).
2. Pause seit der letzten Einheit prüfen: Sperre oder Abschlag aus der Tabelle.
3. Arbeitsgewicht bestimmen und nur Sätze mit diesem Gewicht bewerten.
4. Entscheiden: **Gewicht erhöhen**, **Wiederholungen steigern** (pro Satz plus eine, höchstens Obergrenze), **Gewicht halten** oder **Gewicht senken**.
5. Ergebnis mit Grund zurückgeben. Ohne Daten gibt es keine Empfehlung, sondern einen Hinweis.

### Auswirkung auf das Datenmodell und den Aufwand

- Migration V4: Spalte `is_warmup` am Satz (Standard `false`), Tabelle `exercise_goal` (Nutzer, Übung, `reps_min`, `reps_max`, Regel 1 ≤ min < max ≤ 30).
- Oberfläche: Kontrollkästchen „Aufwärmsatz", Bereichs-Editor mit Voreinstellungen („Ändern" leert die Felder, „Zurücksetzen" stellt den Standard wieder her).

### Testfälle (etwa 30)

Grenzen genau bei der unteren und oberen Grenze, gemischte Sätze, ein einzelner Satz, keine Daten, Gewicht 0 (Körpergewicht), Pyramide, Top-Set mit Back-off-Sätzen, Drop-Sätze, Aufwärmsätze markiert und unmarkiert (65-%-Grenze), zweimal in Folge verfehlt, nur ein Tag Abstand, 14 und 15 Tage Abstand, jede Pausenstufe, Rundung auf 1,25 kg, jede Kategorie (2,5 % und 5 %), geänderte Konfiguration, Zugriff nur auf eigene Daten.

### Quellen für die README (Existenz geprüft)

ACSM 2009 (PMID 19204579) · Schoenfeld 2017 (28834797) · Schoenfeld 2021 (33671664) · Lopez 2021 (33433148) · Plotkin 2022 (36199287) · Bosquet 2013 (23347054) · Grgic 2022 (36360927) · Coleman 2024 (38274324) · Bell 2023 (37730925) · Sødal 2023 (37523092) · Robinson 2024 (38970765).

## 14. D2-Befund: UI-Bibliothek (Stand 15.12.2026)

Gemessen in einer Wegwerf-Kopie von `main` (Vue 3.5, Vue Router 5, Vite 8, TypeScript 6, Vitest 4). Testseite mit Suchfeld, Auswahl, Tabelle, Dialog und Karte. Basis ohne Bibliothek: 38 kB JavaScript (gzip), 27 Tests.

| Kandidat | Version, Lizenz, Pflege | Auslieferung (gzip) | Tests | Einschätzung |
|---|---|---|---|---|
| **Vuetify 4** | 4.4.0, MIT, zuletzt 08.12., rund 1,5 Mio. Downloads pro Woche | 146 kB JS plus 46 kB CSS | 28 grün mit **einer** Konfigurationszeile (`server.deps.inline`) | Empfehlung. Raster, Navigation, Tabellen, Dialoge, Handy-Ansicht fertig, Material-Optik |
| **Element Plus** | 2.14.9, MIT, zuletzt 27.11., rund 0,9 Mio. pro Woche | 165 kB JS plus 16 kB CSS | 28 grün mit Konfigurationszeile **und** Warten auf das Rendern der Tabelle | Alternative, eher Desktop-Optik |
| PrimeVue 5 | 5.0.6, **kommerzielle Lizenz**, Community-Lizenz (Studierende kostenlos) braucht **Lizenzschlüssel**, sonst kann ein Lizenzhinweis erscheinen | nicht gemessen | nicht getestet | nicht empfohlen: Schlüssel und sichtbarer Hinweis in Demo und Screenshots |
| PrimeVue 4 | 4.5.5, MIT, letzte freie Version vom 08.04., keine Updates mehr | nicht gemessen | nicht getestet | möglich, aber nicht mehr gepflegt |
| Naive UI | 2.45.3, MIT, zuletzt 27.08. | nicht gemessen | nicht getestet | weniger aktiv gepflegt |
| Eigenes CSS mit Reka UI (Tailwind 4) | MIT, aktiv | nicht gemessen | nicht getestet | maximale Kontrolle, aber deutlich mehr Zeit |

Alle Prüfungen mit Lint und `npm audit` (Auslieferung) ohne Meldung. Die Größen sind für einen kleinen Spike gemessen und wachsen mit jeder zusätzlichen Komponente nur leicht. Auf Render ist das unkritisch.

**Für die Note:** Der Prof bewertet „gibt es CSS, sieht alles vernünftig aus". Mit einer Bibliothek bleibt eigenes CSS wichtig: Farben als Design-Variablen, eigenes Layout, eigene Dashboard-Seite. So ist die eigene Arbeit sichtbar.

## 15. D3: KI-Anbieter (entfallen)

Am 16.12. entschieden: Die App bekommt keine KI-Funktion. Anlass: Die [Gemini-API-Bedingungen](https://aistudio.google.com/docs/terms) (Stand 23.03.2026) verlangen die bezahlte Stufe, wenn die App Nutzern in der EU angeboten wird.

## 16. D4 und Trainingspläne (entschieden am 15.12.2026)

### D4: Zugang für den Prüfer

**Befund:** Die Okta-Anmeldeseite zeigt `registrationEnabledForSignInWidget: false`. Die Selbstregistrierung ist derzeit **aus**. Ohne sie kann der Prüfer weder UC1 (Registrieren) noch sonst etwas selbst ausprobieren. Die Moodle-Aufgabe verlangt „selbsterklärend benutzbar".

**Entscheidung:** Selbstregistrierung einschalten und ein Demo-Konto als Notlösung anlegen. Neue Konten bleiben leer, es gibt keinen Knopf für Beispieldaten. Leere Listen bekommen einen klaren Hinweis und einen Knopf zum Anlegen.

| Schritt | Wer | Hinweis |
|---|---|---|
| Felix als Okta-Admin hinzufügen | Justin | Verhindert, dass alles an einer Person hängt |
| Selbstregistrierung einschalten (Profile Enrollment, Registrierung erlauben), neue Nutzer der App zuweisen | Justin oder Felix | Bezeichnungen im Okta-Admin können abweichen. Ob der kostenlose Plan das erlaubt und wie viele aktive Nutzer er zulässt, ist **nicht geprüft** (Justin nannte 10) |
| Registrierung einmal komplett testen: neues Konto, Anmeldung, leere App, Training anlegen | Felix | im Browser, mit neuer E-Mail-Adresse |
| Demo-Konto anlegen | Justin | Passwort **nur in der E-Mail an den Prüfer**, nie in README oder GitHub (Minuspunkt) |
| README: Abschnitt „Registrieren und Anmelden" | beide | |
| Nach der Abgabe: Selbstregistrierung wieder ausschalten, falls nötig | Justin | optional |

### UC9: Trainingspläne

**Zweck:** Nutzer legen Pläne an („Oberkörper A") und starten ein Training daraus. Beim Start sind die Übungen mit der Satzanzahl vorbereitet, und die **empfohlenen Gewichte aus UC7 sind schon eingetragen**. So wird die Empfehlung im Alltag sichtbar und die App schließt den Kreis aus der ursprünglichen Idee.

| Stufe | Inhalt | Aufwand | Wann |
|---|---|---|---|
| 1 | „Als Plan speichern" aus einem bestehenden Training, Pläne ansehen, umbenennen, löschen, „Training starten" | klein | Phase 2 |
| 2 | Plan-Editor: Übungen aus dem Katalog wählen, Reihenfolge ändern, Satzanzahl pro Übung | mittel | Phase 2 und 3, nur wenn UC6 und UC7 im Zeitplan sind |
| 3 | Mehrere Trainingstage | hoch | nicht geplant (optional vor dem Freeze) |

**Datenmodell (Migration V5):** Tabelle `training_plan` (Nutzer, Name) und `plan_item` (Plan, Übung, Position, Satzanzahl). Der Wiederholungsbereich bleibt pro Übung (`exercise_goal`, siehe D1) und wird nicht pro Plan gespeichert. Grenzen: höchstens 50 Pläne pro Nutzer, 30 Übungen pro Plan, Namen bis 100 Zeichen.

**Route:** `GET /plans/{id}/start` liefert einen Entwurf (Übung, Satzanzahl, empfohlenes Gewicht, Ziel-Wiederholungen). Gespeichert wird als normales Training über die vorhandene Route `POST /workouts`, dafür ist keine zweite Speicherlogik nötig.

**Tests:** Zugriff nur auf eigene Pläne (fremde Pläne ergeben 404), Grenzen, Validierung, Entwurf mit und ohne Verlauf (ohne Daten kein Gewicht, nur Satzanzahl), Löschen einer Übung, die in einem Plan steckt (Konflikt statt stiller Datenverlust).

**Oberfläche:** Seite „Pläne" (Vuetify-Liste und Dialog), Knopf „Training starten" öffnet das vorbereitete Trainingsformular.

**Abhängigkeiten:** UC7 (Empfehlung) für die Gewichte, Design-Fundament (Phase 1) für die Seiten. Aufgabenverteilung (D5): ein vertikaler Schnitt für eine Person, getrennt von der Formel.
