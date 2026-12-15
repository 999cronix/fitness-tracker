-- Eigene Uebungen: Der Name ist pro Nutzer eindeutig, ohne Ruecksicht auf Gross-/Kleinschreibung.
-- Die App prueft das schon; die Spalte name_key (Name in Kleinbuchstaben) sichert es auch bei gleichzeitigen
-- Anfragen in der Datenbank ab. Ein Index auf LOWER(name) waere kuerzer, geht aber in H2 (Tests) nicht.
ALTER TABLE exercise ADD COLUMN name_key VARCHAR(100);
UPDATE exercise SET name_key = LOWER(name);
ALTER TABLE exercise ALTER COLUMN name_key SET NOT NULL;
ALTER TABLE exercise DROP CONSTRAINT uk_exercise_owner_name;
ALTER TABLE exercise ADD CONSTRAINT uk_exercise_owner_name_key UNIQUE (owner_id, name_key);
