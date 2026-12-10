package presentation;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

/**
 * Dessins des écrans de démarrage : le paysage panoramique animé et le logo du logiciel.
 * Aucune image n'est nécessaire : tout est dessiné avec du code.
 */
public final class Panorama {

    // ====== A MODIFIER SI BESOIN ======
    public static final String NOM = "PARC AUTO";                    // nom du logiciel (sous le logo)
    public static final String SLOGAN = "Gestion du parc automobile";
    // ==================================

    private static final long ORIGINE = System.nanoTime();           // horloge commune aux deux écrans
    private static final float[][] ETOILES = creerEtoiles();

    private static final Color ROSE = new Color(212, 83, 126);
    private static final Color ROSE_PALE = new Color(240, 190, 210);
    private static final Color SOMBRE = new Color(24, 10, 30);

    private Panorama() { }

    private static float[][] creerEtoiles() {
        Random r = new Random(7);
        float[][] e = new float[70][4];
        for (float[] etoile : e) {
            etoile[0] = r.nextFloat();                 // position x (0 à 1)
            etoile[1] = r.nextFloat() * 0.5f;          // position y (0 à 0.5)
            etoile[2] = 1f + r.nextFloat() * 1.5f;     // taille
            etoile[3] = r.nextFloat() * 6.28f;         // décalage du scintillement
        }
        return e;
    }

    /** Temps écoulé (ms) depuis le démarrage du programme : fait vivre le paysage. */
    public static long maintenant() {
        return (System.nanoTime() - ORIGINE) / 1_000_000L;
    }

    // =====================================================
    //                  PAYSAGE PANORAMIQUE
    // =====================================================
    /** Dessine le panorama sur toute la fenêtre. Si "photo" n'est pas null, elle sert de fond. */
    public static void fond(Graphics2D g, int w, int h, Image photo) {
        long t = maintenant();

        int iw = photo == null ? -1 : photo.getWidth(null);
        int ih = photo == null ? -1 : photo.getHeight(null);
        if (iw > 0 && ih > 0) {
            // Votre propre photo panoramique, avec un voile sombre pour lire le texte
            double echelle = Math.max(w / (double) iw, h / (double) ih);
            int dw = (int) (iw * echelle);
            int dh = (int) (ih * echelle);
            g.drawImage(photo, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
            g.setPaint(new GradientPaint(0, 0, new Color(40, 15, 45, 140), 0, h, new Color(40, 15, 45, 230)));
            g.fillRect(0, 0, w, h);
            return;
        }

        int sol = (int) (h * 0.80);

        // Ciel du soir
        g.setPaint(new LinearGradientPaint(0, 0, 0, sol, new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(30, 12, 38), new Color(98, 40, 98), new Color(226, 104, 132)}));
        g.fillRect(0, 0, w, sol);

        // Étoiles qui scintillent
        for (float[] etoile : ETOILES) {
            int alpha = (int) (110 + 70 * Math.sin(t / 700.0 + etoile[3]));
            g.setColor(new Color(255, 255, 255, Math.max(0, Math.min(255, alpha))));
            g.fill(new Ellipse2D.Double(etoile[0] * w, etoile[1] * h, etoile[2], etoile[2]));
        }

        // Soleil couchant
        int sx = (int) (w * 0.76);
        int sy = (int) (h * 0.60);
        g.setPaint(new RadialGradientPaint(sx, sy, 130, new float[]{0f, 1f},
                new Color[]{new Color(255, 190, 150, 170), new Color(255, 190, 150, 0)}));
        g.fill(new Ellipse2D.Double(sx - 130, sy - 130, 260, 260));
        g.setColor(new Color(255, 218, 186));
        g.fill(new Ellipse2D.Double(sx - 34, sy - 34, 68, 68));

        // Collines : trois plans qui défilent lentement (effet de profondeur)
        colline(g, w, h, 0.64, 40, new Color(112, 52, 110), t * 0.010, 0.0);
        colline(g, w, h, 0.72, 34, new Color(80, 38, 88), t * 0.022, 2.0);
        colline(g, w, h, 0.79, 24, new Color(54, 26, 64), t * 0.040, 4.0);

        // Sol et route
        g.setColor(new Color(26, 12, 32));
        g.fillRect(0, sol, w, h - sol);
        int rh = (int) (h * 0.11);
        int ry = sol + (int) (h * 0.055);
        g.setColor(new Color(46, 26, 54));
        g.fillRect(0, ry, w, rh);
        g.setColor(new Color(255, 255, 255, 45));
        g.fillRect(0, ry, w, 2);
        g.fillRect(0, ry + rh - 2, w, 2);
        g.setColor(new Color(255, 255, 255, 130));
        for (int x = 10; x < w; x += 52) {
            g.fillRect(x, ry + rh / 2 - 1, 26, 3);
        }

        // Un camion roule vers la droite, une voiture vers la gauche
        double xCamion = ((t * 0.14) % (w + 300)) - 150;
        camion(g, xCamion, ry + rh * 0.93, 0.70, false);
        double xVoiture = (w + 150) - ((t * 0.22 + 400) % (w + 300));
        voiture(g, xVoiture, ry + rh * 0.50, 0.55, true);
    }

