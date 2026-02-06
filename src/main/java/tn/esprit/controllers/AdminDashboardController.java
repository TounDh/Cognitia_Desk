package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.SessionManager;
import tn.esprit.controllers.AdminEventsPanelController;

import java.io.IOException;

public class AdminDashboardController {

    @FXML
    private StackPane contentPane;

    @FXML
    private Label userInfoLabel;

    @FXML
    private void initialize() {
        try {
            if (SessionManager.isUserLoggedIn()) {
                User currentUser = SessionManager.getCurrentUser();
                String userInfo = SessionManager.getUserInfo();
                userInfoLabel.setText(userInfo);
                showApprenants(); // Charger la vue par défaut
            } else {
                // Redirection immédiate si aucun utilisateur n'est connecté
                redirectToLogin();
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectToLogin();
        }
    }

    @FXML
    private void showApprenants() {
        loadView("/apprenantsList.fxml");
    }

    @FXML
    private void showInstructeurs() {
        loadView("/InstructeursList.fxml");
    }

    @FXML
    private void showEvents() {
        loadView("/admin_events_panel.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            User currentUser = SessionManager.getCurrentUser();
            if (currentUser == null) {
                redirectToLogin();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            // Appliquer les styles CSS
            view.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

            // Passez l'utilisateur au contrôleur
            if (loader.getController() != null) {
                if (loader.getController() instanceof InstructeursController) {
                    ((InstructeursController) loader.getController()).setCurrentUser(currentUser);
                } else if (loader.getController() instanceof ApprenantsController) {
                    ((ApprenantsController) loader.getController()).setCurrentUser(currentUser);
                } else if (loader.getController() instanceof AdminEventsPanelController) {
                    ((AdminEventsPanelController) loader.getController()).setCurrentUser(currentUser);
                }
            }

            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Erreur de chargement", "Impossible de charger la vue: " + fxmlPath);
        }
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
            showErrorAlert("Erreur", "Impossible de charger la page de modification du profil.");
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        redirectToLogin();
    }

    private void redirectToLogin() {
        try {
            // Obtenir la fenêtre à partir du bouton de déconnexion ou autre nœud
            Stage stage = (Stage) userInfoLabel.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}