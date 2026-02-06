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
 * Classe utilitaire pour configurer la table event_reaction
 */
public class DatabaseSetupEventReaction {
    
    /**
     * Configure la table event_reaction
     */
    public static void setupEventReactionTable() {
        try {
            // Créer la table event_reaction
            createEventReactionTable();
            System.out.println("Configuration de la table event_reaction terminée avec succès.");
        } catch (SQLException | IOException e) {
            System.err.println("Erreur lors de la configuration de la table event_reaction : " + e.getMessage());
        }
    }
    
    /**
     * Crée la table event_reaction
     */
    private static void createEventReactionTable() throws SQLException, IOException {
        Connection conn = MyDataBase.getInstance().getCnx();
        
        try {
            // Exécuter le script SQL directement
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(
                    "CREATE TABLE IF NOT EXISTS event_reaction (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id INT NOT NULL, " +
                    "event_id INT NOT NULL, " +
                    "reaction_type ENUM('LIKE', 'DISLIKE') NOT NULL, " +
                    "date_reaction TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE, " +
                    "UNIQUE KEY unique_user_event_reaction (user_id, event_id)" +
                    ")"
                );
                System.out.println("Table event_reaction créée avec succès.");
            }
        } catch (SQLException e) {
            // Si la table existe déjà ou si les contraintes existent déjà, cette erreur est normale
            System.out.println("Note: " + e.getMessage());
            
            // Essayer de créer la table sans les contraintes
            try {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(
                        "CREATE TABLE IF NOT EXISTS event_reaction (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "user_id INT NOT NULL, " +
                        "event_id INT NOT NULL, " +
                        "reaction_type ENUM('LIKE', 'DISLIKE') NOT NULL, " +
                        "date_reaction TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "UNIQUE KEY unique_user_event_reaction (user_id, event_id)" +
                        ")"
                    );
                }
            } catch (SQLException e2) {
                // Si la table existe déjà, cette erreur est normale
                System.out.println("Note: " + e2.getMessage());
            }
        }
    }
}
