-- Run ONCE on databases already migrated to marque_id / modele_id.
-- Cars may have neither a make nor a model; trucks still require both in the app.
USE parc_automobile;

ALTER TABLE Vehicule
    MODIFY marque_id INT NULL,
    MODIFY modele_id INT NULL;
