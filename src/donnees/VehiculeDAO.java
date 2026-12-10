package donnees;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import metier.Camion;
import metier.Vehicule;
import metier.Voiture;

public class VehiculeDAO {

    private final CatalogueDAO catalogue = new CatalogueDAO();

    private static final String SELECT_BASE =
            "SELECT v.Immatriculation, ma.nom AS Marque, mo.nom AS modele, v.Disponible, v.date_assurance, v.date_controle, "
            + "vo.nombre_places, ca.capacite_chargement "
            + "FROM Vehicule v "
            + "LEFT JOIN Marque ma ON ma.id=v.marque_id "
            + "LEFT JOIN Modele mo ON mo.id=v.modele_id "
            + "LEFT JOIN Voiture vo ON v.Immatriculation = vo.Immatriculation "
            + "LEFT JOIN Camion ca ON v.Immatriculation = ca.Immatriculation ";

    public void ajouter(Vehicule v) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Vehicule(Immatriculation, marque_id, modele_id, Disponible, date_assurance, date_controle) VALUES (?,?,?,?,?,?)")) {
                    ps.setString(1, v.getImmatriculation());
                    int marqueId = ecrireMarqueModele(c, ps, v, 2, 3);
                    ps.setBoolean(4, v.estDisponible());
                    ecrireDate(ps, 5, v.getDateAssurance());
                    ecrireDate(ps, 6, v.getDateControle());
                    ps.executeUpdate();
                }
                insererSpecifique(c, v);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void modifier(Vehicule v) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Vehicule SET marque_id = ?, modele_id = ?, Disponible = ?, date_assurance = ?, date_controle = ? WHERE Immatriculation = ?")) {
                    ecrireMarqueModele(c, ps, v, 1, 2);
                    ps.setBoolean(3, v.estDisponible());
                    ecrireDate(ps, 4, v.getDateAssurance());
                    ecrireDate(ps, 5, v.getDateControle());
                    ps.setString(6, v.getImmatriculation());
                    ps.executeUpdate();
                }
                if (v instanceof Voiture) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE Voiture SET nombre_places = ? WHERE Immatriculation = ?")) {
                        ps.setInt(1, ((Voiture) v).getnombrePlaces());
                        ps.setString(2, v.getImmatriculation());
                        ps.executeUpdate();
                    }
                } else if (v instanceof Camion) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE Camion SET capacite_chargement = ? WHERE Immatriculation = ?")) {
                        ps.setDouble(1, ((Camion) v).getcapaciteChargement());
                        ps.setString(2, v.getImmatriculation());
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private int ecrireMarqueModele(Connection c, PreparedStatement ps, Vehicule v,
            int indexMarque, int indexModele) throws SQLException {
        String marque = v.getMarque() == null ? "" : v.getMarque().trim();
        String modele = v.getmodele() == null ? "" : v.getmodele().trim();
        if (marque.isEmpty()) {
            ps.setNull(indexMarque, Types.INTEGER);
            ps.setNull(indexModele, Types.INTEGER);
            return 0;
        }
        int marqueId = catalogue.marqueId(c, marque);
        ps.setInt(indexMarque, marqueId);
        ps.setInt(indexModele, catalogue.modeleId(c, marqueId, modele));
        return marqueId;
    }

    public void supprimer(String immatriculation) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM Vehicule WHERE Immatriculation = ?")) {
            ps.setString(1, immatriculation);
            ps.executeUpdate();
        }
    }

    public void supprimer(List<String> immatriculations) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Vehicule WHERE Immatriculation=?")) {
            c.setAutoCommit(false);
            try {
                for (String immatriculation : immatriculations) {
                    ps.setString(1, immatriculation);
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public List<Vehicule> lister() throws SQLException {
        return executerRequete(SELECT_BASE + "ORDER BY v.Immatriculation", null);
    }

    public Vehicule rechercher(String immatriculation) throws SQLException {
        List<Vehicule> r = executerRequete(
                SELECT_BASE + "WHERE v.Immatriculation = ?", immatriculation);
        return r.isEmpty() ? null : r.get(0);
    }

    public List<Vehicule> rechercherParMotCle(String motCle) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE v.Immatriculation LIKE ? OR ma.nom LIKE ? OR mo.nom LIKE ? "
                + "ORDER BY v.Immatriculation";
        String m = "%" + motCle + "%";
        List<Vehicule> liste = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m);
            ps.setString(2, m);
            ps.setString(3, m);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vehicule v = construire(rs);
                    if (v != null) liste.add(v);
                }
            }
        }
        return liste;
    }

    public List<Vehicule> listerVoitures() throws SQLException {
        return executerRequete(SELECT_BASE + "WHERE vo.Immatriculation IS NOT NULL "
                + "ORDER BY v.Immatriculation", null);
    }

    public List<Vehicule> listerCamions() throws SQLException {
        return executerRequete(SELECT_BASE + "WHERE ca.Immatriculation IS NOT NULL "
                + "ORDER BY v.Immatriculation", null);
    }

    public List<Vehicule> listerParDisponibilite(boolean disponible) throws SQLException {
        List<Vehicule> liste = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_BASE + "WHERE v.Disponible = ? ORDER BY v.Immatriculation")) {
            ps.setBoolean(1, disponible);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vehicule v = construire(rs);
                    if (v != null) liste.add(v);
                }
            }
        }
        return liste;
    }

    private void insererSpecifique(Connection c, Vehicule v) throws SQLException {
        if (v instanceof Voiture) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO Voiture (Immatriculation, nombre_places) VALUES (?, ?)")) {
                ps.setString(1, v.getImmatriculation());
                ps.setInt(2, ((Voiture) v).getnombrePlaces());
                ps.executeUpdate();
            }
        } else if (v instanceof Camion) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO Camion (Immatriculation, capacite_chargement) VALUES (?, ?)")) {
                ps.setString(1, v.getImmatriculation());
                ps.setDouble(2, ((Camion) v).getcapaciteChargement());
                ps.executeUpdate();
            }
        }
    }

    private List<Vehicule> executerRequete(String sql, String param) throws SQLException {
        List<Vehicule> liste = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vehicule v = construire(rs);
                    if (v != null) liste.add(v);
                }
            }
        }
        return liste;
    }

    private void ecrireDate(PreparedStatement ps, int index, LocalDate date) throws SQLException {
        if (date == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, java.sql.Date.valueOf(date));
        }
    }

    private LocalDate lireDate(ResultSet rs, String colonne) throws SQLException {
        java.sql.Date d = rs.getDate(colonne);
        return d == null ? null : d.toLocalDate();
    }

    private Vehicule construire(ResultSet rs) throws SQLException {
        String immat = rs.getString("Immatriculation");
        String marque = rs.getString("Marque");
        String modele = rs.getString("modele");
        boolean dispo = rs.getBoolean("Disponible");
        // les dates sont lues avant nombre_places, car wasNull() se rapporte à la dernière colonne lue
        LocalDate assurance = lireDate(rs, "date_assurance");
        LocalDate controle = lireDate(rs, "date_controle");

        Vehicule v = null;
        int places = rs.getInt("nombre_places");
        if (!rs.wasNull()) {
            v = new Voiture(immat, marque, modele, dispo, places);
        } else {
            double capacite = rs.getDouble("capacite_chargement");
            if (!rs.wasNull()) {
                v = new Camion(immat, marque, modele, dispo, capacite);
            }
        }
        if (v != null) {
            v.setDateAssurance(assurance);
            v.setDateControle(controle);
        }
        return v;
    }
}
