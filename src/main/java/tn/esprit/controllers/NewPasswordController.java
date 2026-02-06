package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import tn.esprit.services.UserService;

import java.io.IOException;
import java.sql.SQLException;

public class NewPasswordController {

    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label emailLabel;
    @FXML private Label messageLabel;
    
    private String email;
    private final UserService userService = new UserService();
    
    /**
     * Initialise le contrôleur avec l'email de l'utilisateur
     * @param email Email de l'utilisateur
     */
    public void initialize(String email) {
        this.email = email;
        emailLabel.setText(email);
    }
    
    /**
     * Gère l'enregistrement du nouveau mot de passe
     */
    @FXML
    private void handleSavePassword() {
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Vérifier que les champs ne sont pas vides
        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Veuillez remplir tous les champs.", true);
            return;
        }
        
        // Vérifier que les mots de passe correspondent
        if (!newPassword.equals(confirmPassword)) {
            showMessage("Les mots de passe ne correspondent pas.", true);
            return;
        }
        
        // Vérifier la longueur du mot de passe
        if (newPassword.length() < 6) {
            showMessage("Le mot de passe doit contenir au moins 6 caractères.", true);
            return;
        }
        
        try {
            // Mettre à jour le mot de passe
            boolean success = userService.resetPassword(email, newPassword);
            
            if (success) {
                showMessage("Mot de passe mis à jour avec succès !", false);
                
                // Rediriger vers la page de connexion après 2 secondes
                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                        javafx.application.Platform.runLater(this::redirectToLogin);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            } else {
                showMessage("Erreur lors de la mise à jour du mot de passe.", true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Erreur technique : " + e.getMessage(), true);
        }
    }
    
    /**
     * Gère le retour à la page précédente
     */
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/verification_code.fxml"));
            Parent root = loader.load();
            
            VerificationCodeController controller = loader.getController();
            controller.initialize(email);
            
            Stage stage = (Stage) newPasswordField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Vérification du code");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Erreur lors du chargement de la page.", true);
        }
    }
    
    /**
     * Redirige vers la page de connexion
     */
    private void redirectToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
            Stage stage = (Stage) newPasswordField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Erreur lors du chargement de la page.", true);
        }
    }
    
    /**
     * Affiche un message à l'utilisateur
     * @param message Message à afficher
     * @param isError true si c'est une erreur, false sinon
     */
    private void showMessage(String message, boolean isError) {
        messageLabel.setText(message);
        messageLabel.setTextFill(isError ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.GREEN);
        messageLabel.setVisible(true);
    }
}
