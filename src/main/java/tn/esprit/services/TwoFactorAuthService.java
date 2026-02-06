package tn.esprit.services;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import javafx.scene.image.Image;
import tn.esprit.models.User;
import tn.esprit.utils.MyDataBase;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Service pour gérer l'authentification à deux facteurs (2FA)
 */
public class TwoFactorAuthService {

    private final Connection connection;
    private final GoogleAuthenticator gAuth;

    /**
     * Constructeur
     */
    public TwoFactorAuthService() {
        this.connection = MyDataBase.getInstance().getCnx();
        this.gAuth = new GoogleAuthenticator();
    }

    /**
     * Génère une nouvelle clé secrète pour Google Authenticator
     * @param user Utilisateur pour lequel générer la clé
     * @return La clé générée
     */
    public String generateSecretKey(User user) {
        GoogleAuthenticatorKey key = gAuth.createCredentials();
        String secretKey = key.getKey();

        // Mettre à jour la clé dans la base de données
        try {
            updateSecretKey(user.getId(), secretKey);
            // Mettre à jour l'objet utilisateur
            user.setGoogleAuthenticatorSecret(secretKey);
            return secretKey;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Désactive la 2FA pour un utilisateur
     * @param user Utilisateur pour lequel désactiver la 2FA
     * @return true si la désactivation a réussi, false sinon
     */
    public boolean disable2FA(User user) {
        try {
            updateSecretKey(user.getId(), null);
            // Mettre à jour l'objet utilisateur
            user.setGoogleAuthenticatorSecret(null);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Vérifie si un code est valide pour un utilisateur
     * @param user Utilisateur pour lequel vérifier le code
     * @param code Code à vérifier
     * @return true si le code est valide, false sinon
     */
    public boolean verifyCode(User user, int code) {
        if (!user.isGoogleAuthenticatorEnabled()) {
            return false;
        }

        return gAuth.authorize(user.getGoogleAuthenticatorSecret(), code);
    }

    /**
     * Génère une URL pour le code QR
     * @param user Utilisateur pour lequel générer l'URL
     * @param appName Nom de l'application
     * @return L'URL du code QR
     */
    public String getQRCodeURL(User user, String appName) {
        if (!user.isGoogleAuthenticatorEnabled()) {
            return null;
        }

        return GoogleAuthenticatorQRGenerator.getOtpAuthURL(appName, user.getGoogleAuthenticatorUsername(),
                new GoogleAuthenticatorKey.Builder(user.getGoogleAuthenticatorSecret()).build());
    }

    /**
     * Génère une image de code QR pour l'authentification
     * @param user Utilisateur pour lequel générer le code QR
     * @param appName Nom de l'application
     * @param width Largeur de l'image
     * @param height Hauteur de l'image
     * @return L'image du code QR
     */
    public Image generateQRCodeImage(User user, String appName, int width, int height) {
        String qrCodeURL = getQRCodeURL(user, appName);
        if (qrCodeURL == null) {
            return null;
        }

        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(qrCodeURL, BarcodeFormat.QR_CODE, width, height);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            byte[] imageBytes = outputStream.toByteArray();

            return new Image(new ByteArrayInputStream(imageBytes));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Met à jour la clé secrète dans la base de données
     * @param userId ID de l'utilisateur
     * @param secretKey Clé secrète (null pour désactiver la 2FA)
     * @throws SQLException En cas d'erreur SQL
     */
    private void updateSecretKey(int userId, String secretKey) throws SQLException {
        String query = "UPDATE user SET google_authenticator_secret = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            if (secretKey == null) {
                stmt.setNull(1, java.sql.Types.VARCHAR);
            } else {
                stmt.setString(1, secretKey);
            }
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }
}
