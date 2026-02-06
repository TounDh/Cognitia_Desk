package tn.esprit.utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Classe utilitaire pour configurer la base de données
 */
public class DatabaseSetup {
    
    /**
     * Exécute le script SQL pour ajouter les champs de verrouillage de compte
     * @return true si le script a été exécuté avec succès, false sinon
     */
    public static boolean setupAccountLockingFields() {
        Connection connection = null;
        Statement statement = null;
        
        try {
            // Obtenir la connexion
            connection = MyDataBase.getInstance().getCnx();
            statement = connection.createStatement();
            
            // Charger le script SQL
            String script = loadSqlScript("/sql/add_account_locking_fields.sql");
            
            // Diviser le script en instructions individuelles
            String[] queries = script.split(";");
            
            // Exécuter chaque instruction
            for (String query : queries) {
                if (!query.trim().isEmpty()) {
                    System.out.println("Exécution de la requête : " + query);
                    statement.execute(query);
                }
            }
            
            System.out.println("Configuration de la base de données terminée avec succès !");
            return true;
        } catch (Exception e) {
            System.err.println("Erreur lors de la configuration de la base de données : " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            // Fermer les ressources
            try {
                if (statement != null) {
                    statement.close();
                }
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture du statement : " + e.getMessage());
            }
        }
    }
    
    /**
     * Charge un script SQL depuis les ressources
     * @param resourcePath Chemin de la ressource
     * @return Contenu du script SQL
     */
    private static String loadSqlScript(String resourcePath) {
        try (InputStream is = DatabaseSetup.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Le fichier " + resourcePath + " n'a pas été trouvé dans les ressources");
            }
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du chargement du script SQL : " + e.getMessage(), e);
        }
    }
}
