# Stand am 17.12.2026

## Fertig und live

Schritte 1, 1b, 7 bis 10 und 12 bis 20: Design, Navigation, Übungsseite, Formular, Trainingsliste, Migration V4 und die Empfehlung.

## Im Pull Request, noch nicht gemergt

- Schritte 21 bis 32: Auswertungen, Wochenziel, Fortschrittsseite, Startseite, Trainingspläne (Migration V5), Live-Modus
- Schritte 38 bis 40: eigene Daten löschen, Einstellungen, Zustände und Handyansicht
- Schritte 43 und 44: Fehlerbehandlung, README
- Schritt 6: Variablenliste im README

**Noch nicht geprüft:** die neuen Funktionen mit echter Anmeldung und am echten Handy.

## Reihenfolge beim Mergen

Erst Backend, dann Frontend. Direkt danach die Anmeldung testen (neue Content-Security-Policy im Frontend).

## Offen

- Justin: Schritte 3 (Okta-Selbstregistrierung und Demo-Konto), 10b (angemeldet bleiben), 10c (App-Sperre, Idee)
- Nach dem Deployen: Schritte 2 (Browser-Test), 5 (Anmeldung mit Policy, alte Branches), 11 und 41 (Lighthouse, Tastatur), 42 (CI auf `main`)
- Schritt 4: `main` ist geschützt, offen ist die Render-Einstellung „After CI Checks Pass"
- Ab Schritt 33: siehe Arbeitsplan (Datenbank am 29.12. erneuern, Testprotokoll, Demo, Abgabe)
