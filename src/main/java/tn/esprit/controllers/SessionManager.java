package tn.esprit.controllers;

import tn.esprit.models.User;

import static tn.esprit.services.SessionManager.isUserLoggedIn;

public class SessionManager {
    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    // Modifier getCurrentUser() pour être plus flexible
    public static User getCurrentUser() {
        if (!isUserLoggedIn()) {
            return null; // Retourne null au lieu de lancer une exception
        }
        return currentUser;
    }

    public static void clearSession() {
        currentUser = null;
    }
}
