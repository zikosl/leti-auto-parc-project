package glaaplication;

import donnees.ConnexionBD;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import presentation.EcranDemarrage;
import presentation.FenetreConnexion;

public class parcAutomobile {

    public static void main(String[] args) {
        // Look and feel neutre (doit être défini avant de créer les fenêtres)
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // on garde l'apparence par défaut
        }

        // Test de la base de données pendant les écrans de démarrage (null = OK, sinon le message d'erreur)
        CompletableFuture<String> testBD = CompletableFuture.supplyAsync(() -> {
            try (Connection c = ConnexionBD.getConnexion()) {
                System.out.println("Connexion reussie");
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
                return e.getMessage();
            }
        });

        // 1) logo  ->  2) "Bienvenue"  ->  3) fenêtre de mot de passe
        SwingUtilities.invokeLater(() -> new EcranDemarrage(EcranDemarrage.LOGO, () ->
                new EcranDemarrage(EcranDemarrage.ACCUEIL, () -> {
                    String erreur = testBD.isDone() ? testBD.join() : null;
                    if (erreur != null) {
                        JOptionPane.showMessageDialog(null,
                                "Impossible de se connecter à la base de données.\n" + erreur,
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                        System.exit(0);
                    }
                    new FenetreConnexion().setVisible(true);
                }).demarrer()
        ).demarrer());
    }
}
