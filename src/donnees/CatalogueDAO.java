package donnees;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CatalogueDAO {

    public List<String> listerMarques() throws SQLException {
        List<String> result = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement("SELECT nom FROM Marque ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(rs.getString(1));
        }
        return result;
    }

    public List<String> listerModeles(String marque) throws SQLException {
        List<String> result = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT mo.nom FROM Modele mo JOIN Marque ma ON ma.id=mo.marque_id "
                     + "WHERE ma.nom=? ORDER BY mo.nom")) {
            ps.setString(1, marque);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(rs.getString(1));
            }
        }
        return result;
    }

    public void ajouterMarque(String nom) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement("INSERT INTO Marque(nom) VALUES(?)")) {
            ps.setString(1, nom.trim());
            ps.executeUpdate();
        }
    }

    public void renommerMarque(String ancien, String nouveau) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement("UPDATE Marque SET nom=? WHERE nom=?")) {
            ps.setString(1, nouveau.trim());
            ps.setString(2, ancien);
            if (ps.executeUpdate() == 0) throw new SQLException("Marque introuvable.");
        }
    }

    public void ajouterModele(String marque, String nom) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO Modele(marque_id,nom) SELECT id,? FROM Marque WHERE nom=?")) {
            ps.setString(1, nom.trim());
            ps.setString(2, marque);
            if (ps.executeUpdate() == 0) throw new SQLException("Marque introuvable.");
        }
    }

    public void renommerModele(String marque, String ancien, String nouveau) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE Modele mo JOIN Marque ma ON ma.id=mo.marque_id SET mo.nom=? WHERE ma.nom=? AND mo.nom=?")) {
            ps.setString(1, nouveau.trim());
            ps.setString(2, marque);
            ps.setString(3, ancien);
            if (ps.executeUpdate() == 0) throw new SQLException("Modèle introuvable.");
        }
    }

    public void supprimerMarque(String nom) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM Modele WHERE marque_id=(SELECT id FROM Marque WHERE nom=?)")) {
                    ps.setString(1, nom);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM Marque WHERE nom=?")) {
                    ps.setString(1, nom);
                    if (ps.executeUpdate() == 0) throw new SQLException("Marque introuvable.");
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void supprimerModele(String marque, String nom) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE mo FROM Modele mo JOIN Marque ma ON ma.id=mo.marque_id "
                     + "WHERE ma.nom=? AND mo.nom=?")) {
            ps.setString(1, marque);
            ps.setString(2, nom);
            if (ps.executeUpdate() == 0) throw new SQLException("Modèle introuvable.");
        }
    }

    public int marqueId(Connection c, String nom) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM Marque WHERE nom=?")) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Choisissez une marque existante.");
                return rs.getInt(1);
            }
        }
    }

    public int modeleId(Connection c, int marqueId, String nom) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM Modele WHERE marque_id=? AND nom=?")) {
            ps.setInt(1, marqueId);
            ps.setString(2, nom);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Choisissez un modèle associé à cette marque.");
                return rs.getInt(1);
            }
        }
    }
}
