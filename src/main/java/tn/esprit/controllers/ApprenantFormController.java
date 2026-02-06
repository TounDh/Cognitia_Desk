package tn.esprit.controllers;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import tn.esprit.models.ApprenantRegistrationDTO;
import tn.esprit.models.User;
import tn.esprit.services.UserLogService;
import tn.esprit.services.UserService;
import tn.esprit.services.SessionManager;

import java.io.IOException;
import java.util.List;

public class ApprenantFormController {

    @FXML private Label formTitle;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneField;
    @FXML private ComboBox<Integer> levelField;
    @FXML private TextArea interestsField;

    private User currentUser;  // Utilisé pour différencier ajout/modification

    public void setUser(User user) {
        this.currentUser = user;

        if (user != null) {
            // Mode modification
            formTitle.setText("Modifier un Apprenant");
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            passwordField.setText(user.getPassword()); // ou laisser vide pour sécurité
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
            phoneField.setText(user.getPhoneNumber());
            levelField.setValue(user.getLevel());
            interestsField.setText(String.join(", ", user.getInterests()));
        } else {
            // Mode ajout
            formTitle.setText("Ajouter un Apprenant");
        }
    }

    @FXML
    private void handleSave() {
        // Récupération des champs
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String interests = interestsField.getText().trim();
        Integer level = levelField.getValue(); // utiliser Integer et non int !

        // Vérification des champs obligatoires
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() ||
                firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty() ||
                interests.isEmpty() || level == null) {

            showAlert(Alert.AlertType.WARNING, "Champs manquants", "Veuillez remplir tous les champs obligatoires.");
            return;
        }

        // Vérification format email
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showAlert(Alert.AlertType.WARNING, "Email invalide", "Veuillez entrer une adresse email valide.");
            return;
        }

        // Vérification longueur du mot de passe
        if (password.length() < 6) {
            showAlert(Alert.AlertType.WARNING, "Mot de passe trop court", "Le mot de passe doit contenir au moins 6 caractères.");
            return;
        }

        try {
            UserService userService = new UserService();

            if (currentUser == null) {
                // Ajouter un apprenant
                ApprenantRegistrationDTO dto = new ApprenantRegistrationDTO();
                dto.setUsername(username);
                dto.setEmail(email);
                dto.setPassword(password);
                dto.setFirstName(firstName);
                dto.setLastName(lastName);
                dto.setPhoneNumber(phone);
                dto.setLevel(level);
                dto.setInterests(List.of(interests.split(",")));

                User newUser = User.createApprenant(dto);
                User registeredUser = userService.registerApprenant(newUser);

                // Enregistrer l'action dans les logs
                UserLogService logService = new UserLogService();
                java.util.HashMap<String, Object> details = new java.util.HashMap<>();
                details.put("username", username);
                details.put("email", email);
                details.put("firstName", firstName);
                details.put("lastName", lastName);
                details.put("phoneNumber", phone);
                details.put("level", level);
                details.put("interests", interests);

                // Récupérer l'administrateur qui a ajouté l'apprenant
                User admin = SessionManager.getCurrentUser();
                if (admin != null) {
                    logService.log(admin, "learner_added", "Ajout d'un nouvel apprenant", details);
                }

                // Rediriger vers la page de vérification du téléphone
                redirectToPhoneVerification(registeredUser, phone);
            } else {
                // Modifier un apprenant existant
                currentUser.setUsername(username);
                currentUser.setEmail(email);
                currentUser.setPassword(password);
                currentUser.setFirstName(firstName);
                currentUser.setLastName(lastName);
                currentUser.setPhoneNumber(phone);
                currentUser.setLevel(level);
                currentUser.setInterests(List.of(interests.split(",")));

                userService.updateUser(currentUser);

                // Enregistrer l'action dans les logs
                UserLogService logService = new UserLogService();
                java.util.HashMap<String, Object> details = new java.util.HashMap<>();
                details.put("username", username);
                details.put("email", email);
                details.put("firstName", firstName);
                details.put("lastName", lastName);
                details.put("phoneNumber", phone);
                details.put("level", level);
                details.put("interests", interests);

                // Récupérer l'administrateur qui a modifié l'apprenant
                User admin = SessionManager.getCurrentUser();
                if (admin != null) {
                    logService.log(admin, "learner_updated", "Modification d'un apprenant", details);
                }
            }

            Stage stage = (Stage) formTitle.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur est survenue lors de l'enregistrement.");
        }
    }


    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Redirige vers la page de vérification du téléphone
     * @param user Utilisateur inscrit
     * @param phoneNumber Numéro de téléphone à vérifier
     */
    private void redirectToPhoneVerification(User user, String phoneNumber) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/phone_verification.fxml"));
            Parent root = loader.load();

            PhoneVerificationController controller = loader.getController();
            controller.initialize(user, phoneNumber);

            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            currentStage.close(); // Fermer la fenêtre d'inscription

            Stage stage = new Stage();
            stage.setTitle("Vérification du numéro de téléphone");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement de la page de vérification du téléphone : " + e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        levelField.getItems().addAll(1, 2, 3, 4, 5); // ou d'autres niveaux si besoin
    }

}
