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
 * Classe utilitaire pour ajouter la colonne user_id à la table commentaire
 */
public class DatabaseSetupCommentaireUserId {
    
    /**
     * Configure la colonne user_id dans la table commentaire
     */
    public static void setupUserIdField() {
        try {
            // Ajouter la colonne user_id
            addUserIdField();
            System.out.println("Configuration de la colonne user_id terminée avec succès.");
        } catch (SQLException | IOException e) {
            System.err.println("Erreur lors de la configuration de la colonne user_id : " + e.getMessage());
        }
    }
    
    /**
     * Ajoute la colonne user_id à la table commentaire
     */
    private static void addUserIdField() throws SQLException, IOException {
        Connection conn = MyDataBase.getInstance().getCnx();
        
        try {
            // Exécuter le script SQL directement
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE commentaire ADD COLUMN user_id INT DEFAULT NULL");
                System.out.println("Colonne user_id ajoutée avec succès.");
            }
        } catch (SQLException e) {
            // Si la colonne existe déjà, cette erreur est normale
            if (e.getMessage().contains("Duplicate column")) {
                System.out.println("La colonne user_id existe déjà dans la table commentaire.");
            } else {
                // Si c'est une autre erreur, la propager
                throw e;
            }
        }
        
        try {
            // Ajouter la contrainte de clé étrangère
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE commentaire ADD CONSTRAINT fk_commentaire_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE SET NULL");
                System.out.println("Contrainte de clé étrangère ajoutée avec succès.");
            }
        } catch (SQLException e) {
            // Si la contrainte existe déjà, cette erreur est normale
            if (e.getMessage().contains("Duplicate foreign key")) {
                System.out.println("La contrainte de clé étrangère existe déjà.");
            } else {
                // Si c'est une autre erreur, la propager
                throw e;
            }
        }
    }
}
