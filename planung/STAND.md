# Stand am 16.12.2026

## Fertig

| Schritt | Inhalt | Wo |
|---|---|---|
| 1, 1b | Termine geklärt, Milestone 4 abgegeben | |
| 7 | Vuetify, Variablen, Schrift | Frontend |
| 8 bis 10 | Navigation, einheitliche Zustände, `/health`, Fehlerformat, Login- und Trainingsseite | Frontend und Backend |
| 12 bis 14 | Übungsseite, Formular, Trainingsliste | Frontend |
| 15 | Migration V4 | Backend |
| 16 bis 18 | Rechenklasse, Empfehlungs-Route, Wiederholungsbereich | Backend |
| 19, 20 | Aufwärmsatz, Empfehlung im Formular, Bereichs-Editor | Frontend |

Automatische Tests sind grün. **Noch nicht geprüft:** die neuen Funktionen mit echter Anmeldung und echtem Backend.

## Reihenfolge beim Mergen

1. Backend: PR Migration V4, danach PR Empfehlung und PR Health/Fehlerformat. Jeder Merge auf `main` wird ausgeliefert, V4 ändert dabei die Live-Datenbank.
2. Warten, bis das Backend auf Render läuft.
3. Frontend: PR Design-Fundament, danach PR mit den Schritten 8 bis 20.

Beim Mergen normale Merge-Commits verwenden (kein Squash), sonst entstehen Konflikte in den aufbauenden PRs.

## Offen

- Schritt 2: Test auf `localhost`
- Schritte 3, 5, 6: Okta-Selbstregistrierung und Demo-Konto, Aufräumen, Variablenliste (Justin)
- Schritt 4: `main` in beiden Repos schützen (Felix)
- Schritt 10b und 10c: angemeldet bleiben, App-Sperre am Handy (Idee)
- Schritt 11: Lighthouse-Messung
- Schritt 21 und ab Etappe 4: siehe Arbeitsplan
