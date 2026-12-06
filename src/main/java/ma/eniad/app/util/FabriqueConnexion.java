
package ma.eniad.app.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.util.Properties;

import ma.eniad.app.exception.DonneesException;

public class FabriqueConnexion {

    public static Connection obtenirConnexion() {

        Properties properties = new Properties();

        try (InputStream input = FabriqueConnexion.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new DonneesException("Fichier db.properties introuvable.");
            }

            properties.load(input);

            String url = properties.getProperty("db.url");
            String user = properties.getProperty("db.user");
            String password = properties.getProperty("db.password");

            return DriverManager.getConnection(url, user, password);

        } catch (IOException | SQLException e) {
            throw new DonneesException(
                "Impossible de se connecter à la base de données.", e
            );
        }
    }
}
