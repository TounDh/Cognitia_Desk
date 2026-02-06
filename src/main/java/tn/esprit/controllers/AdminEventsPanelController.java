package tn.esprit.controllers;

import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import tn.esprit.models.Event;
import tn.esprit.models.User;
import tn.esprit.services.EventService;
import tn.esprit.services.SessionManager;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AdminEventsPanelController {

    @FXML private VBox eventsContainer;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortComboBox;

    private final EventService eventService = new EventService();
    private List<Event> allEvents;
    private User currentUser;

    @FXML
    public void initialize() {
        // Appliquer les styles CSS
        applyStyles();

        // Initialiser les événements
        loadEvents();

        // Configurer la recherche
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterEvents(newValue);
        });

        // Configurer le tri
        sortComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                sortEvents(newValue);
            }
        });
    }

    /**
     * Applique les styles CSS aux éléments de l'interface
     */
    private void applyStyles() {
        // Appliquer les styles aux conteneurs
        eventsContainer.getStyleClass().add("event-container");

        // Appliquer les styles aux champs de recherche et de tri
        searchField.getStyleClass().add("search-field");
        sortComboBox.getStyleClass().add("sort-combo");
    }

    /**
     * Définit l'utilisateur courant
     * @param user L'utilisateur courant
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Charge la liste des événements
     */
    public void loadEvents() {
        try {
            allEvents = eventService.getAllEvents();
            displayEvents(allEvents);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la liste des événements : " + e.getMessage());
        }
    }

    /**
     * Affiche les événements dans le conteneur
     * @param events La liste des événements à afficher
     */
    private void displayEvents(List<Event> events) {
        eventsContainer.getChildren().clear();
        for (Event event : events) {
            HBox eventCard = createEventCard(event);
            eventsContainer.getChildren().add(eventCard);
        }
    }

    /**
     * Filtre les événements en fonction du texte de recherche
     * @param searchText Le texte de recherche
     */
    private void filterEvents(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            displayEvents(allEvents);
            return;
        }

        List<Event> filteredEvents = new ArrayList<>();
        String searchLower = searchText.toLowerCase();

        for (Event event : allEvents) {
            if (event.getTitre().toLowerCase().contains(searchLower) ||
                    event.getDescription().toLowerCase().contains(searchLower) ||
                    event.getLieu().toLowerCase().contains(searchLower) ||
                    event.getType().toLowerCase().contains(searchLower)) {
                filteredEvents.add(event);
            }
        }

        displayEvents(filteredEvents);
    }

    /**
     * Trie les événements en fonction du critère sélectionné
     * @param sortCriteria Le critère de tri
     */
    private void sortEvents(String sortCriteria) {
        List<Event> sortedEvents = new ArrayList<>(allEvents);

        switch (sortCriteria) {
            case "Date (plus récent)":
                sortedEvents.sort(Comparator.comparing(Event::getDateDebut).reversed());
                break;
            case "Date (plus ancien)":
                sortedEvents.sort(Comparator.comparing(Event::getDateDebut));
                break;
            case "Titre (A-Z)":
                sortedEvents.sort(Comparator.comparing(event -> event.getTitre().toLowerCase()));
                break;
            case "Titre (Z-A)":
                sortedEvents.sort(Comparator.comparing((Event event) -> event.getTitre().toLowerCase()).reversed());
                break;
            case "Popularité (likes)":
                sortedEvents.sort(Comparator.comparing(Event::getLikes).reversed());
                break;
        }

        displayEvents(sortedEvents);
    }

    /**
     * Crée une carte d'événement avec des boutons d'administration
     */
    private HBox createEventCard(Event event) {
        HBox card = new HBox(20);
        card.getStyleClass().add("event-card");

        // Image de l'événement
        ImageView eventImageView = new ImageView();
        eventImageView.setFitWidth(150);
        eventImageView.setFitHeight(150);
        eventImageView.setPreserveRatio(true);
        eventImageView.getStyleClass().add("event-image");

        // Charger l'image par défaut d'abord
        Image defaultImage = new Image(getClass().getResourceAsStream("/images/event_default.png"));
        eventImageView.setImage(defaultImage);

        if (event.getImage() != null && !event.getImage().isEmpty()) {
            try {
                // Essayer d'abord le chemin absolu (pour les nouvelles images)
                File imageFile = new File("src/main/resources/" + event.getImage());
                if (imageFile.exists()) {
                    // L'image existe dans le chemin absolu
                    Image image = new Image(imageFile.toURI().toString());
                    eventImageView.setImage(image);
                } else {
                    // Essayer de charger depuis le chemin relatif (pour les images existantes)
                    try {
                        // Essayer avec le chemin relatif sans slash au début
                        String relativePath = event.getImage();
                        if (relativePath.startsWith("/")) {
                            relativePath = relativePath.substring(1);
                        }

                        File relativeFile = new File("src/main/resources/" + relativePath);
                        if (relativeFile.exists()) {
                            Image image = new Image(relativeFile.toURI().toString());
                            eventImageView.setImage(image);
                        } else {
                            // Essayer avec le chemin complet stocké dans la base de données
                            File directFile = new File(event.getImage());
                            if (directFile.exists()) {
                                Image image = new Image(directFile.toURI().toString());
                                eventImageView.setImage(image);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors du chargement de l'image avec le chemin relatif: " + e.getMessage());
                    }
                }
            } catch (Exception e) {
                System.err.println("Erreur générale lors du chargement de l'image: " + e.getMessage());
            }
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

        // Action Buttons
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

        // Animation pour afficher les likes/dislikes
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

    /**
     * Ouvre le formulaire d'édition d'un événement dans le tableau de bord
     */
    private void openEventFormForEditing(Event event) {
        try {
            // Créer un conteneur pour le formulaire avec un bouton de retour
            VBox container = new VBox(10);
            container.setPadding(new javafx.geometry.Insets(10));

            // Ajouter un bouton de retour en haut
            Button backButton = new Button("Retour à la liste des événements");
            backButton.getStyleClass().add("button-back");
            backButton.setOnAction(e -> loadEvents()); // Recharger la liste des événements

            // Charger le formulaire
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventForm.fxml"));
            Parent formRoot = loader.load();

            // Configurer le contrôleur
            EventFormController controller = loader.getController();
            controller.setEditMode(event);
            controller.setAdminMode(true);

            // Définir un gestionnaire de retour personnalisé
            controller.setReturnHandler(() -> loadEvents());

            // Ajouter le bouton de retour et le formulaire au conteneur
            container.getChildren().addAll(backButton, formRoot);

            // Remplacer le contenu du conteneur d'événements
            eventsContainer.getChildren().clear();
            eventsContainer.getChildren().add(container);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le formulaire de modification d'événement : " + e.getMessage());
        }
    }

    /**
     * Ouvre les détails d'un événement dans le tableau de bord
     */
    private void openEventDetailsWindow(Event event) {
        try {
            // Créer un conteneur pour les détails avec un bouton de retour
            VBox container = new VBox(10);
            container.setPadding(new javafx.geometry.Insets(10));

            // Ajouter un bouton de retour en haut
            Button backButton = new Button("Retour à la liste des événements");
            backButton.getStyleClass().add("button-back");
            backButton.setOnAction(e -> loadEvents()); // Recharger la liste des événements

            // Charger la vue de détails
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AdminEventDetails.fxml"));
            Parent detailsRoot = loader.load();

            // Configurer le contrôleur
            AdminEventController controller = loader.getController();
            controller.setEvent(event);
            controller.setAdminMode(true);

            // Définir un gestionnaire de retour personnalisé
            controller.setReturnHandler(() -> loadEvents());

            // Ajouter le bouton de retour et les détails au conteneur
            container.getChildren().addAll(backButton, detailsRoot);

            // Remplacer le contenu du conteneur d'événements
            eventsContainer.getChildren().clear();
            eventsContainer.getChildren().add(container);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les détails de l'événement : " + e.getMessage());
        }
    }

    /**
     * Crée un nouvel événement dans le tableau de bord
     */
    @FXML
    private void createNewEvent() {
        try {
            // Créer un conteneur pour le formulaire avec un bouton de retour
            VBox container = new VBox(10);
            container.setPadding(new javafx.geometry.Insets(10));

            // Ajouter un bouton de retour en haut
            Button backButton = new Button("Retour à la liste des événements");
            backButton.getStyleClass().add("button-back");
            backButton.setOnAction(e -> loadEvents()); // Recharger la liste des événements

            // Charger le formulaire
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventForm.fxml"));
            Parent formRoot = loader.load();

            // Configurer le contrôleur
            EventFormController controller = loader.getController();
            controller.setAdminMode(true);

            // Définir un gestionnaire de retour personnalisé
            controller.setReturnHandler(() -> loadEvents());

            // Ajouter le bouton de retour et le formulaire au conteneur
            container.getChildren().addAll(backButton, formRoot);

            // Remplacer le contenu du conteneur d'événements
            eventsContainer.getChildren().clear();
            eventsContainer.getChildren().add(container);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le formulaire de création d'événement : " + e.getMessage());
        }
    }

    /**
     * Affiche une alerte
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }
}
