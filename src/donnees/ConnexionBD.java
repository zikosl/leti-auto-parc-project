package donnees;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionBD {

    private static final String URL = System.getenv().getOrDefault(
            "DB_URL",
            "jdbc:mysql://localhost:3306/parc_automobile?useUnicode=true&characterEncoding=UTF-8"
    );
    private static final String UTILISATEUR = System.getenv().getOrDefault("DB_USER", "root");
    private static final String MOT_DE_PASSE = System.getenv().getOrDefault("DB_PASSWORD", "");

    public static Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
