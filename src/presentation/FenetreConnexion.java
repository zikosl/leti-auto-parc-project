package presentation;

import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FenetreConnexion extends JFrame {

    private static final int ESSAIS_MAX = 3;

    private static int essais = 0;

    private final JPasswordField txtMdp = new JPasswordField();
    private final JLabel lblMessage = new JLabel(" ");
    private final char echoParDefaut = txtMdp.getEchoChar();
    private final Timer animation;

    public FenetreConnexion() {
        super("Connexion - Gestion du parc automobile");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Fond panorama animé, avec la carte de connexion au centre
        FondPanorama fond = new FondPanorama();
        fond.setLayout(new GridBagLayout());
        fond.add(creerCarte());
        setContentPane(fond);

        // Même taille que la fenêtre principale
        setSize(1200, 760);
        setMinimumSize(new Dimension(1100, 740));
        setLocationRelativeTo(null);

        animation = new Timer(33, e -> fond.repaint());
        animation.start();
        SwingUtilities.invokeLater(txtMdp::requestFocusInWindow);
    }

    @Override
    public void dispose() {
        animation.stop();
        super.dispose();
    }

    private JPanel creerCarte() {
        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(Theme.CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDURE),
                new EmptyBorder(30, 40, 26, 40)));
        carte.setPreferredSize(new Dimension(430, 520));

        // Logo du logiciel
        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Panorama.logo(g2, getWidth() / 2, getHeight() / 2, 0.55, 0, 1f);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(130, 130));
        logo.setMaximumSize(new Dimension(130, 130));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titre = new JLabel("Gestion du parc automobile");
        titre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titre.setForeground(Theme.TITRE);
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sousTitre = new JLabel("Entrez votre mot de passe");
        sousTitre.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sousTitre.setForeground(Theme.TEXTE);
        sousTitre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblMdp = new JLabel("Mot de passe");
        lblMdp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMdp.setForeground(Theme.TEXTE);
        lblMdp.setAlignmentX(Component.LEFT_ALIGNMENT);

        StyleChamps.appliquer(txtMdp);
        txtMdp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtMdp.setAlignmentX(Component.CENTER_ALIGNMENT);
        txtMdp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtMdp.setPreferredSize(new Dimension(200, 38));
        txtMdp.addActionListener(e -> valider());   // touche Entrée

        JCheckBox chkAfficher = new JCheckBox("Afficher le mot de passe");
        chkAfficher.setBackground(Theme.CARTE);
        chkAfficher.setForeground(Theme.TEXTE);
        chkAfficher.setFocusPainted(false);
        chkAfficher.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkAfficher.addActionListener(e ->
                txtMdp.setEchoChar(chkAfficher.isSelected() ? (char) 0 : echoParDefaut));

        lblMessage.setForeground(new Color(200, 60, 60));
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnConnexion = new JButton("Se connecter");
        btnConnexion.setBackground(Theme.ROSE);
        btnConnexion.setForeground(Color.WHITE);
        btnConnexion.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnConnexion.setFocusPainted(false);
        btnConnexion.setOpaque(true);
        btnConnexion.setBorderPainted(false);
        btnConnexion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConnexion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnConnexion.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConnexion.addActionListener(e -> valider());

        JCheckBox chkSombre = new JCheckBox("Mode sombre", Theme.estSombre());
        chkSombre.setBackground(Theme.CARTE);
        chkSombre.setForeground(Theme.TEXTE);
        chkSombre.setFocusPainted(false);
        chkSombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkSombre.addActionListener(e -> {
            Theme.setSombre(chkSombre.isSelected());
            dispose();
            new FenetreConnexion().setVisible(true);   // on recrée la fenêtre avec les nouvelles couleurs
        });

        carte.add(logo);
        carte.add(Box.createVerticalStrut(8));
        carte.add(titre);
        carte.add(Box.createVerticalStrut(4));
        carte.add(sousTitre);
        carte.add(Box.createVerticalStrut(26));
        carte.add(gauche(lblMdp));
        carte.add(Box.createVerticalStrut(5));
        carte.add(txtMdp);
        carte.add(Box.createVerticalStrut(8));
        carte.add(gauche(chkAfficher));
        carte.add(Box.createVerticalStrut(6));
        carte.add(gauche(lblMessage));
        carte.add(Box.createVerticalStrut(12));
        carte.add(btnConnexion);
        carte.add(Box.createVerticalGlue());
        carte.add(gauche(chkSombre));
        return carte;
    }

    // Place un composant sur une ligne pleine largeur, collé à gauche
    // (évite que les alignements différents décalent les éléments de la carte)
    private JPanel gauche(JComponent c) {
        JPanel ligne = new JPanel(new BorderLayout());
        ligne.setOpaque(false);
        ligne.add(c, BorderLayout.WEST);
        ligne.setAlignmentX(Component.CENTER_ALIGNMENT);
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return ligne;
    }

    private void valider() {
        char[] saisi = txtMdp.getPassword();
        boolean valide = ConfigurationUtilisateur.verifierMotDePasse(saisi);
        Arrays.fill(saisi, '\0');
        if (valide) {
            dispose();
            new FenetrePrincipale().setVisible(true);
            return;
        }
        essais++;
        txtMdp.setText("");
        if (essais >= ESSAIS_MAX) {
            JOptionPane.showMessageDialog(this, "Trop d'essais. L'application va se fermer.",
                    "Accès refusé", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
        lblMessage.setText("Mot de passe incorrect (" + (ESSAIS_MAX - essais) + " essai(s) restant(s))");
    }

    // =====================================================
    //            FOND : LE PANORAMA ANIME
    // =====================================================
    private static class FondPanorama extends JPanel {

        private final Image photo;

        FondPanorama() {
            setOpaque(true);
            photo = chargerPhoto();
        }

        // Si vous avez mis images/panorama.png, elle est utilisée comme fond
        private Image chargerPhoto() {
            for (String nom : new String[]{"panorama.png", "accueil.png"}) {
                URL url = FenetreConnexion.class.getResource("/images/" + nom);
                if (url != null) return new ImageIcon(url).getImage();
                File f = new File("images/" + nom);
                if (f.exists()) return new ImageIcon(f.getPath()).getImage();
            }
            return null;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            // le paysage est dessiné pour une hauteur de 440 px, puis agrandi à la taille de la fenêtre
            double s = getHeight() / 440.0;
            g.scale(s, s);
            int largeur = ((int) (getWidth() / s) / 6 + 1) * 6;   // multiple de 6 : pas de bande sur le bord droit
            Panorama.fond(g, largeur, 440, photo);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // apparence par défaut
        }
        SwingUtilities.invokeLater(() -> new FenetreConnexion().setVisible(true));
    }
}
