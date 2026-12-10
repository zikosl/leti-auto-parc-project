package metier;

import donnees.VehiculeDAO;
import donnees.CatalogueDAO;
import java.sql.SQLException;
import java.util.List;

public class VehiculeService {

    private final VehiculeDAO dao = new VehiculeDAO();
    private final CatalogueDAO catalogue = new CatalogueDAO();

    public List<String> listerMarques() throws SQLException { return catalogue.listerMarques(); }
    public List<String> listerModeles(String marque) throws SQLException { return catalogue.listerModeles(marque); }
    public void ajouterMarque(String nom) throws SQLException { catalogue.ajouterMarque(verifierNomCatalogue(nom, "marque")); }
    public void renommerMarque(String ancien, String nouveau) throws SQLException { catalogue.renommerMarque(ancien, verifierNomCatalogue(nouveau, "marque")); }
    public void ajouterModele(String marque, String nom) throws SQLException {
        if (marque == null || marque.trim().isEmpty()) throw new IllegalArgumentException("Choisissez une marque.");
        catalogue.ajouterModele(marque, verifierNomCatalogue(nom, "modèle"));
    }
    public void supprimerMarque(String nom) throws SQLException { catalogue.supprimerMarque(nom); }
    public void renommerModele(String marque, String ancien, String nouveau) throws SQLException {
        catalogue.renommerModele(marque, ancien, verifierNomCatalogue(nouveau, "modèle"));
    }
    public void supprimerModele(String marque, String nom) throws SQLException { catalogue.supprimerModele(marque, nom); }

    private String verifierNomCatalogue(String nom, String type) {
        if (nom == null || nom.trim().isEmpty()) throw new IllegalArgumentException("Le nom de " + type + " est obligatoire.");
        if (nom.trim().length() > 50) throw new IllegalArgumentException("Le nom ne peut pas dépasser 50 caractères.");
        return nom.trim();
    }

    private void verifier(Vehicule v) {
        if (v == null) {
            throw new IllegalArgumentException("Véhicule invalide.");
        }
        if (v.getImmatriculation() == null || v.getImmatriculation().trim().isEmpty()) {
            throw new IllegalArgumentException("L'immatriculation est obligatoire.");
        }
        if (!v.getImmatriculation().trim().matches("\\d{5} \\d{3} \\d{2}")) {
            throw new IllegalArgumentException(
                    "Immatriculation invalide.\nFormat attendu : 12345 118 06");
        }
        if (v.getImmatriculation().trim().replace(" ", "").matches("0+")) {
            throw new IllegalArgumentException("L'immatriculation ne peut pas être composée uniquement de zéros.");
        }
        boolean marqueAbsente = v.getMarque() == null || v.getMarque().trim().isEmpty();
        boolean modeleAbsent = v.getmodele() == null || v.getmodele().trim().isEmpty();
        if (v instanceof Camion && marqueAbsente) {
            throw new IllegalArgumentException("La marque est obligatoire pour un camion.");
        }
        if (marqueAbsente && !modeleAbsent) {
            throw new IllegalArgumentException("Choisissez une marque pour associer le modèle.");
        }
        if (!marqueAbsente && modeleAbsent) {
            throw new IllegalArgumentException("Le modèle est obligatoire lorsqu'une marque est choisie.");
        }
        if (v instanceof Voiture && ((Voiture) v).getnombrePlaces() <= 0) {
            throw new IllegalArgumentException("Le nombre de places doit être supérieur à 0.");
        }
        if (v instanceof Camion) {
            double cap = ((Camion) v).getcapaciteChargement();
            if (Double.isNaN(cap) || Double.isInfinite(cap) || cap <= 0) {
                throw new IllegalArgumentException("La capacité de chargement doit être supérieure à 0.");
            }
        }
    }

    public void ajouter(Vehicule v) throws SQLException {
        verifier(v);
        if (dao.rechercher(v.getImmatriculation()) != null) {
            throw new IllegalArgumentException("Cette immatriculation existe déjà.");
        }
        dao.ajouter(v);
    }

    public void modifier(Vehicule v) throws SQLException {
        verifier(v);
        if (dao.rechercher(v.getImmatriculation()) == null) {
            throw new IllegalArgumentException("Véhicule introuvable.");
        }
        dao.modifier(v);
    }

    public void supprimer(String immatriculation) throws SQLException {
        if (immatriculation == null || immatriculation.trim().isEmpty()) {
            throw new IllegalArgumentException("Sélectionnez un véhicule à supprimer.");
        }
        dao.supprimer(immatriculation);
    }

    public void supprimer(List<String> immatriculations) throws SQLException {
        if (immatriculations == null || immatriculations.isEmpty()) throw new IllegalArgumentException("Sélectionnez au moins un véhicule.");
        for (String immatriculation : immatriculations) {
            if (immatriculation == null || immatriculation.trim().isEmpty()) throw new IllegalArgumentException("La sélection contient une immatriculation invalide.");
        }
        dao.supprimer(immatriculations);
    }

    public List<Vehicule> lister() throws SQLException {
        return dao.lister();
    }

    public Vehicule rechercher(String immatriculation) throws SQLException {
        return dao.rechercher(immatriculation);
    }

    public List<Vehicule> rechercherParMotCle(String motCle) throws SQLException {
        return dao.rechercherParMotCle(motCle);
    }

    public List<Vehicule> listerVoitures() throws SQLException {
        return dao.listerVoitures();
    }

    public List<Vehicule> listerCamions() throws SQLException {
        return dao.listerCamions();
    }

    public List<Vehicule> listerParDisponibilite(boolean disponible) throws SQLException {
        return dao.listerParDisponibilite(disponible);
    }

    public int compterVoitures() throws SQLException {
        return dao.listerVoitures().size();
    }

    public int compterCamions() throws SQLException {
        return dao.listerCamions().size();
    }

    public int compterDisponibles() throws SQLException {
        return dao.listerParDisponibilite(true).size();
    }

    // Nombre de véhicules dont l'assurance ou le contrôle technique est proche ou dépassé
    public int compterAlertes() throws SQLException {
        int n = 0;
        for (Vehicule v : dao.lister()) {
            if (v.statutAlerte() != Vehicule.OK) {
                n++;
            }
        }
        return n;
    }
}
