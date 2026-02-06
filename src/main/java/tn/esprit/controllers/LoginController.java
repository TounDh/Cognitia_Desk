package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.UserService;
import tn.esprit.exceptions.UserNotFoundException;
import tn.esprit.services.SessionManager;


import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private void initialize() {
        // Vérifier s'il existe une session sauvegardée
        if (SessionManager.hasSavedSession()) {
            String email = SessionManager.getSavedSessionEmail();
            if (email != null && !email.isEmpty()) {
                emailField.setText(email);
                // Optionnel : cocher automatiquement la case "Se souvenir de moi"
                if (rememberMeCheckBox != null) {
                    rememberMeCheckBox.setSelected(true);
                }

                // Tentative de connexion automatique
                tryAutoLogin(email);
            }
        }
    }

    private void tryAutoLogin(String email) {
        try {
            UserService userService = new UserService();
            User user = userService.getUserByEmail(email);

            if (user != null) {
                SessionManager.setCurrentUser(user, true);
                String role = user.getRoles();

                FXMLLoader loader;
                if (role != null && role.contains("ROLE_ADMIN")) {
                    loader = new FXMLLoader(getClass().getResource("/admin_dashboard.fxml")); // Dashboard pour admin
                } else {
                    // Tous les autres utilisateurs (non-admin) sont redirigés vers EventList.fxml
                    loader = new FXMLLoader(getClass().getResource("/EventList.fxml"));
                }

                Parent root = loader.load();
                Stage stage = (Stage) emailField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Tableau de bord");
                stage.show();
            }
        } catch (Exception e) {
            // En cas d'erreur, ne pas afficher de message et laisser l'utilisateur se connecter manuellement
            System.out.println("Erreur lors de la connexion automatique: " + e.getMessage());
        }
    }

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private CheckBox rememberMeCheckBox;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs");
            errorLabel.setVisible(true);
            return;
        }

        try {
            UserService userService = new UserService();
            User user = userService.login(email, password);

            if (user != null) {
                // Sauvegarder la session si la case "Se souvenir de moi" est cochée
                boolean rememberMe = rememberMeCheckBox != null && rememberMeCheckBox.isSelected();
                SessionManager.setCurrentUser(user, rememberMe);
                String role = user.getRoles();

                FXMLLoader loader;
                if (role != null && role.contains("ROLE_ADMIN")) {
                    loader = new FXMLLoader(getClass().getResource("/admin_dashboard.fxml")); // Dashboard pour admin
                } else {
                    // Tous les autres utilisateurs (non-admin) sont redirigés vers EventList.fxml
                    loader = new FXMLLoader(getClass().getResource("/EventList.fxml"));
                }

                Parent root = loader.load();
                Stage stage = (Stage) emailField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Tableau de bord");
                stage.show();

            } else {
                errorLabel.setText("Utilisateur non trouvé");
                errorLabel.setVisible(true);
            }

        } catch (UserNotFoundException e) {
            errorLabel.setText("Email ou mot de passe incorrect");
            errorLabel.setVisible(true);
        } catch (SQLException | IOException e) {
            errorLabel.setText("Erreur technique lors de la connexion");
            errorLabel.setVisible(true);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleInscription() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/apprenant_form.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Inscription Apprenant");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleForgotPassword() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/reset_password.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Réinitialisation du mot de passe");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToHome() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/home.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
