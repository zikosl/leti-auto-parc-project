package presentation;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.prefs.Preferences;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Local, per-user settings for the application profile and login password. */
public final class ConfigurationUtilisateur {
    private static final Preferences PREFS = Preferences.userNodeForPackage(ConfigurationUtilisateur.class);
    private static final String CLE_NOM = "nom.utilisateur";
    private static final String CLE_SALT = "motdepasse.salt";
    private static final String CLE_HASH = "motdepasse.hash";
    private static final String NOM_PAR_DEFAUT = "Letissia";
    private static final int ITERATIONS = 120_000;
    private static final int TAILLE_HASH = 256;

    private ConfigurationUtilisateur() { }

    public static String getNom() {
        return PREFS.get(CLE_NOM, NOM_PAR_DEFAUT);
    }

    public static void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        if (nom.trim().length() > 50) throw new IllegalArgumentException("Le nom ne peut pas dépasser 50 caractères.");
        PREFS.put(CLE_NOM, nom.trim());
    }

    public static synchronized boolean verifierMotDePasse(char[] motDePasse) {
        initialiserMotDePasse();
        byte[] salt = Base64.getDecoder().decode(PREFS.get(CLE_SALT, ""));
        byte[] attendu = Base64.getDecoder().decode(PREFS.get(CLE_HASH, ""));
        byte[] fourni = derive(motDePasse, salt);
        boolean valide = java.security.MessageDigest.isEqual(attendu, fourni);
        Arrays.fill(fourni, (byte) 0);
        return valide;
    }

    public static synchronized void changerMotDePasse(char[] actuel, char[] nouveau) {
        if (!verifierMotDePasse(actuel)) throw new IllegalArgumentException("Le mot de passe actuel est incorrect.");
        if (nouveau == null || nouveau.length < 8) throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 8 caractères.");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derive(nouveau, salt);
        PREFS.put(CLE_SALT, Base64.getEncoder().encodeToString(salt));
        PREFS.put(CLE_HASH, Base64.getEncoder().encodeToString(hash));
        Arrays.fill(hash, (byte) 0);
    }

    private static void initialiserMotDePasse() {
        if (PREFS.get(CLE_SALT, null) != null && PREFS.get(CLE_HASH, null) != null) return;
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derive("1234".toCharArray(), salt);
        PREFS.put(CLE_SALT, Base64.getEncoder().encodeToString(salt));
        PREFS.put(CLE_HASH, Base64.getEncoder().encodeToString(hash));
        Arrays.fill(hash, (byte) 0);
    }

    private static byte[] derive(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, TAILLE_HASH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Impossible de vérifier le mot de passe.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
