package tn.esprit.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Classe utilitaire pour configurer la table de participation
 */
public class DatabaseSetupParticipation {

    /**
     * Configure la table de participation
     */
    public static void setupParticipationTable() {
        try {
            // Créer la table participation
            createParticipationTable();
            System.out.println("Configuration de la table participation terminée avec succès.");
        } catch (SQLException | IOException e) {
            System.err.println("Erreur lors de la configuration de la table participation : " + e.getMessage());
        }
    }

    /**
     * Crée la table participation
     */
    private static void createParticipationTable() throws SQLException, IOException {
        Connection conn = MyDataBase.getInstance().getCnx();

        try {
            // Créer la table participation sans les contraintes de clé étrangère
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(
                    "CREATE TABLE IF NOT EXISTS participation (" +
                    "    id INT AUTO_INCREMENT PRIMARY KEY," +
                    "    user_id INT NOT NULL," +
                    "    event_id INT NOT NULL," +
                    "    date_participation TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "    UNIQUE KEY unique_participation (user_id, event_id)" +
                    ");");

                System.out.println("Table participation créée avec succès.");
            }

            // Ajouter les contraintes de clé étrangère séparément
            try {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(
                        "ALTER TABLE participation " +
                        "ADD CONSTRAINT fk_participation_user " +
                        "FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE;");

                    System.out.println("Contrainte de clé étrangère pour user_id ajoutée avec succès.");
                }
            } catch (SQLException e) {
                // Si la contrainte existe déjà, cette erreur est normale
                System.out.println("Note: La contrainte de clé étrangère pour user_id existe peut-être déjà: " + e.getMessage());
            }

            try {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(
                        "ALTER TABLE participation " +
                        "ADD CONSTRAINT fk_participation_event " +
                        "FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE;");

                    System.out.println("Contrainte de clé étrangère pour event_id ajoutée avec succès.");
                }
            } catch (SQLException e) {
                // Si la contrainte existe déjà, cette erreur est normale
                System.out.println("Note: La contrainte de clé étrangère pour event_id existe peut-être déjà: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de la table participation: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Charge un script SQL depuis les ressources
     */
    private static String loadSqlScript(String resourcePath) throws IOException {
        try (InputStream is = DatabaseSetupParticipation.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Impossible de trouver le fichier : " + resourcePath);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }
}
