package presentation;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

/** Shared visual treatment for editable fields and selectors. */
public final class StyleChamps {
    private StyleChamps() { }

    public static void appliquer(JComponent field) {
        if (!(field instanceof JTextComponent) && !(field instanceof JComboBox)) return;
        Border rounded = new BordureArrondie();
        field.setBorder(BorderFactory.createCompoundBorder(rounded, new EmptyBorder(5, 9, 5, 9)));
        field.setBackground(Theme.CARTE);
        field.setForeground(Theme.TEXTE);
        field.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        if (field instanceof JTextComponent) ((JTextComponent) field).setCaretColor(Theme.TEXTE);
    }

    private static final class BordureArrondie extends AbstractBorder {
        @Override public Insets getBorderInsets(Component c) { return new Insets(5, 9, 5, 9); }
        @Override public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(5, 9, 5, 9);
            return insets;
        }
        @Override public void paintBorder(Component c, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(c.hasFocus() ? Theme.ROSE : Theme.BORDURE);
            g.drawRoundRect(x, y, width - 1, height - 1, 12, 12);
            g.dispose();
        }
    }
}