    private static void colline(Graphics2D g, int w, int h, double base, double amp,
            Color couleur, double decalage, double phase) {
        Path2D p = new Path2D.Double();
        p.moveTo(0, h);
        for (int x = 0; x <= w; x += 6) {
            double X = x + decalage;
            double y = h * base - amp * (0.5 * Math.sin(X * 0.0060 + phase)
                    + 0.3 * Math.sin(X * 0.0130 + phase * 2.1)
                    + 0.2 * Math.sin(X * 0.0310 + phase * 0.7));
            p.lineTo(x, y);
        }
        p.lineTo(w, h);
        p.closePath();
        g.setColor(couleur);
        g.fill(p);
    }

    // Camion vu de côté. (x, y) = le bas des roues. versGauche = roule vers la gauche.
    private static void camion(Graphics2D g0, double x, double y, double s, boolean versGauche) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        g.scale(versGauche ? -s : s, s);
        // phares
        g.setColor(new Color(255, 240, 200, 38));
        g.fillPolygon(new int[]{66, 190, 190}, new int[]{-22, -46, 2}, 3);
        g.setColor(ROSE);
        g.fill(new RoundRectangle2D.Double(-66, -58, 82, 44, 8, 8));
        Path2D cabine = new Path2D.Double();
        cabine.moveTo(22, -44);
        cabine.lineTo(48, -44);
        cabine.lineTo(66, -26);
        cabine.lineTo(66, -14);
        cabine.lineTo(22, -14);
        cabine.closePath();
        g.fill(cabine);
        g.setColor(new Color(255, 255, 255, 200));
        g.fillPolygon(new int[]{29, 45, 57, 29}, new int[]{-38, -38, -26, -26}, 4);
        g.setColor(new Color(255, 240, 200));
        g.fill(new Ellipse2D.Double(61, -24, 6, 6));
        for (int rx : new int[]{-44, -10, 44}) {
            g.setColor(SOMBRE);
            g.fill(new Ellipse2D.Double(rx - 12, -24, 24, 24));
            g.setColor(new Color(200, 180, 200));
            g.fill(new Ellipse2D.Double(rx - 4, -16, 8, 8));
        }
        g.dispose();
    }

    // Voiture vue de côté. (x, y) = le bas des roues.
    private static void voiture(Graphics2D g0, double x, double y, double s, boolean versGauche) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        g.scale(versGauche ? -s : s, s);
        g.setColor(new Color(255, 240, 200, 38));
        g.fillPolygon(new int[]{60, 190, 190}, new int[]{-20, -44, 4}, 3);
        g.setColor(ROSE_PALE);
        Path2D toit = new Path2D.Double();
        toit.moveTo(-34, -38);
        toit.lineTo(-16, -62);
        toit.lineTo(22, -62);
        toit.lineTo(42, -38);
        toit.closePath();
        g.fill(toit);
        g.fill(new RoundRectangle2D.Double(-60, -40, 120, 28, 14, 14));
        g.setColor(new Color(60, 25, 70, 210));
        g.fillPolygon(new int[]{-26, -14, 0, 0}, new int[]{-40, -57, -57, -40}, 4);
        g.fillPolygon(new int[]{6, 6, 20, 33}, new int[]{-40, -57, -57, -40}, 4);
        g.setColor(new Color(255, 240, 200));
        g.fill(new Ellipse2D.Double(54, -30, 6, 6));
        for (int rx : new int[]{-32, 34}) {
            g.setColor(SOMBRE);
            g.fill(new Ellipse2D.Double(rx - 13, -26, 26, 26));
            g.setColor(new Color(200, 180, 200));
            g.fill(new Ellipse2D.Double(rx - 5, -18, 10, 10));
        }
        g.dispose();
    }

    // =====================================================
    //                    LOGO DU LOGICIEL
    // =====================================================
    /**
     * Logo : un badge rose avec un volant et la lettre P (comme "Parc") au centre.
     * (cx, cy) = centre, echelle = taille (1 = 128 px), rotation = angle du volant (radians),
     * opacite = 0 (invisible) à 1 (visible).
     */
    public static void logo(Graphics2D g0, int cx, int cy, double echelle, double rotation, float opacite) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, opacite))));
        g.translate(cx, cy);
        g.scale(echelle, echelle);

        // halo lumineux
        g.setPaint(new RadialGradientPaint(0, 0, 115, new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, 75), new Color(255, 255, 255, 0)}));
        g.fill(new Ellipse2D.Double(-115, -115, 230, 230));

        // anneau extérieur + badge dégradé
        g.setColor(new Color(255, 255, 255, 95));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Double(-74, -74, 148, 148));
        g.setPaint(new GradientPaint(-60, -60, new Color(238, 112, 154), 60, 60, new Color(150, 45, 105)));
        g.fill(new Ellipse2D.Double(-64, -64, 128, 128));

        // volant (il tourne à l'apparition)
        Graphics2D v = (Graphics2D) g.create();
        v.rotate(rotation);
        v.setColor(Color.WHITE);
        v.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        v.draw(new Ellipse2D.Double(-40, -40, 80, 80));
        v.drawLine(-40, 0, -16, 0);
        v.drawLine(40, 0, 16, 0);
        v.drawLine(0, 40, 0, 16);
        v.dispose();

        // moyeu avec la lettre P
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(-20, -20, 40, 40));
        g.setColor(new Color(190, 55, 105));
        g.setFont(new Font("Segoe UI", Font.BOLD, 30));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("P", -fm.stringWidth("P") / 2, 11);
        g.dispose();
    }
}
