package presentation;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.Timer;

/**
 * Écrans de démarrage en format panorama :
 *   - LOGO    : le logo du logiciel, qui apparaît puis disparaît en fondu
 *   - ACCUEIL : "Bienvenue" avec la barre de chargement
 * Un clic sur l'écran permet de passer directement à la suite.
 *
 * Photo panoramique facultative : placez "images/panorama.png" dans le projet
 * (sinon un paysage est dessiné automatiquement).
 */
public class EcranDemarrage extends JWindow {

    public static final int LOGO = 0;
    public static final int ACCUEIL = 1;

    private static final int LARGEUR = 960;
    private static final int HAUTEUR = 440;
    private static final int DUREE_MS = 3200;   // durée de chaque écran
    private static final int FONDU_MS = 450;    // apparition / disparition en fondu

    private final Runnable suite;               // ce qu'on fait quand l'écran est terminé
    private final Scene scene;
    private boolean fonduPossible;
    private boolean termine = false;
    private Timer timer;
    private long debut;

    public EcranDemarrage(int mode, Runnable suite) {
        this.suite = suite;
        scene = new Scene(mode);
        fonduPossible = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        setContentPane(scene);
        setSize(LARGEUR, HAUTEUR);
        setLocationRelativeTo(null);
        scene.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        scene.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                terminer();
            }
        });
    }

    public void demarrer() {
        if (fonduPossible) {
            try {
                setOpacity(0f);
            } catch (Exception e) {
                fonduPossible = false;
            }
        }
        setVisible(true);
        debut = System.nanoTime();
        timer = new Timer(16, e -> avancer());
        timer.start();
    }

    private void avancer() {
        long ms = (System.nanoTime() - debut) / 1_000_000L;
        scene.maj(ms, Math.min(1f, ms / (float) DUREE_MS));
        if (fonduPossible) {
            float o = 1f;
            if (ms < FONDU_MS) {
                o = ms / (float) FONDU_MS;
            } else if (ms > DUREE_MS - FONDU_MS) {
                o = (DUREE_MS - ms) / (float) FONDU_MS;
            }
            try {
                setOpacity(Math.max(0f, Math.min(1f, o)));
            } catch (Exception e) {
                fonduPossible = false;
            }
        }
        if (ms >= DUREE_MS) {
            terminer();
        }
    }

    private void terminer() {
        if (termine) return;
        termine = true;
        if (timer != null) timer.stop();
        dispose();
        suite.run();
    }

    // =====================================================
    //                    DESSIN DES ECRANS
    // =====================================================
    private static class Scene extends JPanel {

        private final int mode;
        private final Image photo;
        private long t = 0;              // temps écoulé depuis le début de cet écran (ms)
        private float progression = 0f;  // 0 à 1

        Scene(int mode) {
            this.mode = mode;
            setOpaque(true);
            photo = chargerPhoto();
        }

        private Image chargerPhoto() {
            for (String nom : new String[]{"panorama.png", "accueil.png"}) {
                URL url = EcranDemarrage.class.getResource("/images/" + nom);
                if (url != null) return new ImageIcon(url).getImage();
                File f = new File("images/" + nom);
                if (f.exists()) return new ImageIcon(f.getPath()).getImage();
            }
            return null;
        }

        void maj(long t, float progression) {
            this.t = t;
            this.progression = progression;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth();
            int h = getHeight();

            Panorama.fond(g, w, h, photo);
            if (mode == LOGO) {
                peindreLogo(g, w);
            } else {
                peindreAccueil(g, w, h);
            }
            g.dispose();
        }

        // ---------- Écran 1 : le logo ----------
        private void peindreLogo(Graphics2D g, int w) {
            int cx = w / 2;

            // le logo grandit et son volant tourne
            double entree = facilite(t / 900.0);
            Panorama.logo(g, cx, 135, 0.6 + 0.4 * entree, -(1 - entree) * Math.PI,
                    (float) Math.min(1.0, entree * 1.4));

            // nom du logiciel
            Graphics2D g1 = avecAlpha(g, borne((t - 650) / 600.0));
            g1.setFont(new Font("Segoe UI", Font.BOLD, 46));
            g1.setColor(Color.WHITE);
            ecrireEspace(g1, Panorama.NOM, cx, 272, 9);
            g1.dispose();

            // trait rose + slogan
            Graphics2D g2 = avecAlpha(g, borne((t - 1000) / 600.0));
            g2.setColor(new Color(212, 83, 126));
            g2.fillRoundRect(cx - 35, 290, 70, 4, 4, 4);
            g2.setColor(new Color(244, 192, 209));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 19));
            ecrireCentre(g2, Panorama.SLOGAN, cx, 328);
            g2.dispose();
        }

        // ---------- Écran 2 : Bienvenue + chargement ----------
        private void peindreAccueil(Graphics2D g, int w, int h) {
            int cx = w / 2;

            Panorama.logo(g, cx, 80, 0.5, 0, 1f);

            Graphics2D g1 = avecAlpha(g, borne(t / 600.0));
            g1.setColor(Color.WHITE);
            g1.setFont(new Font("Segoe UI", Font.BOLD, 50));
            ecrireCentre(g1, "Bienvenue", cx, 180);
            g1.setColor(new Color(212, 83, 126));
            g1.fillRoundRect(cx - 40, 196, 80, 4, 4, 4);
            g1.setColor(new Color(244, 192, 209));
            g1.setFont(new Font("Segoe UI", Font.PLAIN, 19));
            ecrireCentre(g1, Panorama.SLOGAN, cx, 232);
            g1.dispose();

            // barre de chargement
            int bw = 400;
            int bx = cx - bw / 2;
            int by = 266;
            g.setColor(new Color(255, 255, 255, 55));
            g.fillRoundRect(bx, by, bw, 8, 8, 8);
            g.setColor(new Color(212, 83, 126));
            g.fillRoundRect(bx, by, (int) (bw * progression), 8, 8, 8);

            String message = progression < 0.35f ? "Démarrage de l'application..."
                    : progression < 0.7f ? "Connexion à la base de données..."
                    : "Préparation de l'interface...";
            g.setColor(new Color(240, 220, 240));
            g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            ecrireCentre(g, message, cx, by + 30);
        }

        // ---------- Outils ----------
        private static double borne(double x) {
            return Math.max(0.0, Math.min(1.0, x));
        }

        // mouvement qui ralentit à la fin (de 0 à 1)
        private static double facilite(double x) {
            double r = 1 - borne(x);
            return 1 - r * r * r;
        }

        private static Graphics2D avecAlpha(Graphics2D g, double alpha) {
            Graphics2D c = (Graphics2D) g.create();
            c.setComposite(AlphaComposite.SrcOver.derive((float) borne(alpha)));
            return c;
        }

        private static void ecrireCentre(Graphics2D g, String texte, int cx, int y) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(texte, cx - fm.stringWidth(texte) / 2, y);
        }

        // texte avec des lettres espacées (effet "logo")
        private static void ecrireEspace(Graphics2D g, String texte, int cx, int y, int espace) {
            FontMetrics fm = g.getFontMetrics();
            int total = espace * (texte.length() - 1);
            for (char c : texte.toCharArray()) {
                total += fm.charWidth(c);
            }
            int x = cx - total / 2;
            for (char c : texte.toCharArray()) {
                g.drawString(String.valueOf(c), x, y);
                x += fm.charWidth(c) + espace;
            }
        }
    }
}
