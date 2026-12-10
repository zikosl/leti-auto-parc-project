package presentation;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.text.*;

/** Composants réutilisables pour les champs et sélecteurs de l’interface. */
public final class ComposantsSaisie {
    private ComposantsSaisie() { }

    public static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radius;
        RoundedBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override public Insets getBorderInsets(Component c) { return new Insets(5, 8, 5, 8); }
        @Override public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(5, 8, 5, 8);
            return insets;
        }
        @Override public void paintBorder(Component c, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g.dispose();
        }
    }

    public static class CustomSelect<T> extends JComboBox<T> {
        CustomSelect() { super(); style(); }
        CustomSelect(T[] values) { super(values); style(); }

        private void style() {
            setUI(new BasicComboBoxUI() {
                @Override protected JButton createArrowButton() {
                    JButton arrow = new JButton("▾") {
                        @Override protected void paintComponent(Graphics graphics) {
                            Graphics2D g = (Graphics2D) graphics.create();
                            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g.setColor(Theme.CARTE);
                            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                            g.setColor(Theme.BORDURE);
                            g.drawLine(0, 5, 0, getHeight() - 5);
                            g.dispose();
                            super.paintComponent(graphics);
                        }
                    };
                    arrow.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    arrow.setForeground(Theme.TEXTE);
                    arrow.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                    arrow.setContentAreaFilled(false);
                    arrow.setFocusPainted(false);
                    arrow.setOpaque(false);
                    return arrow;
                }
            });
            setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean selected, boolean focus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                    label.setBorder(new EmptyBorder(5, 9, 5, 9));
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    label.setForeground(selected ? Color.WHITE : Theme.TEXTE);
                    label.setBackground(selected ? Theme.ROSE : Theme.CARTE);
                    return label;
                }
            });
            setBackground(Theme.CARTE);
            setOpaque(false);
            setFocusable(true);
            setMaximumRowCount(8);
            setPreferredSize(new Dimension(150, 34));
            setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(Theme.BORDURE, 10), new EmptyBorder(2, 8, 2, 4)));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.CARTE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class FiltreDateSlash extends DocumentFilter {
        private final JTextField field;
        FiltreDateSlash(JTextField field) { this.field = field; }
        @Override public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs) throws BadLocationException {
            replace(fb, offset, 0, text, attrs);
        }
        @Override public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String old = fb.getDocument().getText(0, fb.getDocument().getLength());
            String inserted = text == null ? "" : text;
            String raw = old.substring(0, offset) + inserted + old.substring(offset + length);
            int caretDigits = digits(raw.substring(0, Math.min(raw.length(), offset + inserted.length())));
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < raw.length(); i++) if (Character.isDigit(raw.charAt(i)) && digits.length() < 8) digits.append(raw.charAt(i));
            String formatted = digits.length() > 4
                    ? digits.substring(0, 2) + "/" + digits.substring(2, 4) + "/" + digits.substring(4)
                    : digits.length() >= 4 ? digits.substring(0, 2) + "/" + digits.substring(2, 4) + "/"
                    : digits.length() >= 2 ? digits.substring(0, 2) + "/" + digits.substring(2) : digits.toString();
            fb.replace(0, fb.getDocument().getLength(), formatted, attrs);
            final int caret = Math.min(formatted.length(), caretDigits + (caretDigits >= 2 ? 1 : 0) + (caretDigits >= 4 ? 1 : 0));
            SwingUtilities.invokeLater(() -> field.setCaretPosition(Math.min(caret, field.getDocument().getLength())));
        }
        private int digits(String value) {
            int count = 0;
            for (int i = 0; i < value.length(); i++) if (Character.isDigit(value.charAt(i))) count++;
            return count;
        }
    }

}
