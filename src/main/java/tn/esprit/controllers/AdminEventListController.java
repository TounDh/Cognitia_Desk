package tn.esprit.controllers;

import tn.esprit.models.Event;
import tn.esprit.models.User;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import tn.esprit.services.EventService;
import tn.esprit.services.SessionManager;
import tn.esprit.controllers.EventFormController;

import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AdminEventListController extends EventListController {

    private User currentUser;

    /**
     * Définit l'utilisateur courant pour ce contrôleur
     * @param user L'utilisateur courant
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Gère le retour au tableau de bord administrateur
     */
    @FXML
    private void handleBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/admin_dashboard.fxml"));
            Parent dashboardRoot = loader.load();

            Scene dashboardScene = new Scene(dashboardRoot);
            dashboardScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

            Stage stage = (Stage) root.getScene().getWindow();
            stage.setScene(dashboardScene);
            stage.setTitle("Tableau de Bord Administrateur");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le tableau de bord administrateur : " + e.getMessage());
        }
    }

    /**
     * Ouvre la page de détails d'un événement en mode administrateur
     */
    @Override
    protected void openEventDetailsWindow(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AdminEventDetails.fxml"));
            Parent detailsRoot = loader.load();

            AdminEventController controller = loader.getController();
            controller.setEvent(event);
            controller.setAdminMode(true);

            Scene currentScene = root.getScene();
            Stage stage = (Stage) currentScene.getWindow();
            Scene detailsScene = new Scene(detailsRoot, currentScene.getWidth(), currentScene.getHeight());
            detailsScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(detailsScene);
            stage.setTitle("Détails de l'Événement (Mode Admin)");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les détails de l'événement : " + e.getMessage());
        }
    }

    /**
     * Affiche une alerte avec le type spécifié
     * @param type Le type d'alerte
     * @param title Le titre de l'alerte
     * @param message Le message de l'alerte
     */
    protected void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle("[Admin] " + title);
        alert.showAndWait();
    }

    /**
     * Affiche une alerte d'information
     * @param title Le titre de l'alerte
     * @param message Le message de l'alerte
     */
    protected void showAlert(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * Crée une carte d'événement avec des boutons d'administration
     */
    @Override
    protected HBox createEventCard(Event event) {
        HBox card = new HBox(20);
        card.getStyleClass().add("event-card");

        // Image de l'événement
        ImageView eventImageView = new ImageView();
        eventImageView.setFitWidth(150);
        eventImageView.setFitHeight(150);
        eventImageView.getStyleClass().add("event-image");

        // Charger l'image de l'événement ou une image par défaut
        String imagePath = event.getImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                eventImageView.setImage(new Image(imageFile.toURI().toString()));
            } else {
                eventImageView.setImage(new Image(getClass().getResourceAsStream("/images/event_default.png")));
            }
        } else {
            eventImageView.setImage(new Image(getClass().getResourceAsStream("/images/event_default.png")));
        }

        // Event Details
        VBox textBox = new VBox(10);
        textBox.getStyleClass().add("event-details-box");

        Label titleLabel = new Label(event.getTitre());
        titleLabel.getStyleClass().add("event-title");

        Label dateLabel = new Label("Date: " + event.getDateDebut().toLocalDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        dateLabel.getStyleClass().add("event-details");

        Label locationLabel = new Label("Lieu: " + event.getLieu());
        locationLabel.getStyleClass().add("event-details");

        Label typeLabel = new Label("Type: " + event.getType());
        typeLabel.getStyleClass().add("event-details");

        // Création du conteneur pour les likes/dislikes
        HBox likesContainer = new HBox(10);
        likesContainer.getStyleClass().add("likes-container");
        likesContainer.setOpacity(0); // Initialement invisible

        // Compteur de likes
        HBox likesBox = new HBox(5);
        likesBox.setAlignment(javafx.geometry.Pos.CENTER);
        Label likesIcon = new Label("❤"); // Symbole de cœur
        likesIcon.getStyleClass().add("likes-icon");
        Label likesCount = new Label(String.valueOf(event.getLikes()));
        likesCount.getStyleClass().add("like-count");
        likesBox.getChildren().addAll(likesIcon, likesCount);

        // Compteur de dislikes
        HBox dislikesBox = new HBox(5);
        dislikesBox.setAlignment(javafx.geometry.Pos.CENTER);
        Label dislikesIcon = new Label("✖"); // Symbole X
        dislikesIcon.getStyleClass().add("dislikes-icon");
        Label dislikesCount = new Label(String.valueOf(event.getDislikes()));
        dislikesCount.getStyleClass().add("dislike-count");
        dislikesBox.getChildren().addAll(dislikesIcon, dislikesCount);

        likesContainer.getChildren().addAll(likesBox, dislikesBox);

        textBox.getChildren().addAll(titleLabel, dateLabel, locationLabel, typeLabel, likesContainer);
        textBox.setPrefWidth(350);

        // Action Buttons for Admin
        VBox buttonBox = new VBox(10);
        buttonBox.getStyleClass().add("button-box");

        Button deleteButton = new Button("Supprimer");
        deleteButton.getStyleClass().add("delete-button");
        deleteButton.setTooltip(new Tooltip("Supprimer cet événement"));
        deleteButton.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer cet événement ?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    eventService.deleteEvent(event.getId());
                    loadEvents();
                }
            });
        });

        Button modifyButton = new Button("Modifier");
        modifyButton.getStyleClass().add("modify-button");
        modifyButton.setTooltip(new Tooltip("Modifier cet événement"));
        modifyButton.setOnAction(e -> openEventFormForEditing(event));

        Button viewDetailsButton = new Button("Voir Détails");
        viewDetailsButton.getStyleClass().add("button");
        viewDetailsButton.setTooltip(new Tooltip("Voir les détails de cet événement"));
        viewDetailsButton.setOnAction(e -> openEventDetailsWindow(event));

        buttonBox.getChildren().addAll(viewDetailsButton, modifyButton, deleteButton);
        buttonBox.setStyle("-fx-alignment: center;");

        card.getChildren().addAll(eventImageView, textBox, buttonBox);

        // Animation pour afficher les likes/dislikes au survol
        FadeTransition fadeInLikes = new FadeTransition(Duration.millis(200), likesContainer);
        fadeInLikes.setFromValue(0);
        fadeInLikes.setToValue(1);

        FadeTransition fadeOutLikes = new FadeTransition(Duration.millis(200), likesContainer);
        fadeOutLikes.setFromValue(1);
        fadeOutLikes.setToValue(0);

        card.setOnMouseEntered(e -> fadeInLikes.play());
        card.setOnMouseExited(e -> fadeOutLikes.play());

        return card;
    }
}
