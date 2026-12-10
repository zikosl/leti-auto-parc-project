-- Base de données du parc automobile (MySQL)
-- Ne crée les tables que si elles n'existent pas déjà.
CREATE DATABASE IF NOT EXISTS parc_automobile CHARACTER SET utf8mb4;
USE parc_automobile;

CREATE TABLE IF NOT EXISTS Marque (
    id   INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nom  VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS Modele (
    id        INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    marque_id INT NOT NULL,
    nom       VARCHAR(50) NOT NULL,
    UNIQUE KEY uq_modele_marque_nom (marque_id, nom),
    UNIQUE KEY uq_modele_marque_id (marque_id, id),
    CONSTRAINT fk_modele_marque FOREIGN KEY (marque_id) REFERENCES Marque(id)
);

CREATE TABLE IF NOT EXISTS Vehicule (
    Immatriculation VARCHAR(20)  NOT NULL PRIMARY KEY,
    marque_id       INT          NULL,
    modele_id       INT          NULL,
    Disponible      BOOLEAN      NOT NULL DEFAULT TRUE,
    date_assurance  DATE         NULL,
    date_controle   DATE         NULL,
    CONSTRAINT fk_vehicule_marque FOREIGN KEY (marque_id) REFERENCES Marque(id),
    CONSTRAINT fk_vehicule_modele FOREIGN KEY (modele_id) REFERENCES Modele(id),
    CONSTRAINT fk_vehicule_modele_marque FOREIGN KEY (marque_id, modele_id)
        REFERENCES Modele(marque_id, id)
);

-- ON DELETE CASCADE : supprimer un véhicule supprime aussi sa ligne dans Voiture / Camion
CREATE TABLE IF NOT EXISTS Voiture (
    Immatriculation VARCHAR(20) NOT NULL PRIMARY KEY,
    nombre_places   INT         NOT NULL,
    FOREIGN KEY (Immatriculation) REFERENCES Vehicule(Immatriculation) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Camion (
    Immatriculation     VARCHAR(20)   NOT NULL PRIMARY KEY,
    capacite_chargement DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (Immatriculation) REFERENCES Vehicule(Immatriculation) ON DELETE CASCADE
);
