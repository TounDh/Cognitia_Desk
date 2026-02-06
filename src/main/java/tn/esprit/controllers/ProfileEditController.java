package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.SessionManager;
import tn.esprit.services.TwoFactorAuthService;
import tn.esprit.services.UserLogService;
import tn.esprit.services.UserService;
import tn.esprit.exceptions.UserNotFoundException;
import tn.esprit.test.QuizTest;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProfileEditController {

    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField usernameField;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private VBox roleSpecificFields;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;
    @FXML private Label userInfoLabel;

    // Champ pour l'interrupteur 2FA
    private CheckBox twoFactorToggle;
    private Label twoFactorLabel;

    private User currentUser;
    private UserService userService;
    private TwoFactorAuthService twoFactorAuthService;

    // Champs spécifiques pour les apprenants
    private TextField levelField;
    private TextField interestsField;

    // Champs spécifiques pour les instructeurs
    private TextArea biographieArea;
    private TextField photoField;

    @FXML
    public void initialize() {
        try {
            userService = new UserService();
            twoFactorAuthService = new TwoFactorAuthService();

            // Vérifier que les champs obligatoires existent
            if (userInfoLabel == null || lastNameField == null || firstNameField == null ||
                emailField == null || phoneField == null || usernameField == null ||
                roleSpecificFields == null) {
                System.err.println("Erreur: Certains champs n'ont pas été correctement initialisés.");
                return;
            }

            // Récupérer l'utilisateur courant
            if (SessionManager.isUserLoggedIn()) {
                currentUser = SessionManager.getCurrentUser();

                if (currentUser == null) {
                    System.err.println("Erreur: Utilisateur connecté mais null.");
                    redirectToLogin();
                    return;
                }

                // Afficher les informations de l'utilisateur
                userInfoLabel.setText("Bienvenue, " + currentUser.getFirstName() + " " + currentUser.getLastName());

                // Remplir les champs avec les informations actuelles
                lastNameField.setText(currentUser.getLastName());
                firstNameField.setText(currentUser.getFirstName());
                emailField.setText(currentUser.getEmail());
                phoneField.setText(currentUser.getPhoneNumber());
                usernameField.setText(currentUser.getUsername());

                // Ajouter les champs spécifiques selon le rôle
                String role = currentUser.getRoles();
                if (role != null) {
                    if (role.contains("ROLE_APPRENANT")) {
                        addApprenantFields();
                    } else if (role.contains("ROLE_INSTRUCTEUR")) {
                        addInstructeurFields();
                    }
                }

                // Ajouter l'interrupteur pour la 2FA
                add2FAToggle();
            } else {
                // Rediriger vers la page de connexion si aucun utilisateur n'est connecté
                System.out.println("Aucun utilisateur connecté, redirection vers la page de connexion.");
                redirectToLogin();
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation: " + e.getMessage());
            e.printStackTrace();
            redirectToLogin();
        }
    }

    private void addApprenantFields() {
        try {
            if (roleSpecificFields == null) {
                System.err.println("Erreur: roleSpecificFields est null.");
                return;
            }

            // Ajouter les champs spécifiques pour les apprenants
            Label levelLabel = new Label("Niveau :");
            levelLabel.setStyle("-fx-font-weight: bold;");

            levelField = new TextField();
            levelField.setText(String.valueOf(currentUser.getLevel()));

            Label interestsLabel = new Label("Centres d'intérêt (séparés par des virgules) :");
            interestsLabel.setStyle("-fx-font-weight: bold;");

            interestsField = new TextField();
            List<String> interests = currentUser.getInterests();
            if (interests != null && !interests.isEmpty()) {
                interestsField.setText(String.join(", ", interests));
            }

            roleSpecificFields.getChildren().addAll(levelLabel, levelField, interestsLabel, interestsField);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout des champs d'apprenant: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addInstructeurFields() {
        try {
            if (roleSpecificFields == null) {
                System.err.println("Erreur: roleSpecificFields est null.");
                return;
            }

            // Ajouter les champs spécifiques pour les instructeurs
            Label biographieLabel = new Label("Biographie :");
            biographieLabel.setStyle("-fx-font-weight: bold;");

            biographieArea = new TextArea();
            biographieArea.setText(currentUser.getBiographie());
            biographieArea.setPrefRowCount(4);

            Label photoLabel = new Label("URL de la photo :");
            photoLabel.setStyle("-fx-font-weight: bold;");

            photoField = new TextField();
            photoField.setText(currentUser.getPhoto());

            roleSpecificFields.getChildren().addAll(biographieLabel, biographieArea, photoLabel, photoField);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout des champs d'instructeur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Ajoute l'interrupteur pour activer/désactiver la 2FA
     */
    private void add2FAToggle() {
        try {
            if (roleSpecificFields == null) {
                System.err.println("Erreur: roleSpecificFields est null.");
                return;
            }

            // Créer un séparateur
            Separator separator = new Separator();
            separator.setPrefWidth(300);
            separator.setStyle("-fx-padding: 10 0 10 0;");

            // Créer un label pour la section 2FA
            Label securityLabel = new Label("Sécurité du compte");
            securityLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

            // Créer un HBox pour l'interrupteur 2FA
            HBox twoFactorBox = new HBox(10);
            twoFactorBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            // Créer le label pour la 2FA
            twoFactorLabel = new Label(currentUser.isGoogleAuthenticatorEnabled() ?
                    "Authentification à deux facteurs (activée)" :
                    "Authentification à deux facteurs");
            twoFactorLabel.setStyle("-fx-font-weight: bold;");

            // Créer l'interrupteur pour la 2FA
            twoFactorToggle = new CheckBox();
            twoFactorToggle.setSelected(currentUser.isGoogleAuthenticatorEnabled());
            twoFactorToggle.setOnAction(event -> handle2FAToggle());

            // Ajouter les éléments au HBox
            twoFactorBox.getChildren().addAll(twoFactorLabel, twoFactorToggle);

            // Ajouter une description pour la 2FA
            Label twoFactorDescription = new Label(
                    "L'authentification à deux facteurs ajoute une couche de sécurité supplémentaire à votre compte. " +
                    "Lorsqu'elle est activée, vous devrez fournir un code généré par l'application Google Authenticator " +
                    "en plus de votre mot de passe lors de la connexion.");
            twoFactorDescription.setWrapText(true);
            twoFactorDescription.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

            // Ajouter les éléments au VBox
            roleSpecificFields.getChildren().addAll(separator, securityLabel, twoFactorBox, twoFactorDescription);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout de l'interrupteur 2FA: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gère l'activation/désactivation de la 2FA
     */
    private void handle2FAToggle() {
        boolean isEnabled = twoFactorToggle.isSelected();

        if (isEnabled) {
            // Activer la 2FA
            enable2FA();
        } else {
            // Désactiver la 2FA
            disable2FA();
        }
    }

    /**
     * Active la 2FA pour l'utilisateur courant
     */
    private void enable2FA() {
        try {
            // Ouvrir la fenêtre de configuration de la 2FA
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/two_factor_setup.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Configuration de l'authentification à deux facteurs");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // Mettre à jour l'interface après la fermeture de la fenêtre
            updateUI();

            // Enregistrer l'action dans les logs si la 2FA a été activée
            if (currentUser.isGoogleAuthenticatorEnabled()) {
                UserLogService logService = new UserLogService();
                logService.log(currentUser, "2fa_enabled", "Activation de l'authentification à deux facteurs");
            }
        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture de la fenêtre de configuration de la 2FA : " + e.getMessage());

            // Réinitialiser l'interrupteur
            twoFactorToggle.setSelected(currentUser.isGoogleAuthenticatorEnabled());
        }
    }

    /**
     * Désactive la 2FA pour l'utilisateur courant
     */
    private void disable2FA() {
        try {
            // Demander confirmation
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Désactivation de l'authentification à deux facteurs");
            alert.setHeaderText("Voulez-vous vraiment désactiver l'authentification à deux facteurs ?");
            alert.setContentText("Cette action réduira la sécurité de votre compte.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    // Désactiver la 2FA
                    boolean success = twoFactorAuthService.disable2FA(currentUser);

                    if (success) {
                        // Enregistrer l'action dans les logs
                        UserLogService logService = new UserLogService();
                        logService.log(currentUser, "2fa_disabled", "Désactivation de l'authentification à deux facteurs");

                        // Mettre à jour l'utilisateur dans la session
                        SessionManager.setCurrentUser(currentUser);

                        // Mettre à jour l'interface
                        updateUI();

                        showSuccess("L'authentification à deux facteurs a été désactivée.");
                    } else {
                        showError("Erreur lors de la désactivation de l'authentification à deux facteurs.");

                        // Réinitialiser l'interrupteur
                        twoFactorToggle.setSelected(true);
                    }
                } else {
                    // Réinitialiser l'interrupteur
                    twoFactorToggle.setSelected(true);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de la désactivation de la 2FA : " + e.getMessage());

            // Réinitialiser l'interrupteur
            twoFactorToggle.setSelected(true);
        }
    }

    /**
     * Met à jour l'interface utilisateur
     */
    private void updateUI() {
        // Mettre à jour l'utilisateur courant
        currentUser = SessionManager.getCurrentUser();

        // Mettre à jour l'interrupteur 2FA
        twoFactorToggle.setSelected(currentUser.isGoogleAuthenticatorEnabled());

        // Mettre à jour le label 2FA
        twoFactorLabel.setText(currentUser.isGoogleAuthenticatorEnabled() ?
                "Authentification à deux facteurs (activée)" :
                "Authentification à deux facteurs");
    }

    @FXML
    private void handleSave() {
        // Vérifier que les champs obligatoires existent
        if (errorLabel == null || successLabel == null || lastNameField == null ||
            firstNameField == null || emailField == null || usernameField == null) {
            System.err.println("Erreur: Certains champs n'ont pas été correctement initialisés.");
            return;
        }

        // Cacher les messages précédents
        errorLabel.setVisible(false);
        successLabel.setVisible(false);

        // Vérifier que les champs obligatoires sont remplis
        String lastName = lastNameField.getText();
        String firstName = firstNameField.getText();
        String email = emailField.getText();
        String username = usernameField.getText();

        if (lastName == null || firstName == null || email == null || username == null ||
            lastName.isEmpty() || firstName.isEmpty() || email.isEmpty() || username.isEmpty()) {
            showError("Veuillez remplir tous les champs obligatoires.");
            return;
        }

        // Vérifier si le mot de passe actuel est fourni pour les modifications sensibles
        if (currentUser == null) {
            showError("Erreur: Utilisateur non connecté.");
            return;
        }

        if (currentPasswordField == null || newPasswordField == null) {
            System.err.println("Erreur: Champs de mot de passe non initialisés.");
            return;
        }

        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();

        boolean emailChanged = !email.equals(currentUser.getEmail());
        boolean passwordChanged = newPassword != null && !newPassword.isEmpty();

        if ((emailChanged || passwordChanged) && (currentPassword == null || currentPassword.isEmpty())) {
            showError("Veuillez entrer votre mot de passe actuel pour modifier l'email ou le mot de passe.");
            return;
        }

        // Vérifier que les mots de passe correspondent
        if (confirmPasswordField == null) {
            System.err.println("Erreur: Champ de confirmation de mot de passe non initialisé.");
            return;
        }

        String confirmPassword = confirmPasswordField.getText();

        if (passwordChanged && (confirmPassword == null || !newPassword.equals(confirmPassword))) {
            showError("Les mots de passe ne correspondent pas.");
            return;
        }

        try {
            // Vérifier le mot de passe actuel si nécessaire
            if (currentPassword != null && !currentPassword.isEmpty()) {
                if (userService == null) {
                    showError("Erreur: Service utilisateur non initialisé.");
                    return;
                }

                boolean passwordValid = userService.verifyPassword(currentUser.getEmail(), currentPassword);
                if (!passwordValid) {
                    showError("Mot de passe actuel incorrect.");
                    return;
                }
            }

            // Mettre à jour les informations de l'utilisateur
            User updatedUser = new User();
            updatedUser.setId(currentUser.getId());
            updatedUser.setLastName(lastName);
            updatedUser.setFirstName(firstName);
            updatedUser.setEmail(email);

            // Vérifier si le champ de téléphone existe
            if (phoneField != null) {
                String phone = phoneField.getText();
                updatedUser.setPhoneNumber(phone != null ? phone : "");
            } else {
                updatedUser.setPhoneNumber(currentUser.getPhoneNumber());
            }

            updatedUser.setUsername(username);
            updatedUser.setRoles(currentUser.getRoles());

            // Mettre à jour le mot de passe si nécessaire
            if (passwordChanged) {
                updatedUser.setPassword(newPassword);
            } else {
                updatedUser.setPassword(currentUser.getPassword());
            }

            // Mettre à jour les champs spécifiques selon le rôle
            String role = currentUser.getRoles();
            if (role != null) {
                if (role.contains("ROLE_APPRENANT")) {
                    if (levelField != null) {
                        try {
                            String levelText = levelField.getText();
                            if (levelText != null && !levelText.isEmpty()) {
                                updatedUser.setLevel(Integer.parseInt(levelText));
                            } else {
                                updatedUser.setLevel(0); // Valeur par défaut
                            }
                        } catch (NumberFormatException e) {
                            showError("Le niveau doit être un nombre.");
                            return;
                        }
                    } else {
                        updatedUser.setLevel(currentUser.getLevel());
                    }

                    if (interestsField != null) {
                        String interestsText = interestsField.getText();
                        if (interestsText != null && !interestsText.isEmpty()) {
                            String[] interestsArray = interestsText.split(",");
                            List<String> interestsList = new ArrayList<>();
                            for (String interest : interestsArray) {
                                interestsList.add(interest.trim());
                            }
                            updatedUser.setInterests(interestsList);
                        } else {
                            updatedUser.setInterests(new ArrayList<>());
                        }
                    } else {
                        updatedUser.setInterests(currentUser.getInterests());
                    }
                } else if (role.contains("ROLE_INSTRUCTEUR")) {
                    if (biographieArea != null) {
                        String biographie = biographieArea.getText();
                        updatedUser.setBiographie(biographie != null ? biographie : "");
                    } else {
                        updatedUser.setBiographie(currentUser.getBiographie());
                    }

                    if (photoField != null) {
                        String photo = photoField.getText();
                        updatedUser.setPhoto(photo != null ? photo : "");
                    } else {
                        updatedUser.setPhoto(currentUser.getPhoto());
                    }
                }
            }

            // Préparer les informations pour les logs
            UserLogService logService = new UserLogService();
            java.util.HashMap<String, Object> modifiedFields = new java.util.HashMap<>();

            // Vérifier quels champs ont été modifiés
            if (!currentUser.getLastName().equals(lastName)) {
                modifiedFields.put("lastName", lastName);
            }
            if (!currentUser.getFirstName().equals(firstName)) {
                modifiedFields.put("firstName", firstName);
            }
            if (!currentUser.getEmail().equals(email)) {
                modifiedFields.put("email", email);
            }
            if (!currentUser.getUsername().equals(username)) {
                modifiedFields.put("username", username);
            }
            if (phoneField != null && !currentUser.getPhoneNumber().equals(phoneField.getText())) {
                modifiedFields.put("phoneNumber", phoneField.getText());
            }
            if (passwordChanged) {
                modifiedFields.put("password", "*****"); // Ne pas enregistrer le mot de passe en clair
            }

            // Enregistrer les modifications
            boolean success = userService.updateUserProfile(updatedUser);

            if (success) {
                // Enregistrer l'action dans les logs
                logService.log(currentUser, "profile_updated", "Mise à jour du profil utilisateur", modifiedFields);

                // Mettre à jour l'utilisateur courant dans la session
                SessionManager.setCurrentUser(updatedUser, true);

                showSuccess("Profil mis à jour avec succès !");

                // Mettre à jour les champs avec les nouvelles valeurs
                currentUser = updatedUser;
                userInfoLabel.setText("Bienvenue, " + currentUser.getFirstName() + " " + currentUser.getLastName());
            } else {
                showError("Erreur lors de la mise à jour du profil.");
            }

        } catch (SQLException e) {
            showError("Erreur de base de données : " + e.getMessage());
        } catch (Exception e) {
            showError("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        // Réinitialiser les champs avec les valeurs actuelles
        lastNameField.setText(currentUser.getLastName());
        firstNameField.setText(currentUser.getFirstName());
        emailField.setText(currentUser.getEmail());
        phoneField.setText(currentUser.getPhoneNumber());
        usernameField.setText(currentUser.getUsername());

        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();

        // Réinitialiser les champs spécifiques selon le rôle
        String role = currentUser.getRoles();
        if (role != null) {
            if (role.contains("ROLE_APPRENANT") && levelField != null && interestsField != null) {
                levelField.setText(String.valueOf(currentUser.getLevel()));

                List<String> interests = currentUser.getInterests();
                if (interests != null && !interests.isEmpty()) {
                    interestsField.setText(String.join(", ", interests));
                } else {
                    interestsField.clear();
                }
            } else if (role.contains("ROLE_INSTRUCTEUR") && biographieArea != null && photoField != null) {
                biographieArea.setText(currentUser.getBiographie());
                photoField.setText(currentUser.getPhoto());
            }
        }

        // Cacher les messages
        errorLabel.setVisible(false);
        successLabel.setVisible(false);
    }

    @FXML
    private void handleBack() {
        try {
            // Rediriger vers la page appropriée selon le rôle
            String role = currentUser.getRoles();
            Parent root;

            if (role != null && role.contains("ROLE_ADMIN")) {
                root = FXMLLoader.load(getClass().getResource("/admin_dashboard.fxml"));
            } else {
                root = FXMLLoader.load(getClass().getResource("/home.fxml"));
            }

            Stage stage = (Stage) lastNameField.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors du chargement de la page : " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        // Déconnecter l'utilisateur
        SessionManager.clearSession();
        redirectToLogin();
    }

    private void redirectToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));

            Stage stage = null;
            if (userInfoLabel != null && userInfoLabel.getScene() != null && userInfoLabel.getScene().getWindow() != null) {
                stage = (Stage) userInfoLabel.getScene().getWindow();
            } else if (QuizTest.primaryStage != null) {
                stage = QuizTest.primaryStage;
            } else {
                // Créer une nouvelle fenêtre si aucune n'est disponible
                stage = new Stage();
            }

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur lors de la redirection vers la page de connexion: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Erreur inattendue lors de la redirection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);

            if (successLabel != null) {
                successLabel.setVisible(false);
            }
        } else {
            System.err.println("Erreur: " + message);
        }
    }

    private void showSuccess(String message) {
        if (successLabel != null) {
            successLabel.setText(message);
            successLabel.setVisible(true);

            if (errorLabel != null) {
                errorLabel.setVisible(false);
            }
        } else {
            System.out.println("Succès: " + message);
        }
    }
}
