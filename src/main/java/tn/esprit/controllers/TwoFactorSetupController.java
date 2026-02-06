package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.TwoFactorAuthService;
import tn.esprit.services.UserService;
import tn.esprit.services.SessionManager;

/**
 * Contrôleur pour la configuration de l'authentification à deux facteurs
 */
public class TwoFactorSetupController {

    @FXML private ImageView qrCodeImageView;
    @FXML private TextField secretKeyField;
    @FXML private TextField verificationCodeField;
    @FXML private Label messageLabel;
    
    private User user;
    private String secretKey;
    private final TwoFactorAuthService twoFactorAuthService = new TwoFactorAuthService();
    private final UserService userService = new UserService();
    
    /**
     * Initialise le contrôleur
     */
    @FXML
    public void initialize() {
        // Récupérer l'utilisateur courant
        if (SessionManager.isUserLoggedIn()) {
            user = SessionManager.getCurrentUser();
            setupTwoFactor();
        } else {
            showMessage("Erreur : Aucun utilisateur connecté.", true);
        }
    }
    
    /**
     * Configure l'authentification à deux facteurs
     */
    private void setupTwoFactor() {
        // Générer une nouvelle clé secrète
        secretKey = twoFactorAuthService.generateSecretKey(user);
        
        if (secretKey == null) {
            showMessage("Erreur lors de la génération de la clé secrète.", true);
            return;
        }
        
        // Afficher la clé secrète
        secretKeyField.setText(secretKey);
        
        // Générer et afficher le code QR
        qrCodeImageView.setImage(twoFactorAuthService.generateQRCodeImage(user, "Cognitia", 250, 250));
    }
    
    /**
     * Gère la vérification du code
     */
    @FXML
    private void handleVerifyCode() {
        try {
            int code = Integer.parseInt(verificationCodeField.getText().trim());
            
            if (twoFactorAuthService.verifyCode(user, code)) {
                // La vérification a réussi, la 2FA est maintenant activée
                showMessage("L'authentification à deux facteurs a été activée avec succès !", false);
                
                // Mettre à jour l'utilisateur dans la session
                SessionManager.setCurrentUser(user);
                
                // Fermer la fenêtre après 2 secondes
                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                        javafx.application.Platform.runLater(this::closeWindow);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            } else {
                showMessage("Code invalide. Veuillez réessayer.", true);
            }
        } catch (NumberFormatException e) {
            showMessage("Veuillez entrer un code à 6 chiffres valide.", true);
        }
    }
    
    /**
     * Gère l'annulation de la configuration
     */
    @FXML
    private void handleCancel() {
        // Désactiver la 2FA
        twoFactorAuthService.disable2FA(user);
        
        // Mettre à jour l'utilisateur dans la session
        SessionManager.setCurrentUser(user);
        
        // Fermer la fenêtre
        closeWindow();
    }
    
    /**
     * Ferme la fenêtre
     */
    private void closeWindow() {
        Stage stage = (Stage) secretKeyField.getScene().getWindow();
        stage.close();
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
