package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import tn.esprit.services.EmailService;
import tn.esprit.services.UserService;
import tn.esprit.services.VerificationCodeService;
import tn.esprit.exceptions.UserNotFoundException;

import java.io.IOException;
import java.sql.SQLException;

public class ResetPasswordController {

    @FXML private TextField emailField;
    @FXML private Label messageLabel;

    private final UserService userService = new UserService();
    private final EmailService emailService = new EmailService();
    private final VerificationCodeService verificationCodeService = new VerificationCodeService();

    /**
     * Gère l'envoi du code de vérification
     */
    @FXML
    private void handleSendVerificationCode() {
        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            showMessage("Veuillez entrer votre adresse email.", true);
            return;
        }

        // Vérifier le format de l'email
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showMessage("Veuillez entrer une adresse email valide.", true);
            return;
        }

        try {
            // Vérifier si l'utilisateur existe
            try {
                userService.getUserByEmail(email);
            } catch (UserNotFoundException e) {
                showMessage("Aucun compte associé à cette adresse email.", true);
                return;
            }

            // Générer un code de vérification
            String code = verificationCodeService.generateCode(email);

            // Envoyer le code par email
            boolean success = emailService.sendVerificationCode(email, code);

            if (success) {
                // Rediriger vers la page de vérification du code
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/verification_code.fxml"));
                    Parent root = loader.load();

                    VerificationCodeController controller = loader.getController();
                    controller.initialize(email);

                    Stage stage = (Stage) emailField.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Vérification du code");
                    stage.show();
                } catch (IOException e) {
                    e.printStackTrace();
                    showMessage("Erreur lors du chargement de la page.", true);
                }
            } else {
                showMessage("Erreur lors de l'envoi de l'email. Veuillez réessayer.", true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Erreur technique : " + e.getMessage(), true);
        }
    }

    /**
     * Gère le retour à la page de connexion
     */
    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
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
