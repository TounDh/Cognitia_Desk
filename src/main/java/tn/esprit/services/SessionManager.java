package tn.esprit.services;

import tn.esprit.models.User;

/**
 * Gère la session utilisateur de l'application
 */
public class SessionManager {
    private static User currentUser;
    private static long sessionStartTime;

    /**
     * Définit l'utilisateur courant et initialise la session
     * @param user L'utilisateur connecté
     * @param rememberSession Si true, la session sera sauvegardée pour une reconnexion automatique
     */
    public static void setCurrentUser(User user, boolean rememberSession) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        currentUser = user;
        sessionStartTime = System.currentTimeMillis();

        // Sauvegarder la session si demandé
        if (rememberSession) {
            SessionPersistenceManager.saveSession(user);
        }
    }

    /**
     * Définit l'utilisateur courant et initialise la session (sans sauvegarde)
     * @param user L'utilisateur connecté
     */
    public static void setCurrentUser(User user) {
        setCurrentUser(user, false);
    }

    /**
     * @return L'utilisateur actuellement connecté
     * @throws IllegalStateException si aucun utilisateur n'est connecté
     */


    /**
     * @return true si un utilisateur est connecté, false sinon
     */
    public static boolean isUserLoggedIn() {
        return currentUser != null;
    }

    /**
     * @return Le rôle de l'utilisateur connecté
     * @throws IllegalStateException si aucun utilisateur n'est connecté
     */
    public static String getUserRole() {
        if (!isUserLoggedIn()) {
            throw new IllegalStateException("No user is currently logged in");
        }
        // Retourner le rôle tel qu'il est dans la base de données
        return currentUser.getRoles();
    }

    /**
     * @return La durée de la session en millisecondes
     * @throws IllegalStateException si aucun utilisateur n'est connecté
     */
    public static long getSessionDuration() {
        if (!isUserLoggedIn()) {
            throw new IllegalStateException("No user is currently logged in");
        }
        return System.currentTimeMillis() - sessionStartTime;
    }

    /**
     * Vide la session utilisateur et supprime la session sauvegardée
     */
    public static void clearSession() {
        currentUser = null;
        sessionStartTime = 0;

        // Supprimer la session sauvegardée
        SessionPersistenceManager.clearSession();
    }

    /**
     * @return Les informations basiques de l'utilisateur sous forme de String
     * @throws IllegalStateException si aucun utilisateur n'est connecté
     */
    public static String getUserInfo() {
        User user = getCurrentUser(); // Utilise la méthode qui vérifie déjà la nullité
        String role = user.getRoles();
        String displayRole = "Utilisateur";

        // Extraire le rôle pour l'affichage
        if (role != null) {
            if (role.contains("ROLE_ADMIN")) {
                displayRole = "Admin";
            } else if (role.contains("ROLE_INSTRUCTEUR")) {
                displayRole = "Instructeur";
            } else if (role.contains("ROLE_APPRENANT")) {
                displayRole = "Apprenant";
            }
        }

        return String.format("%s %s (%s)",
                user.getFirstName(),
                user.getLastName(),
                displayRole);
    }

    public static User getCurrentUser() {
        return currentUser; // Retourne null si pas connecté
    }

    public static boolean isAdmin() {
        if (!isUserLoggedIn() || currentUser.getRoles() == null) {
            return false;
        }

        // Vérifier toutes les formes possibles du rôle admin
        String roleStr = currentUser.getRoles();
        return roleStr.contains("ROLE_ADMIN");
    }

    /**
     * Vérifie s'il existe une session sauvegardée
     * @return true si une session existe, false sinon
     */
    public static boolean hasSavedSession() {
        return SessionPersistenceManager.sessionExists();
    }

    /**
     * Récupère l'email de la session sauvegardée
     * @return l'email de l'utilisateur sauvegardé, ou null si aucune session n'existe
     */
    public static String getSavedSessionEmail() {
        return SessionPersistenceManager.loadSessionEmail();
    }
}