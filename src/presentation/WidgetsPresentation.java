package presentation;

import java.awt.*;
import java.io.File;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Widgets graphiques autonomes utilisés par les écrans. */
final class CatalogueList extends JList<String> {
    private final String emptyMessage;

    CatalogueList(String emptyMessage) {
        super(new DefaultListModel<>());
        this.emptyMessage = emptyMessage;
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (getModel().getSize() != 0) return;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.setColor(Theme.GRIS);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(emptyMessage, Math.max(12, (getWidth() - metrics.stringWidth(emptyMessage)) / 2), getHeight() / 2);
        g.dispose();
    }
}

final class BarChart extends JPanel {
    private final String titre;
    private final String[] labels;
    private final int[] valeurs;
    private final Color[] couleurs;
    private final Color bordure;
    private final Color texte;

    BarChart(String titre, String[] labels, int[] valeurs, Color[] couleurs, Color fond, Color bordure, Color texte) {
        this.titre = titre;
        this.labels = labels;
        this.valeurs = valeurs;
        this.couleurs = couleurs;
        this.bordure = bordure;
        this.texte = texte;
        setBackground(fond);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(bordure), new EmptyBorder(12, 14, 12, 14)));
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g.setColor(texte);
        g.drawString(titre, 14, 22);
        int max = Math.max(1, Math.max(valeurs[0], valeurs[1]));
        int left = 14, barX = 115, right = getWidth() - 24;
        int availableWidth = Math.max(30, right - barX);
        for (int i = 0; i < labels.length; i++) {
            int y = 52 + i * 48;
            g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g.setColor(texte);
            g.drawString(labels[i], left, y + 12);
            g.setColor(Theme.estSombre() ? new Color(70, 62, 78) : new Color(244, 238, 245));
            g.fillRoundRect(barX, y, availableWidth, 18, 9, 9);
            int width = valeurs[i] == 0 ? 0 : Math.max(8, availableWidth * valeurs[i] / max);
            g.setColor(couleurs[i]);
            g.fillRoundRect(barX, y, width, 18, 9, 9);
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(texte);
            g.drawString(String.valueOf(valeurs[i]), Math.min(barX + width + 7, right - 5), y + 14);
        }
        g.dispose();
    }
}

// =====================================================
//            PANNEAU AVEC LA PHOTO (BANNIERE)
// =====================================================
final class Banniere extends JPanel {
    private Image img;

    Banniere() {
        URL url = FenetrePrincipale.class.getResource("/images/banniere.png");
        if (url != null) {
            img = new ImageIcon(url).getImage();
        } else {
            File f = new File("images/banniere.png");
            if (f.exists()) img = new ImageIcon(f.getPath()).getImage();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setPaint(new GradientPaint(0, 0, Theme.PRUNE_FONCE, getWidth(), 0, Theme.PRUNE));
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (img != null) {
            int h = getHeight();
            int w = img.getWidth(null) * h / img.getHeight(null);
            g2.drawImage(img, getWidth() - w, 0, w, h, null);
        }
        g2.setColor(Theme.ROSE);
        g2.fillRect(0, getHeight() - 4, getWidth(), 4);
        g2.dispose();
    }
}

