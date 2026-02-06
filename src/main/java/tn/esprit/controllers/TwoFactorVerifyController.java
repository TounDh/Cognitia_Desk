package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.TwoFactorAuthService;
import tn.esprit.services.SessionManager;

import java.io.IOException;

/**
 * Contrôleur pour la vérification de l'authentification à deux facteurs lors de la connexion
 */
public class TwoFactorVerifyController {

    @FXML private TextField codeField;
    @FXML private Label messageLabel;
    
    private User user;
    private final TwoFactorAuthService twoFactorAuthService = new TwoFactorAuthService();
    
    /**
     * Initialise le contrôleur avec l'utilisateur
     * @param user Utilisateur à vérifier
     */
    public void initialize(User user) {
        this.user = user;
    }
    
    /**
     * Gère la vérification du code
     */
    @FXML
    private void handleVerifyCode() {
        try {
            int code = Integer.parseInt(codeField.getText().trim());
            
            if (twoFactorAuthService.verifyCode(user, code)) {
                // La vérification a réussi, connecter l'utilisateur
                SessionManager.setCurrentUser(user);
                
                // Rediriger vers la page d'accueil
                redirectToHome();
            } else {
                showMessage("Code invalide. Veuillez réessayer.", true);
            }
        } catch (NumberFormatException e) {
            showMessage("Veuillez entrer un code à 6 chiffres valide.", true);
        }
    }
    
    /**
     * Redirige vers la page d'accueil
     */
    private void redirectToHome() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/home.fxml"));
            Stage stage = (Stage) codeField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Accueil");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Erreur lors du chargement de la page d'accueil : " + e.getMessage(), true);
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
