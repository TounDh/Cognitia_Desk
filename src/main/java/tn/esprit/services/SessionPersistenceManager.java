package tn.esprit.services;

import tn.esprit.models.User;

import java.io.*;
import java.util.Properties;

/**
 * Gestionnaire de persistance de session
 * Permet de sauvegarder et charger les informations de session entre les redémarrages de l'application
 */
public class SessionPersistenceManager {
    private static final String SESSION_FILE = "session.properties";
    
    /**
     * Sauvegarde les informations de session dans un fichier
     * @param user L'utilisateur à sauvegarder
     */
    public static void saveSession(User user) {
        if (user == null) {
            return;
        }
        
        Properties props = new Properties();
        props.setProperty("user.id", String.valueOf(user.getId()));
        props.setProperty("user.email", user.getEmail());
        props.setProperty("user.roles", user.getRoles() != null ? user.getRoles() : "");
        
        try (OutputStream output = new FileOutputStream(SESSION_FILE)) {
            props.store(output, "Session Information");
            System.out.println("Session sauvegardée pour l'utilisateur: " + user.getEmail());
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la session: " + e.getMessage());
        }
    }
    
    /**
     * Charge les informations de session depuis le fichier
     * @return L'email de l'utilisateur sauvegardé, ou null si aucune session n'existe
     */
    public static String loadSessionEmail() {
        File sessionFile = new File(SESSION_FILE);
        if (!sessionFile.exists()) {
            return null;
        }
        
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(SESSION_FILE)) {
            props.load(input);
            return props.getProperty("user.email");
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la session: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Vérifie si une session existe
     * @return true si une session existe, false sinon
     */
    public static boolean sessionExists() {
        File sessionFile = new File(SESSION_FILE);
        return sessionFile.exists();
    }
    
    /**
     * Supprime le fichier de session
     */
    public static void clearSession() {
        File sessionFile = new File(SESSION_FILE);
        if (sessionFile.exists()) {
            boolean deleted = sessionFile.delete();
            if (deleted) {
                System.out.println("Session supprimée");
            } else {
                System.err.println("Impossible de supprimer le fichier de session");
            }
        }
    }
}
