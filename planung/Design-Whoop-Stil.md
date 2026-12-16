# Design-Leitfaden: Stil „Whoop-inspiriert"

Stand: 15.12.2026 · ersetzt die Farb- und Typografie-Entscheidungen in Teil B der `Spezifikation-Fitness-Tracker.md` (B2, B3, Teile von B7). Entscheidung Felix: Farben und Design wie Whoop, Standard dunkel, dazu Hell-Modus, mobile-first.

## 1. Quellen und Verlässlichkeit

| Quelle | Was sie liefert | Verlässlichkeit |
|---|---|---|
| [WHOOP Brand & Design Guidelines (PDF, developer.whoop.com)](https://developer.whoop.com/assets/files/WHOOP%20-%20Brand%20&%20Design%20Guidelines-bdea3554e94b4ea09e68695b1e8dc8e7.pdf) | Recovery-Grün/Gelb/Rot, Schlaf-Blau, Recovery-Blau, Schwarz, Hintergrundverlauf | **offiziell**, gilt für Partner-Apps |
| [925 Studios: WHOOP Design Breakdown](https://www.925studios.co/blog/whoop-design-breakdown) | Informationsaufbau, Prinzipien der App | Agentur-Analyse, keine Hex-Werte |
| [webdesignhot: Whoop-Tokens](https://www.webdesignhot.com/design.md/whoop/) | Schrift, Abstände, Radien, Animationszeiten, Limette | **Dritt-Interpretation der Webseite, nicht der App**, nicht geprüft |

Folge: Die vier Signalfarben stammen aus der offiziellen Richtlinie, alles andere (Limette, Schrift, Radien, Zeiten) ist **Anlehnung**, kein Nachbau. Wir übernehmen keinen Namen, kein Logo und keine Bilder von Whoop.

## 2. Was den Whoop-Stil ausmacht (Analyse)

1. **Reines Schwarz als Bühne**, Karten nur minimal heller. Tiefe entsteht durch Helligkeitsstufen und feine Linien, kaum durch Schatten.
2. **Eine Markenfarbe (Limette) für Handlungen**, getrennt von den **Signalfarben**, die nur Bedeutung tragen: Grün gut, Gelb mittel, Rot schlecht. Farbe wird nie als Dekoration benutzt.
3. **Ein Wert = eine große Zahl.** Der wichtigste Wert steht riesig in einem Ring oder Bogen (Recovery-Ring, Strain-Bogen), die Beschriftung klein darunter.
4. **Kleine, fette Großbuchstaben-Beschriftungen** mit weitem Buchstabenabstand („RECOVERY", „STRAIN", „HRV") über oder unter den Zahlen. Zahlen mit gleich breiten Ziffern.
5. **Drei Informationsstufen:** Übersicht (Kacheln) → Verlauf (Trend) → Detail (tiefe Diagramme). Jede Stufe eigene Ansicht, keine Ziehharmonikas.
6. **Kacheln statt Listen** auf der Übersicht, wenig Text, viel Raum.
7. **Coaching im Datenbild**, nicht in einem eigenen Reiter: Empfehlung steht direkt bei der Zahl. Kritik an Whoop: Coaching-Text wirkt roboterhaft; unsere Texte sind kurz, konkret und nennen den Grund.
8. **Sachlicher, direkter Ton**, Du-Form, Verben als Knopfbeschriftung, keine Ausrufezeichen.

## 3. Farben

Dunkel ist der Standard. Alle Farbwerte stehen in `src/theme/palette.ts` (Quelle für Vuetify), `src/styles/tokens.css` gibt ihnen die Variablennamen. Maßgeblich für die Werte ist der Code, die Kontraste prüft `src/theme/__tests__/palette.spec.ts`.

### 3.1 Dunkel

| Variable | Wert | Herkunft | Verwendung |
|---|---|---|---|
| `--bg` | #000000 | Whoop | Seite |
| `--surface` | #0A0A0A | angelehnt | Karten |
| `--surface-2` | #141414 | angelehnt | Kacheln, Eingabefelder, erhöht |
| `--surface-3` | #1F1F1F | angelehnt | Menüs, Dialoge |
| `--border` | #1F1F1F | angelehnt | Linien |
| `--border-strong` | #2E2E2E / Eingabe #3D3D3D | angelehnt | Hover, Eingabe |
| `--text` | #FFFFFF | angelehnt | Haupttext |
| `--text-muted` | #B5B5B5 | angelehnt | Nebentext |
| `--text-soft` | #8A8A8A | angelehnt | Beschriftungen (nur große/fette Schrift!) |
| `--brand` | #A0D10B | angelehnt (Webseite) | Hauptknöpfe, Fokus (nur dunkel), aktive Navigation |
| `--brand-hover` / `--brand-press` | #88B609 / #739707 | angelehnt | Zustände |
| `--on-brand` | #000000 | – | Text auf Limette |
| `--good` (Erhöhen, Erfolg) | **#16EC06** | **Whoop offiziell** | Recovery hoch |
| `--mid` (Halten, Hinweis) | **#FFDE00** | **Whoop offiziell** | Recovery mittel |
| `--bad` (Senken, Fehler, Löschen) | **#FF0026** | **Whoop offiziell** | Recovery niedrig |
| `--data-strain` | #0093E7 | angelehnt | Belastung (Volumen) |
| `--data-neutral` | **#67AEE6** | **Whoop offiziell** (Recovery-Blau, ohne Wertung) | neutrale Werte |
| `--data-sleep` | **#7BA1BB** | **Whoop offiziell** (Schlaf) | dritte Datenreihe |
| `--bg-gradient` | #283339 → #101518 | **Whoop offiziell** | optional für Kopfbereiche |

### 3.2 Hell (Zusatz-Modus, eigene Ableitung)

Whoop ist nur dunkel. Der Hell-Modus ist unsere Eigenleistung nach denselben Regeln.

| Variable | Wert | Verwendung |
|---|---|---|
| `--bg` / `--surface` / `--surface-2` | #F4F5F2 / #FFFFFF / #ECEEE8 | Flächen |
| `--border` | #D9DCD2 | Linien |
| `--text` / `--text-muted` | #0A0A0A / #4A4D45 | Text |
| `--brand` | #A0D10B (Fläche, Text darauf schwarz) | Knöpfe |
| `--brand-text` | #476005 | Limette als Schrift oder Link auf Weiß |
| `--good` / `--mid` / `--bad` | #0B7A03 / #8A6D00 / #D00020 | Schrift und Symbole (die Neonwerte sind auf Weiß zu hell) |
| `--data-strain` / `--data-neutral` / `--data-sleep` | #0072B5 / #2F7FBF / #5A7F99 | Diagramme |

### 3.3 Regeln

- **Signalfarben tragen nur Bedeutung** (Empfehlung, Fehler, Erfolg). Sie werden nie als Knopf-, Link- oder Dekofarbe benutzt. Hauptknöpfe sind Limette.
- Status immer zusätzlich als Symbol oder Text (▲ Erhöhen, ● Halten, ▼ Senken), nicht nur Farbe.
- Kontrast wird gemessen (Text ≥ 4,5:1, große Schrift und Bedienelemente ≥ 3:1) und im Testprotokoll festgehalten. Bekannte Schwachstelle: `--text-soft` nur für große oder fette Beschriftungen verwenden. Rotes Löschen-Symbol auf `--surface` prüfen.

## 4. Typografie

| Element | Vorgabe |
|---|---|
| Schrift | **Inter** (SIL Open Font License, frei), selbst gehostet über das Paket `@fontsource-variable/inter` (kein Google-Abruf, Datenschutz). Rückfall: `system-ui`. |
| Ziffern | `font-variant-numeric: tabular-nums` überall bei Zahlen |
| Großzahl (Ring, Kennzahl) | 64–96 px, Gewicht 800, enger Abstand (−0,03 em); am Handy 56–72 px |
| Seitentitel | 28 px (Handy) / 36 px, Gewicht 800, **Großbuchstaben** |
| Abschnitt | 20 px, Gewicht 700 |
| Fließtext | 16 px, Gewicht 400; Nebentext 14 px |
| Beschriftung („Label") | 11–12 px, Gewicht 700, **Großbuchstaben**, Abstand +0,12 em |
| Knöpfe | 14 px, Gewicht 700, Großbuchstaben, Abstand +0,08 em |

Hinweis: 11 px ist am Handy knapp. Lesbarkeit wird mit Handy getestet; Mindestgröße bleibt 11 px nur für reine Beschriftungen über großen Zahlen.

## 5. Form, Abstand, Bewegung

- Raster 4 px (4, 8, 12, 16, 24, 32, 48). Handy-Rand 16 px, Inhalt am Laptop höchstens 1100 px breit.
- Karten **Radius 8**, Knöpfe und Felder ebenfalls 8 (gleiche Ecke). Ringe und Avatare rund. Linien 1 px statt Schatten. Hover: Rand wird `--border-strong`, auf Karten ein dezentes Limetten-Leuchten (`0 0 24px rgba(160,209,11,.25)`), nur bei Zeigergeräten.
- Knöpfe: Hauptknopf Limette mit schwarzer Schrift, 48 px hoch; zweiter Knopf transparent mit 2 px weißem Rand; dritter Text in Limette. Löschen: roter Text/Rand, nie Hauptknopf.
- Felder 48 px hoch, 1 px `--border-strong`, Fokus 2 px: dunkel Limette (`--brand`), hell `--brand-text` (#476005; Limette hätte auf Weiß nur 1,8:1).
- Bewegung: 150 ms Hover und Druck, 240 ms Karten und Dialoge, **1,2–1,5 s Ring- und Bogenfüllung** mit hochzählender Zahl, Verlaufslinien zeichnen sich in 1,2 s. Bei „Bewegung reduzieren" sofort statt animiert.

## 6. Bausteine mit Whoop-Charakter

| Baustein | Aussehen | Wo |
|---|---|---|
| **Ring** (`RingGauge`) | SVG-Ring 240 px (Handy 200), Strich 14 px, Spur `--border`, Füllung in Signalfarbe, Zahl groß in der Mitte, Label darunter | Fortschritt: **Wochenziel** (Trainings dieser Woche von Ziel) und **Empfehlungs-Sicherheit** nicht; siehe 6.1 |
| **Bogen** (`ArcGauge`) | 180°-Halbkreis in `--data-strain`, Skala 0 bis Ziel | Wochenvolumen im Vergleich zum Schnitt der letzten 4 Wochen |
| **Kennzahl-Kachel** (`StatCard`) | `--surface-2`, Label oben (Großbuchstaben), Zahl 32 px fett, darunter Vergleich „+4 % zu deinem 4-Wochen-Schnitt" mit ▲/▼, Mini-Verlauf 24 px | Übersicht |
| **Empfehlungs-Karte** | linker Randstreifen in `--good`/`--mid`/`--bad`, Großzahl = empfohlenes Gewicht, Label „NÄCHSTES MAL", Grund in einem Satz | Training, Fortschritt, Plan-Start |
| **Trainingskarte** | Datum als Label, Übungen mit Sätzen als Tabelle mit gleichbreiten Ziffern, Volumen rechts | Trainingsliste |
| **Satz-Zeile** | große Zahlenfelder, ± Knöpfe, Aufwärm-Schalter | Formular, Live-Modus |

### 6.1 Was die Ringe bei uns zeigen (keine erfundenen Medizinwerte)

Whoops Recovery-Zahl beruht auf Messdaten (HRV, Puls), die wir nicht haben. Wir erfinden keinen „Score". Ringe zeigen nur Dinge, die wir wirklich berechnen:
- **Wochenziel-Ring:** Trainings dieser Woche / selbst gesetztes Ziel (Einstellung 1–7, Standard 3). Farbe `--brand`, voll = Limette.
- **Bogen Wochenvolumen:** diese Woche gegen den Schnitt der letzten 4 Wochen (Skala 0 bis 150 %), Farbe `--data-strain`.
- **Empfehlungsfarbe** nur als Signal an der Karte (Grün erhöhen, Gelb halten, Rot senken), nicht als Medizin-Score.

Neues Feld „Wochenziel" (Trainings pro Woche) braucht ein Datenfeld im Nutzerprofil (Migration V4, Spalte `weekly_goal`, 1–7, Standard 3) und eine Zeile in den Einstellungen.

## 7. Seitenaufbau im Whoop-Stil

**Training (`/`):** oben Wochenziel-Ring und Bogen nebeneinander (Handy untereinander), darunter 2×2 Kennzahl-Kacheln (Trainings, Volumen, Sätze, bestes 1RM der Woche), darunter die Trainingskarten. Hauptknopf „TRAINING STARTEN" fix am unteren Rand (Handy).
**Fortschritt (`/progress`):** Stufe 1 Kacheln, Stufe 2 Trend-Diagramme beim Antippen einer Kachel, Stufe 3 Verlaufstabelle und Empfehlung. Zurück per Pfeil.
**Live-Modus:** schwarz, eine Großzahl (Gewicht), darunter Wiederholungen, Pausentimer als Ring um die Zahl.
**Pläne, Übungen:** schlichte Kartenlisten, gleiche Bausteine.
**Anmeldung:** schwarz, Wortmarke (eigener Name, Text in Inter 800, Großbuchstaben), ein Limetten-Knopf.

## 8. Diagramme

- **Chart.js** (`vue-chartjs`), Hintergrund transparent, Gitterlinien `--border`, Achsentext `--text-muted`.
- Volumen pro Woche: Balken `--data-strain`; 1RM-Verlauf: Linie `--brand` mit letztem Punkt hervorgehoben; Trainings pro Woche: Balken `--data-sleep`; Wochenziel als gestrichelte Linie.
- Tooltip: `--surface-3`, Datum als Label, Wert in Großzahl.
- Immer Textalternative (Tabelle) und Leer-Zustand.

## 9. Tonfall der Texte (Deutsch)

Du-Form, kurz, sachlich, Zahl vor Erklärung. Knöpfe als Verb in Großbuchstaben (TRAINING STARTEN, SPEICHERN, LÖSCHEN). Keine Ausrufezeichen, kein „Oops". Fehler konkret („Das Gewicht darf höchstens 1000 kg sein."). Erfolg nennt den Wert („Training gespeichert: 12 Sätze, 4.320 kg Volumen"). Empfehlungsgrund: „Beide letzten Einheiten alle Sätze bei 12 Wiederholungen. Plus 2,5 %."

## 10. Abnahme

- [ ] Schwarz als Standard, Hell-Modus nach denselben Regeln, Wahl wird gemerkt.
- [ ] Signalfarben nur für Bedeutung, nirgends als Dekoration; Status zusätzlich mit Symbol.
- [ ] Ring und Bogen mit echten Werten, Animation abschaltbar.
- [ ] Inter lokal eingebunden (keine Anfrage an fremde Server, im Netzwerk-Tab geprüft).
- [ ] Kontraste gemessen, Lighthouse Barrierefreiheit ≥ 95.
- [ ] Handy 375 px, Tablet 768 px, Laptop 1280 px ohne waagerechtes Scrollen.
- [ ] Keine Whoop-Marke, kein Logo, keine Bilder.
