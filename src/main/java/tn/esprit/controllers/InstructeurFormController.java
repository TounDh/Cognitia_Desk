package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import tn.esprit.models.InstructeurRegistrationDTO;
import tn.esprit.models.User;
import tn.esprit.services.EmailService;
import tn.esprit.services.UserLogService;
import tn.esprit.services.UserService;
import tn.esprit.utils.PasswordGenerator;

public class InstructeurFormController {

    @FXML private Label formTitle;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField; // Sera masqué en mode ajout
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneField;
    @FXML private TextArea bioField;
    @FXML private TextField photoField;

    private User currentUser;  // Utilisé pour différencier ajout/modification

    public void setUser(User user) {
        this.currentUser = user;

        if (user != null) {
            // Mode modification
            formTitle.setText("Modifier un Instructeur");
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordField.setText(user.getPassword()); // ou laisser vide pour sécurité
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
            phoneField.setText(user.getPhoneNumber());
            bioField.setText(user.getBiographie());
            photoField.setText(user.getPhoto());
        } else {
            // Mode ajout
            formTitle.setText("Ajouter un Instructeur");
            // Masquer le champ de mot de passe car il sera généré automatiquement
            passwordField.setVisible(false);
            passwordField.setManaged(false);
        }
    }

    @FXML
    private void handleSave() {
        try {
            // Récupération des champs
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String phone = phoneField.getText().trim();

            // Vérification des champs obligatoires (sans le mot de passe en mode ajout)
            if (username.isEmpty() || email.isEmpty() || firstName.isEmpty() ||
                lastName.isEmpty() || phone.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Champs manquants", "Veuillez remplir tous les champs obligatoires.");
                return;
            }

            // Vérification du mot de passe en mode modification
            String password;
            if (currentUser != null) {
                password = passwordField.getText();
                if (password.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Champ manquant", "Veuillez entrer un mot de passe.");
                    return;
                }
            } else {
                // Génération d'un mot de passe aléatoire en mode ajout
                password = PasswordGenerator.generateDefault();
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

            UserService userService = new UserService();

            if (currentUser == null) {
                // Ajouter un instructeur
                InstructeurRegistrationDTO dto = new InstructeurRegistrationDTO();
                dto.setUsername(username);
                dto.setEmail(email);
                dto.setPassword(password);
                dto.setFirstName(firstName);
                dto.setLastName(lastName);
                dto.setPhoneNumber(phone);
                dto.setBiographie(bioField.getText());
                dto.setPhoto(photoField.getText());

                User newUser = User.createInstructeur(dto);
                User addedUser = userService.addInstructeur(newUser);

                // Enregistrer l'action dans les logs
                UserLogService logService = new UserLogService();
                java.util.HashMap<String, Object> details = new java.util.HashMap<>();
                details.put("username", username);
                details.put("email", email);
                details.put("firstName", firstName);
                details.put("lastName", lastName);
                details.put("phoneNumber", phone);

                // Récupérer l'administrateur qui a ajouté l'instructeur
                User admin = tn.esprit.services.SessionManager.getCurrentUser();
                if (admin != null) {
                    logService.log(admin, "instructor_added", "Ajout d'un nouvel instructeur", details);
                }

                // Envoyer un email avec les identifiants de connexion
                EmailService emailService = new EmailService();
                boolean emailSent = emailService.sendInstructorCredentials(email, firstName, lastName, password);

                // Créer une boîte de dialogue personnalisée pour les informations de connexion
                Dialog<ButtonType> credentialsDialog = new Dialog<>();
                credentialsDialog.setTitle("Informations de connexion");
                credentialsDialog.setHeaderText("Instructeur ajouté avec succès");

                // Créer le contenu de la boîte de dialogue
                VBox content = new VBox(10);
                content.setPadding(new Insets(20, 20, 10, 20));

                Label infoLabel = new Label("Voici les informations de connexion pour le nouvel instructeur :");

                GridPane grid = new GridPane();
                grid.setHgap(10);
                grid.setVgap(10);
                grid.setPadding(new Insets(10, 0, 10, 0));

                grid.add(new Label("Email :"), 0, 0);
                grid.add(new Label(email), 1, 0);

                grid.add(new Label("Mot de passe :"), 0, 1);
                grid.add(new Label(password), 1, 1);

                Label statusLabel = new Label("Ces informations ont " +
                        (emailSent ? "été envoyées par email." : "n'ont pas pu être envoyées par email."));
                statusLabel.setWrapText(true);

                Button copyButton = new Button("Copier les informations");
                copyButton.setOnAction(e -> {
                    String textToCopy = "Email : " + email + "\nMot de passe : " + password;
                    javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
                    javafx.scene.input.ClipboardContent content1 = new javafx.scene.input.ClipboardContent();
                    content1.putString(textToCopy);
                    clipboard.setContent(content1);

                    statusLabel.setText("Informations copiées dans le presse-papiers !");
                });

                content.getChildren().addAll(infoLabel, grid, statusLabel, copyButton);

                // Ajouter le contenu à la boîte de dialogue
                DialogPane dialogPane = credentialsDialog.getDialogPane();
                dialogPane.setContent(content);

                // Ajouter les boutons
                dialogPane.getButtonTypes().add(ButtonType.OK);

                // Afficher la boîte de dialogue
                credentialsDialog.showAndWait();

                if (emailSent) {
                    showAlert(Alert.AlertType.INFORMATION, "Instructeur ajouté",
                            "L'instructeur a été ajouté avec succès et un email avec les identifiants a été envoyé.");
                } else {
                    showAlert(Alert.AlertType.WARNING, "Instructeur ajouté",
                            "L'instructeur a été ajouté avec succès mais l'envoi de l'email a échoué.");
                }
            } else {
                // Modifier un instructeur existant
                currentUser.setUsername(username);
                currentUser.setEmail(email);
                currentUser.setPassword(password);
                currentUser.setFirstName(firstName);
                currentUser.setLastName(lastName);
                currentUser.setPhoneNumber(phone);
                currentUser.setBiographie(bioField.getText());
                currentUser.setPhoto(photoField.getText());

                userService.updateUser(currentUser);

                // Enregistrer l'action dans les logs
                UserLogService logService = new UserLogService();
                java.util.HashMap<String, Object> details = new java.util.HashMap<>();
                details.put("username", username);
                details.put("email", email);
                details.put("firstName", firstName);
                details.put("lastName", lastName);
                details.put("phoneNumber", phone);

                // Récupérer l'administrateur qui a modifié l'instructeur
                User admin = tn.esprit.services.SessionManager.getCurrentUser();
                if (admin != null) {
                    logService.log(admin, "instructor_updated", "Modification d'un instructeur", details);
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


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
