-- A EXECUTER UNE SEULE FOIS sur votre base existante (phpMyAdmin > onglet SQL, ou Workbench)
-- Ajoute les deux colonnes de dates d'échéance à la table Vehicule.
USE parc_automobile;

ALTER TABLE Vehicule ADD COLUMN date_assurance DATE NULL;
ALTER TABLE Vehicule ADD COLUMN date_controle  DATE NULL;

-- FACULTATIF : pour voir les couleurs tout de suite, décommentez ces lignes.
-- (remplacez l'immatriculation par une de vos véhicules)
-- UPDATE Vehicule SET date_assurance = CURDATE() + INTERVAL 10 DAY,
--                     date_controle  = CURDATE() - INTERVAL 5 DAY
--  WHERE Immatriculation = '12345 118 06';
