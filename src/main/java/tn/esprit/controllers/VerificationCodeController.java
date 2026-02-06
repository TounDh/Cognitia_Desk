package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.services.EmailService;
import tn.esprit.services.VerificationCodeService;

import java.io.IOException;

public class VerificationCodeController {

    @FXML private TextField codeField;
    @FXML private Label emailLabel;
    @FXML private Label messageLabel;

    private String email;
    private final VerificationCodeService verificationCodeService = new VerificationCodeService();
    private final EmailService emailService = new EmailService();

    /**
     * Initialise le contrôleur avec l'email de l'utilisateur
     * @param email Email de l'utilisateur
     */
    public void initialize(String email) {
        this.email = email;
        emailLabel.setText(email);

        // En mode développement, afficher un message pour indiquer où trouver le code
        if (emailService.isDevMode()) {
            showMessage("Mode développement : Le code de vérification est affiché dans la console.", false);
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

        boolean isValid = verificationCodeService.verifyCode(email, code);

        if (isValid) {
            // Rediriger vers la page de définition du nouveau mot de passe
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/new_password.fxml"));
                Parent root = loader.load();

                NewPasswordController controller = loader.getController();
                controller.initialize(email);

                Stage stage = (Stage) codeField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Nouveau mot de passe");
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                showMessage("Erreur lors du chargement de la page.", true);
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
        // Générer un nouveau code
        String code = verificationCodeService.generateCode(email);

        // Envoyer le code par email
        boolean success = emailService.sendVerificationCode(email, code);

        if (success) {
            showMessage("Un nouveau code a été envoyé à votre adresse email.", false);
        } else {
            showMessage("Erreur lors de l'envoi du code. Veuillez réessayer.", true);
        }
    }

    /**
     * Gère le retour à la page précédente
     */
    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/reset_password.fxml"));
            Stage stage = (Stage) codeField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Réinitialisation du mot de passe");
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
