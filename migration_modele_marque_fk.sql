-- Run ONCE on databases that already use marque_id / modele_id but do not yet
-- enforce that the selected model belongs to the selected make.
USE parc_automobile;

ALTER TABLE Modele
    ADD UNIQUE KEY uq_modele_marque_id (marque_id, id);

ALTER TABLE Vehicule
    ADD CONSTRAINT fk_vehicule_modele_marque
    FOREIGN KEY (marque_id, modele_id)
    REFERENCES Modele(marque_id, id);
