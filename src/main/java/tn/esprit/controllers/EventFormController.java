package tn.esprit.controllers;

import tn.esprit.models.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tn.esprit.services.EventService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class EventFormController {
    // Interface fonctionnelle pour gérer le retour
    public interface ReturnHandler {
        void onReturn();
    }

    private ReturnHandler returnHandler;
    private final EventService eventService = new EventService();
    private Event eventToEdit;
    private boolean editMode = false;
    private boolean adminMode = false;
    private String imagePath;

    @FXML private TextField titreField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField lieuField;
    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private TextField typeField;
    @FXML private ImageView imagePreview;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label titleLabel;
    @FXML private Label errorLabel;

    /**
     * Initialise le contrôleur
     */
    @FXML
    public void initialize() {
        // Initialiser l'aperçu de l'image avec une image par défaut
        imagePreview.setImage(new Image(getClass().getResourceAsStream("/images/event_default.png")));

        // Masquer le label d'erreur au démarrage
        if (errorLabel != null) {
            errorLabel.setVisible(false);
        }

        // Configurer le titre en fonction du mode (création ou édition)
        updateFormTitle();

        // Ajouter des listeners pour réinitialiser les styles lorsque l'utilisateur commence à saisir
        titreField.textProperty().addListener((observable, oldValue, newValue) -> {
            titreField.setStyle("");
            if (errorLabel.isVisible()) {
                errorLabel.setVisible(false);
            }
        });

        descriptionArea.textProperty().addListener((observable, oldValue, newValue) -> {
            descriptionArea.setStyle("");
            if (errorLabel.isVisible()) {
                errorLabel.setVisible(false);
            }
        });

        lieuField.textProperty().addListener((observable, oldValue, newValue) -> {
            lieuField.setStyle("");
            if (errorLabel.isVisible()) {
                errorLabel.setVisible(false);
            }
        });

        typeField.textProperty().addListener((observable, oldValue, newValue) -> {
            typeField.setStyle("");
            if (errorLabel.isVisible()) {
                errorLabel.setVisible(false);
            }
        });

        dateDebutPicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            dateDebutPicker.setStyle("");
            if (errorLabel.isVisible()) {
                errorLabel.setVisible(false);
            }
        });

        dateFinPicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            dateFinPicker.setStyle("");
            if (errorLabel.isVisible()) {
                errorLabel.setVisible(false);
            }
        });
    }

    /**
     * Configure le formulaire en mode édition
     * @param event L'événement à éditer
     */
    public void setEditMode(Event event) {
        this.eventToEdit = event;
        this.editMode = true;

        // Remplir les champs avec les données de l'événement
        if (event != null) {
            titreField.setText(event.getTitre());
            descriptionArea.setText(event.getDescription());
            lieuField.setText(event.getLieu());
            typeField.setText(event.getType());

            // Configurer les dates
            LocalDateTime dateDebut = event.getDateDebut().toLocalDateTime();
            LocalDateTime dateFin = event.getDateFin().toLocalDateTime();

            dateDebutPicker.setValue(dateDebut.toLocalDate());
            dateFinPicker.setValue(dateFin.toLocalDate());

            // Charger l'image si elle existe
            if (event.getImage() != null && !event.getImage().isEmpty()) {
                // Essayer plusieurs chemins pour trouver l'image
                boolean imageLoaded = false;

                // 1. Essayer le chemin direct
                File directFile = new File(event.getImage());
                if (directFile.exists()) {
                    imagePreview.setImage(new Image(directFile.toURI().toString()));
                    imagePath = event.getImage();
                    imageLoaded = true;
                    System.out.println("Image chargée depuis le chemin direct: " + directFile.getAbsolutePath());
                }

                // 2. Essayer avec le chemin relatif aux ressources
                if (!imageLoaded) {
                    String relativePath = event.getImage();
                    if (relativePath.startsWith("/")) {
                        relativePath = relativePath.substring(1);
                    }

                    File resourceFile = new File("src/main/resources/" + relativePath);
                    if (resourceFile.exists()) {
                        imagePreview.setImage(new Image(resourceFile.toURI().toString()));
                        imagePath = relativePath; // Garder le chemin relatif
                        imageLoaded = true;
                        System.out.println("Image chargée depuis les ressources: " + resourceFile.getAbsolutePath());
                    }
                }

                // 3. Si aucune image n'a été chargée, utiliser l'image par défaut
                if (!imageLoaded) {
                    imagePreview.setImage(new Image(getClass().getResourceAsStream("/images/event_default.png")));
                    System.out.println("Impossible de trouver l'image, utilisation de l'image par défaut. Chemin original: " + event.getImage());
                }
            }

            // Mettre à jour le titre du formulaire
            updateFormTitle();
        }
    }

    /**
     * Active ou désactive le mode administrateur
     * @param adminMode true pour activer le mode administrateur, false sinon
     */
    public void setAdminMode(boolean adminMode) {
        this.adminMode = adminMode;
        updateFormTitle();
    }

    /**
     * Définit le gestionnaire de retour
     * @param handler Le gestionnaire de retour
     */
    public void setReturnHandler(ReturnHandler handler) {
        this.returnHandler = handler;
    }

    /**
     * Met à jour le titre du formulaire en fonction du mode
     */
    private void updateFormTitle() {
        if (titleLabel != null) {
            if (editMode) {
                titleLabel.setText("Modifier un événement" + (adminMode ? " (Mode Admin)" : ""));
            } else {
                titleLabel.setText("Créer un nouvel événement" + (adminMode ? " (Mode Admin)" : ""));
            }
        }
    }

    /**
     * Gère le clic sur le bouton de sélection d'image
     */
    @FXML
    private void handleSelectImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(titreField.getScene().getWindow());
        if (selectedFile != null) {
            try {
                // Créer le dossier images s'il n'existe pas
                File resourcesDir = new File("src/main/resources/images/events");
                if (!resourcesDir.exists()) {
                    boolean created = resourcesDir.mkdirs();
                    if (!created) {
                        throw new IOException("Impossible de créer le répertoire: " + resourcesDir.getAbsolutePath());
                    }
                }

                // Générer un nom de fichier unique
                String uniqueFileName = UUID.randomUUID().toString() + "_" + selectedFile.getName();
                File targetFile = new File(resourcesDir, uniqueFileName);

                // Copier le fichier
                Files.copy(selectedFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                // Mettre à jour l'aperçu et le chemin de l'image
                Image image = new Image(targetFile.toURI().toString());
                imagePreview.setImage(image);

                // Stocker le chemin relatif dans la base de données
                imagePath = "images/events/" + uniqueFileName;

                System.out.println("Image enregistrée avec succès : " + imagePath);
                System.out.println("Chemin absolu de l'image : " + targetFile.getAbsolutePath());
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de copier l'image : " + e.getMessage());
            }
        }
    }

    /**
     * Gère le clic sur le bouton d'enregistrement
     */
    @FXML
    private void handleSave() {
        // Valider les champs obligatoires
        StringBuilder errorMessage = new StringBuilder();
        boolean hasError = false;

        if (titreField.getText().isEmpty()) {
            errorMessage.append("Le titre est obligatoire.\n");
            titreField.setStyle("-fx-border-color: red;");
            hasError = true;
        } else {
            titreField.setStyle("");
        }

        if (descriptionArea.getText().isEmpty()) {
            errorMessage.append("La description est obligatoire.\n");
            descriptionArea.setStyle("-fx-border-color: red;");
            hasError = true;
        } else {
            descriptionArea.setStyle("");
        }

        if (lieuField.getText().isEmpty()) {
            errorMessage.append("Le lieu est obligatoire.\n");
            lieuField.setStyle("-fx-border-color: red;");
            hasError = true;
        } else {
            lieuField.setStyle("");
        }

        if (typeField.getText().isEmpty()) {
            errorMessage.append("Le type est obligatoire.\n");
            typeField.setStyle("-fx-border-color: red;");
            hasError = true;
        } else {
            typeField.setStyle("");
        }

        if (dateDebutPicker.getValue() == null) {
            errorMessage.append("La date de début est obligatoire.\n");
            dateDebutPicker.setStyle("-fx-border-color: red;");
            hasError = true;
        } else {
            dateDebutPicker.setStyle("");
        }

        if (dateFinPicker.getValue() == null) {
            errorMessage.append("La date de fin est obligatoire.\n");
            dateFinPicker.setStyle("-fx-border-color: red;");
            hasError = true;
        } else {
            dateFinPicker.setStyle("");
        }

        if (hasError) {
            errorLabel.setText(errorMessage.toString());
            errorLabel.setVisible(true);
            return;
        } else {
            errorLabel.setVisible(false);
        }

        // Valider les dates
        LocalDate dateDebut = dateDebutPicker.getValue();
        LocalDate dateFin = dateFinPicker.getValue();

        if (dateDebut.isAfter(dateFin)) {
            errorMessage = new StringBuilder("La date de début doit être antérieure à la date de fin.");
            dateDebutPicker.setStyle("-fx-border-color: red;");
            dateFinPicker.setStyle("-fx-border-color: red;");
            errorLabel.setText(errorMessage.toString());
            errorLabel.setVisible(true);
            return;
        } else {
            dateDebutPicker.setStyle("");
            dateFinPicker.setStyle("");
        }

        // Créer ou mettre à jour l'événement
        Event event = editMode ? eventToEdit : new Event();
        event.setTitre(titreField.getText());
        event.setDescription(descriptionArea.getText());
        event.setLieu(lieuField.getText());
        event.setType(typeField.getText());

        // Configurer les dates avec l'heure
        LocalDateTime dateDebutTime = LocalDateTime.of(dateDebut, LocalTime.of(0, 0));
        LocalDateTime dateFinTime = LocalDateTime.of(dateFin, LocalTime.of(23, 59));

        event.setDateDebut(Timestamp.valueOf(dateDebutTime));
        event.setDateFin(Timestamp.valueOf(dateFinTime));

        // Configurer l'image
        if (imagePath != null && !imagePath.isEmpty()) {
            event.setImage(imagePath);
        }

        boolean success;
        if (editMode) {
            success = eventService.updateEvent(event);
        } else {
            success = eventService.addEvent(event);
        }

        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Succès",
                    editMode ? "L'événement a été mis à jour avec succès." : "L'événement a été créé avec succès.");
            returnToEventList();
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    editMode ? "Impossible de mettre à jour l'événement." : "Impossible de créer l'événement.");
        }
    }

    /**
     * Gère le clic sur le bouton d'annulation
     */
    @FXML
    private void handleCancel() {
        returnToEventList();
    }

    /**
     * Retourne à la liste des événements
     */
    private void returnToEventList() {
        // Si un gestionnaire de retour est défini, l'utiliser
        if (returnHandler != null) {
            returnHandler.onReturn();
            return;
        }

        // Sinon, utiliser le comportement par défaut
        try {
            String fxmlPath = adminMode ? "/AdminEventList.fxml" : "/EventList.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

            Stage stage = (Stage) titreField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(adminMode ? "Gestion des Événements" : "Liste des Événements");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la liste des événements : " + e.getMessage());
        }
    }

    /**
     * Affiche une alerte
     * @param type Le type d'alerte
     * @param title Le titre de l'alerte
     * @param message Le message de l'alerte
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
