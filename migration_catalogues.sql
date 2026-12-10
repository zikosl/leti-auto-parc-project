-- Run ONCE on databases created with the old schema, before starting the new app.
-- This keeps existing vehicles and normalizes their make/model values into catalogs.
USE parc_automobile;

CREATE TABLE Marque (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE Modele (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    marque_id INT NOT NULL,
    nom VARCHAR(50) NOT NULL,
    UNIQUE KEY uq_modele_marque_nom (marque_id, nom),
    UNIQUE KEY uq_modele_marque_id (marque_id, id),
    CONSTRAINT fk_modele_marque FOREIGN KEY (marque_id) REFERENCES Marque(id)
);

INSERT INTO Marque (nom)
SELECT DISTINCT TRIM(Marque) FROM Vehicule WHERE TRIM(Marque) <> '';

INSERT INTO Modele (marque_id, nom)
SELECT DISTINCT m.id, TRIM(v.modele)
FROM Vehicule v JOIN Marque m ON m.nom = TRIM(v.Marque)
WHERE TRIM(v.modele) <> '';

ALTER TABLE Vehicule
    ADD COLUMN marque_id INT NULL,
    ADD COLUMN modele_id INT NULL;

UPDATE Vehicule v
JOIN Marque m ON m.nom = TRIM(v.Marque)
JOIN Modele mo ON mo.marque_id = m.id AND mo.nom = TRIM(v.modele)
SET v.marque_id = m.id, v.modele_id = mo.id;

ALTER TABLE Vehicule
    MODIFY marque_id INT NULL,
    MODIFY modele_id INT NULL,
    ADD CONSTRAINT fk_vehicule_marque FOREIGN KEY (marque_id) REFERENCES Marque(id),
    ADD CONSTRAINT fk_vehicule_modele FOREIGN KEY (modele_id) REFERENCES Modele(id),
    ADD CONSTRAINT fk_vehicule_modele_marque FOREIGN KEY (marque_id, modele_id) REFERENCES Modele(marque_id, id),
    DROP COLUMN Marque,
    DROP COLUMN modele;
