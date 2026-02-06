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
 * Classe utilitaire pour configurer la base de données des commentaires
 */
public class DatabaseSetupCommentaire {

    /**
     * Configure la base de données des commentaires
     */
    public static void setupCommentaireTable() {
        try {
            // Ajouter la colonne is_admin à la table commentaire
            setupIsAdminField();
            System.out.println("Configuration de la table commentaire terminée avec succès.");
        } catch (SQLException | IOException e) {
            System.err.println("Erreur lors de la configuration de la table commentaire : " + e.getMessage());
        }
    }

    /**
     * Ajoute la colonne is_admin à la table commentaire
     */
    private static void setupIsAdminField() throws SQLException, IOException {
        Connection conn = MyDataBase.getInstance().getCnx();

        try {
            // Essayer d'ajouter directement la colonne
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE commentaire ADD COLUMN is_admin BOOLEAN DEFAULT FALSE");
                System.out.println("Colonne is_admin ajoutée avec succès.");
            }
        } catch (SQLException e) {
            // Si la colonne existe déjà, cette erreur est normale
            if (e.getMessage().contains("Duplicate column")) {
                System.out.println("La colonne is_admin existe déjà dans la table commentaire.");
            } else {
                // Si c'est une autre erreur, la propager
                throw e;
            }
        }
    }

    /**
     * Charge un script SQL depuis les ressources
     */
    private static String loadSqlScript(String resourcePath) throws IOException {
        try (InputStream is = DatabaseSetupCommentaire.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Impossible de trouver le fichier : " + resourcePath);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }
}
