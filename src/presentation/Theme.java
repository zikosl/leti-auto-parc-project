package presentation;

import java.awt.Color;
import java.util.prefs.Preferences;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;

/**
 * Gère les couleurs de l'application (mode clair / sombre).
 * Le choix est mémorisé même après la fermeture du programme.
 */
public final class Theme {

    private static final Preferences PREFS = Preferences.userNodeForPackage(Theme.class);
    private static boolean sombre = PREFS.getBoolean("sombre", false);

    public static Color PRUNE, PRUNE_FONCE, ROSE, MENTHE, DORE;
    public static Color CREME, CARTE, BORDURE, TEXTE, TITRE, LIGNE_ALT, GRIS;

    static { appliquer(); }

    private Theme() { }

    public static boolean estSombre() { return sombre; }

    public static void setSombre(boolean s) {
        sombre = s;
        PREFS.putBoolean("sombre", s);
        appliquer();
    }

    public static void basculer() { setSombre(!sombre); }

    private static void appliquer() {
        ROSE = new Color(212, 83, 126);
        MENTHE = new Color(29, 158, 117);
        DORE = new Color(224, 166, 58);

        if (sombre) {
            PRUNE = new Color(110, 56, 114);
            PRUNE_FONCE = new Color(26, 15, 28);
            CREME = new Color(36, 26, 38);
            CARTE = new Color(48, 36, 51);
            BORDURE = new Color(85, 64, 89);
            TEXTE = new Color(238, 226, 238);
            TITRE = new Color(244, 192, 209);
            LIGNE_ALT = new Color(58, 43, 62);
            GRIS = new Color(115, 102, 120);
        } else {
            PRUNE = new Color(91, 42, 94);
            PRUNE_FONCE = new Color(61, 28, 64);
            CREME = new Color(253, 248, 245);
            CARTE = Color.WHITE;
            BORDURE = new Color(230, 211, 230);
            TEXTE = new Color(59, 36, 56);
            TITRE = PRUNE;
            LIGNE_ALT = new Color(251, 234, 240);
            GRIS = new Color(180, 163, 182);
        }

        // Couleurs par défaut des composants Swing (champs, listes, boîtes de dialogue...)
        put("Panel.background", CREME);
        put("OptionPane.background", CREME);
        put("OptionPane.messageForeground", TEXTE);
        put("Label.foreground", TEXTE);
        put("CheckBox.foreground", TEXTE);
        put("CheckBox.background", CARTE);
        put("TextField.background", CARTE);
        put("TextField.foreground", TEXTE);
        put("TextField.caretForeground", TEXTE);
        put("PasswordField.background", CARTE);
        put("PasswordField.foreground", TEXTE);
        put("PasswordField.caretForeground", TEXTE);
        put("ComboBox.background", CARTE);
        put("ComboBox.foreground", TEXTE);
        put("ComboBox.selectionBackground", ROSE);
        put("ComboBox.selectionForeground", Color.WHITE);
    }

    private static void put(String cle, Color c) {
        UIManager.put(cle, new ColorUIResource(c));
    }
}
