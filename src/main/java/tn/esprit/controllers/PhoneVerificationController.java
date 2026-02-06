package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.SmsService;
import tn.esprit.services.UserService;

import java.io.IOException;
import java.sql.SQLException;

public class PhoneVerificationController {

    @FXML private TextField codeField;
    @FXML private Label phoneLabel;
    @FXML private Label messageLabel;

    private User user;
    private String phoneNumber;
    private final SmsService smsService = new SmsService();
    private final UserService userService = new UserService();

    /**
     * Initialise le contrôleur avec l'utilisateur et son numéro de téléphone
     * @param user Utilisateur à vérifier
     * @param phoneNumber Numéro de téléphone à vérifier
     */
    public void initialize(User user, String phoneNumber) {
        this.user = user;
        this.phoneNumber = phoneNumber;
        phoneLabel.setText(phoneNumber);

        // Envoyer le code de vérification
        sendVerificationCode();

        // En mode développement, afficher un message pour indiquer où trouver le code
        if (smsService.isDevMode()) {
            showMessage("Mode développement : Le code de vérification est affiché dans la console.", false);
        }
    }

    /**
     * Envoie un code de vérification au numéro de téléphone
     */
    private void sendVerificationCode() {
        try {
            String code = smsService.sendVerificationCode(phoneNumber);
            if (code == null) {
                showMessage("Erreur lors de l'envoi du code de vérification. Veuillez réessayer.", true);
            } else {
                showMessage("Un code de vérification a été envoyé à votre numéro de téléphone.", false);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi du code de vérification : " + e.getMessage());
            e.printStackTrace();
            showMessage("Erreur lors de l'envoi du code de vérification : " + e.getMessage(), true);
        }
    }

    /**
     * Gère la vérification du code
     */
    @FXML
    private void handleVerifyCode() {
        String code = codeField.getText().trim();

        if (code.isEmpty()) {
            showMessage("Veuillez entrer le code de vérification.", true);
            return;
        }

        boolean isValid = smsService.verifyCode(phoneNumber, code);

        if (isValid) {
            try {
                // Mettre à jour le statut de vérification du téléphone
                userService.updatePhoneVerificationStatus(user.getId(), true);

                // Mettre à jour l'utilisateur dans la session
                user.setPhoneVerified(true);

                // Rediriger vers la page d'accueil
                redirectToHome();
            } catch (SQLException e) {
                e.printStackTrace();
                showMessage("Erreur lors de la mise à jour du statut de vérification : " + e.getMessage(), true);
            }
        } else {
            showMessage("Code invalide ou expiré. Veuillez réessayer.", true);
        }
    }

    /**
     * Gère le renvoi du code de vérification
     */
    @FXML
    private void handleResendCode() {
        sendVerificationCode();
        showMessage("Un nouveau code a été envoyé à votre numéro de téléphone.", false);
    }

    /**
     * Gère l'ignorance de l'étape de vérification
     */
    @FXML
    private void handleSkip() {
        redirectToHome();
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
