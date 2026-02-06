package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.SessionManager;
import tn.esprit.services.UserLogService;

import java.io.IOException;

public class Home {

    @FXML
    private Label userInfoLabel;

    @FXML
    public void initialize() {
        // Afficher les informations de l'utilisateur connecté
        if (SessionManager.isUserLoggedIn()) {
            User currentUser = SessionManager.getCurrentUser();
            userInfoLabel.setText("Bienvenue, " + currentUser.getFirstName() + " " + currentUser.getLastName());
        }
    }

    @FXML
    private void handleEditProfile() {
        try {
            // Charger la page de modification du profil
            Parent root = FXMLLoader.load(getClass().getResource("/profile_edit.fxml"));
            Stage stage = (Stage) userInfoLabel.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        // Enregistrer l'action de déconnexion dans les logs
        if (SessionManager.isUserLoggedIn()) {
            User currentUser = SessionManager.getCurrentUser();
            UserLogService logService = new UserLogService();
            logService.log(currentUser, "logout", "Déconnexion de l'utilisateur");
        }

        // Déconnecter l'utilisateur
        SessionManager.clearSession();

        try {
            // Rediriger vers la page de connexion
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
            Stage stage = (Stage) userInfoLabel.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
