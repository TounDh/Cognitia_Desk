package tn.esprit.controllers;



import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import tn.esprit.models.Event;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import tn.esprit.services.EventService;
import tn.esprit.services.ParticipationService;
import tn.esprit.services.SessionManager;
import tn.esprit.controllers.EventFormController;
import tn.esprit.models.Participation;
import tn.esprit.models.User;
import tn.esprit.utils.CohereClient;


import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.scene.text.TextAlignment;

public class EventListController {
    @FXML
    protected BorderPane root;

    @FXML
    private HBox headerBar;

    @FXML
    private ImageView logoImage;

    @FXML
    private Label appTitle;

    @FXML
    private Button backButton;

    @FXML
    private Button logoutButton;

    @FXML
    private VBox contentArea;



    @FXML
    private Button btnEvent;

    // Chatbot components
    @FXML
    private VBox chatbotContainer;

    @FXML
    private ScrollPane chatScrollPane;

    @FXML
    private VBox chatMessagesContainer;

    @FXML
    private TextField chatInputField;

    @FXML
    private Button chatToggleButton;

    @FXML
    private StackPane chatbotPopup;

    @FXML
    private Label eventsLabel;

    @FXML
    private Label eventCountLabel;

    @FXML
    private VBox eventContainer;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> sortComboBox;

    protected final EventService eventService = new EventService();
    protected final ParticipationService participationService = new ParticipationService();
    protected List<Event> allEvents;
    private String currentSearchText = "";
    protected User currentUser;

    @FXML
    public void initialize() {
        // Récupérer l'utilisateur courant
        currentUser = SessionManager.getCurrentUser();

        // Bind the sortComboBox selection to the sortEvents method
        sortComboBox.setOnAction(event -> sortEvents());
        showMainView();

        // Maximiser la fenêtre
        Platform.runLater(() -> {
            if (root.getScene() != null && root.getScene().getWindow() != null) {
                Stage stage = (Stage) root.getScene().getWindow();
                stage.setMaximized(true);
            }
        });

        // Initialiser le chatbot après le chargement complet de la scène
        Platform.runLater(() -> {
            // Vérifier que les composants du chatbot ne sont pas null
            if (chatbotContainer != null && chatToggleButton != null && chatInputField != null && chatMessagesContainer != null) {
                // Configurer l'état initial du chatbot
                chatbotContainer.setVisible(false);
                chatToggleButton.setVisible(true);

                // S'assurer que le bouton est cliquable
                chatToggleButton.setMouseTransparent(false);
                chatToggleButton.setPickOnBounds(true);

                // S'assurer que le conteneur est cliquable
                chatbotContainer.setMouseTransparent(false);
                chatbotContainer.setPickOnBounds(true);

                // S'assurer que le StackPane est cliquable
                if (chatbotPopup != null) {
                    chatbotPopup.setMouseTransparent(false);
                    chatbotPopup.setPickOnBounds(true);
                }

                // Configurer les composants du chatbot
                setupChatInputField();
                setupChatResizeListener();

                // Ajouter un message de bienvenue
                addBotMessage("Bonjour ! Je suis votre assistant IA. Posez-moi des questions sur les événements disponibles.");

                // Tester la connexion à l'API Cohere
                testCohereConnection();
            }
        });
    }

    /**
     * Configure le champ de saisie du chatbot
     */
    private void setupChatInputField() {
        if (chatInputField != null) {
            // Configurer le champ de saisie pour envoyer le message lorsque l'utilisateur appuie sur Entrée
            chatInputField.setOnAction(e -> sendChatMessage());
        }
    }

    /**
     * Configure l'écouteur de redimensionnement pour les messages du chatbot
     */
    private void setupChatResizeListener() {
        if (chatMessagesContainer != null) {
            // Ajouter un écouteur de redimensionnement pour ajuster la largeur des messages
            chatMessagesContainer.widthProperty().addListener((obs, oldVal, newVal) -> {
                // Parcourir tous les messages et ajuster leur largeur maximale
                for (Node node : chatMessagesContainer.getChildren()) {
                    if (node instanceof HBox) {
                        HBox messageRow = (HBox) node;
                        for (Node child : messageRow.getChildren()) {
                            if (child instanceof VBox) {
                                VBox messageContainer = (VBox) child;
                                messageContainer.setMaxWidth(newVal.doubleValue() * 0.7);
                            }
                        }
                    }
                }
            });
        }
    }

    /**
     * Teste la connexion à l'API Cohere
     */
    private void testCohereConnection() {
        // Tester la connexion à l'API Cohere
        new Thread(() -> {
            try {
                String testResponse = CohereClient.askCohere("Bonjour, comment ça va ?");
                System.out.println("Test de connexion à l'API Cohere réussi : " + testResponse);

                // Afficher un message de succès dans le chatbot
                Platform.runLater(() -> {
                    addBotMessage("Connexion à l'API Cohere établie avec succès. Vous pouvez maintenant poser des questions sur les événements.");
                });
            } catch (Exception e) {
                System.err.println("Erreur lors du test de connexion à l'API Cohere : " + e.getMessage());
                e.printStackTrace();

                // Afficher un message d'erreur dans le chatbot
                Platform.runLater(() -> {
                    addBotMessage("Impossible de se connecter à l'API Cohere. Certaines fonctionnalités peuvent ne pas être disponibles.");
                });
            }
        }).start();
    }

    /**
     * Bascule l'affichage du chatbot (ouvert/fermé)
     */
    @FXML
    private void toggleChatbot() {
        System.out.println("toggleChatbot appelé");

        // Vérification simple des composants
        if (chatbotContainer == null || chatToggleButton == null) {
            System.err.println("Erreur: chatbotContainer ou chatToggleButton est null");
            return;
        }

        // Si le chatbot est visible, le cacher
        if (chatbotContainer.isVisible()) {
            System.out.println("Fermeture du chatbot");
            chatbotContainer.setVisible(false);
            chatToggleButton.setVisible(true);

            // S'assurer que le bouton est cliquable
            chatToggleButton.setMouseTransparent(false);
            chatToggleButton.setPickOnBounds(true);
        } else {
            // Sinon, l'afficher
            System.out.println("Ouverture du chatbot");
            chatbotContainer.setVisible(true);
            chatToggleButton.setVisible(false);

            // S'assurer que le conteneur est cliquable
            chatbotContainer.setMouseTransparent(false);
            chatbotContainer.setPickOnBounds(true);

            // Donner le focus au champ de saisie
            if (chatInputField != null) {
                chatInputField.requestFocus();
            }

            // Faire défiler vers le bas pour voir les derniers messages
            scrollToBottom();
        }
    }

    @FXML
    public void showMainView() {
        backButton.setVisible(false);
        loadEvents();
    }

    @FXML
    private void createNewEvent() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventForm.fxml"));
            Parent formRoot = loader.load();

            // Le contrôleur est maintenant EventFormController, pas EventController
            EventFormController controller = loader.getController();

            // Pas besoin d'appeler setEvent car EventFormController gère déjà la création d'un nouvel événement
            // en mode non-édition par défaut

            Stage stage = (Stage) root.getScene().getWindow();
            Scene currentScene = root.getScene();
            Scene formScene = new Scene(formRoot, currentScene.getWidth(), currentScene.getHeight());
            // Assurez-vous que les styles CSS sont chargés
            formScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(formScene);
            stage.setTitle("Créer un Événement");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de création d'événement : " + e.getMessage());
        }
    }

    @FXML
    private void refreshEvents() {
        loadEvents();
    }

    /**
     * Met à jour le compteur d'événements
     * @param count Le nombre d'événements
     */
    private void updateEventCount(int count) {
        if (eventCountLabel != null) {
            if (count == 0) {
                eventCountLabel.setText("Aucun événement");
            } else if (count == 1) {
                eventCountLabel.setText("1 événement");
            } else {
                eventCountLabel.setText(count + " événements");
            }
        }
    }

    /**
     * Affiche une boîte de dialogue d'alerte
     * @param type Le type d'alerte
     * @param title Le titre de l'alerte
     * @param message Le message à afficher
     */
    protected void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * Affiche une boîte de dialogue d'alerte d'information
     * @param title Le titre de l'alerte
     * @param message Le message à afficher
     */
    protected void showAlert(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * Formate une date pour l'affichage
     * @param date La date à formater
     * @return La date formatée en chaîne de caractères
     */
    private String formatDate(Date date) {
        if (date == null) {
            return "Date non définie";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        return sdf.format(date);
    }

    /**
     * Affiche les détails d'un événement
     * @param event L'événement à afficher
     */
    private void showEventDetails(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventDetails.fxml"));
            Parent root = loader.load();

            // Utiliser Object pour éviter l'erreur de compilation
            Object controller = loader.getController();

            // Utiliser la réflexion pour appeler les méthodes si elles existent
            try {
                java.lang.reflect.Method setEventMethod = controller.getClass().getMethod("setEvent", Event.class);
                setEventMethod.invoke(controller, event);

                java.lang.reflect.Method setCurrentUserMethod = controller.getClass().getMethod("setCurrentUser", User.class);
                setCurrentUserMethod.invoke(controller, currentUser);
            } catch (Exception ex) {
                System.err.println("Erreur lors de la configuration du contrôleur : " + ex.getMessage());
            }

            Stage stage = new Stage();
            stage.setTitle("Détails de l'événement");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'afficher les détails de l'événement : " + e.getMessage());
        }
    }

    /**
     * Permet à un utilisateur de participer à un événement
     * @param event L'événement auquel participer
     */
    private void participateInEvent(Event event) {
        if (currentUser == null) {
            showAlert("Attention", "Vous devez être connecté pour participer à un événement");
            return;
        }

        try {
            // Vérifier si l'utilisateur est un apprenant
            if (currentUser.getRole() == null || !currentUser.getRole().equals("apprenant")) {
                showAlert("Attention", "Seuls les apprenants peuvent participer aux événements");
                return;
            }

            // Vérifier si l'utilisateur participe déjà à l'événement
            if (participationService.isUserParticipating(currentUser.getId(), event.getId())) {
                showAlert("Information", "Vous participez déjà à cet événement");
                return;
            }

            // Créer une nouvelle participation
            Participation participation = new Participation();

            // Utiliser les setters disponibles
            try {
                // Essayer d'utiliser setIdUser ou setUser_id selon ce qui est disponible
                try {
                    java.lang.reflect.Method setIdUserMethod = participation.getClass().getMethod("setIdUser", int.class);
                    setIdUserMethod.invoke(participation, currentUser.getId());
                } catch (NoSuchMethodException e) {
                    try {
                        java.lang.reflect.Method setUserIdMethod = participation.getClass().getMethod("setUser_id", int.class);
                        setUserIdMethod.invoke(participation, currentUser.getId());
                    } catch (NoSuchMethodException e2) {
                        System.err.println("Aucune méthode pour définir l'ID utilisateur n'a été trouvée");
                    }
                }

                // Essayer d'utiliser setIdEvent ou setEvent_id selon ce qui est disponible
                try {
                    java.lang.reflect.Method setIdEventMethod = participation.getClass().getMethod("setIdEvent", int.class);
                    setIdEventMethod.invoke(participation, event.getId());
                } catch (NoSuchMethodException e) {
                    try {
                        java.lang.reflect.Method setEventIdMethod = participation.getClass().getMethod("setEvent_id", int.class);
                        setEventIdMethod.invoke(participation, event.getId());
                    } catch (NoSuchMethodException e2) {
                        System.err.println("Aucune méthode pour définir l'ID événement n'a été trouvée");
                    }
                }

                // Essayer de définir la date de participation
                try {
                    java.lang.reflect.Method setDateParticipationMethod = participation.getClass().getMethod("setDateParticipation", Date.class);
                    setDateParticipationMethod.invoke(participation, new Date());
                } catch (NoSuchMethodException e) {
                    System.err.println("La méthode setDateParticipation n'a pas été trouvée");
                }
            } catch (Exception e) {
                System.err.println("Erreur lors de la configuration de la participation : " + e.getMessage());
                e.printStackTrace();
            }

            // Enregistrer la participation en utilisant la réflexion pour trouver la bonne méthode
            try {
                java.lang.reflect.Method addMethod = participationService.getClass().getMethod("add", Participation.class);
                addMethod.invoke(participationService, participation);
            } catch (NoSuchMethodException e) {
                try {
                    java.lang.reflect.Method createMethod = participationService.getClass().getMethod("create", Participation.class);
                    createMethod.invoke(participationService, participation);
                } catch (NoSuchMethodException e2) {
                    try {
                        java.lang.reflect.Method saveMethod = participationService.getClass().getMethod("save", Participation.class);
                        saveMethod.invoke(participationService, participation);
                    } catch (NoSuchMethodException e3) {
                        System.err.println("Aucune méthode pour ajouter une participation n'a été trouvée");
                    }
                }
            } catch (Exception e) {
                System.err.println("Erreur lors de l'ajout de la participation : " + e.getMessage());
                e.printStackTrace();
            }

            showAlert("Succès", "Vous participez maintenant à l'événement : " + event.getTitre());

            // Rafraîchir la liste des événements
            loadEvents();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de participer à l'événement : " + e.getMessage());
        }
    }

    /**
     * Envoie un message au chatbot
     */
    @FXML
    private void sendChatMessage() {
        String userMessage = chatInputField.getText().trim();
        if (userMessage.isEmpty()) {
            return;
        }

        // Désactiver le champ de saisie pendant le traitement
        chatInputField.setDisable(true);

        // Ajouter le message de l'utilisateur à la conversation
        addUserMessage(userMessage);

        // Effacer le champ de saisie
        chatInputField.clear();

        // Créer un conteneur pour le message de chargement
        HBox loadingRow = new HBox();
        loadingRow.setMaxWidth(Double.MAX_VALUE);
        loadingRow.setAlignment(Pos.CENTER_LEFT);

        // Créer un VBox pour contenir le message de chargement
        VBox loadingContainer = new VBox(5);
        loadingContainer.setMaxWidth(chatMessagesContainer.getWidth() * 0.7);
        loadingContainer.setAlignment(Pos.CENTER_LEFT);

        // Créer le label pour le message de chargement
        Label loadingLabel = new Label("En train de réfléchir...");
        loadingLabel.getStyleClass().add("bot-message");
        loadingLabel.setMaxWidth(Double.MAX_VALUE);

        // Ajouter le message de chargement au conteneur
        loadingContainer.getChildren().add(loadingLabel);

        // Ajouter le conteneur de message à la ligne
        loadingRow.getChildren().add(loadingContainer);

        // Ajouter l'indicateur de chargement à la conversation
        chatMessagesContainer.getChildren().add(loadingRow);

        // Faire défiler vers le bas
        scrollToBottom();

        // Générer le prompt pour l'API Cohere
        List<Event> events = eventService.getAllEvents();
        String prompt = CohereClient.generateEventPrompt(userMessage, events);

        // Appeler l'API Cohere de manière asynchrone
        CompletableFuture<String> future = CohereClient.askCohereAsync(prompt);
        future.thenAccept(response -> {
            // Exécuter sur le thread JavaFX
            Platform.runLater(() -> {
                // Supprimer l'indicateur de chargement
                chatMessagesContainer.getChildren().remove(loadingRow);

                // Vérifier si la réponse contient un message d'erreur
                if (response.contains("Désolé, je n'ai pas pu") || response.contains("Erreur")) {
                    // Afficher un message d'erreur plus convivial
                    addBotMessage("Je rencontre des difficultés pour répondre à votre question. Essayez de reformuler ou posez une autre question sur les événements disponibles.");
                } else {
                    // Ajouter la réponse du chatbot
                    addBotMessage(response);
                }

                // Réactiver le champ de saisie
                chatInputField.setDisable(false);
                chatInputField.requestFocus();
            });
        }).exceptionally(ex -> {
            // En cas d'erreur, afficher un message d'erreur
            Platform.runLater(() -> {
                // Supprimer l'indicateur de chargement
                chatMessagesContainer.getChildren().remove(loadingRow);

                // Ajouter un message d'erreur
                addBotMessage("Désolé, je n'ai pas pu traiter votre demande. Veuillez réessayer plus tard.");
                System.err.println("Erreur lors de l'appel à l'API Gemini : " + ex.getMessage());
                ex.printStackTrace();

                // Réactiver le champ de saisie
                chatInputField.setDisable(false);
                chatInputField.requestFocus();
            });
            return null;
        });
    }

    /**
     * Ajoute un message de l'utilisateur à la conversation
     * @param message Le message à ajouter
     */
    private void addUserMessage(String message) {
        // Créer un conteneur pour le message de l'utilisateur
        HBox messageRow = new HBox();
        messageRow.setMaxWidth(Double.MAX_VALUE);
        messageRow.setAlignment(Pos.CENTER_RIGHT);

        // Créer un VBox pour contenir le message et l'horodatage
        VBox messageContainer = new VBox(5);
        messageContainer.setMaxWidth(chatMessagesContainer.getWidth() * 0.7);
        messageContainer.setAlignment(Pos.CENTER_RIGHT);

        // Créer le label pour le message
        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("user-message");
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        // Créer le label pour l'horodatage
        Label timestamp = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        timestamp.getStyleClass().add("timestamp");
        timestamp.setAlignment(Pos.CENTER_RIGHT);

        // Ajouter le message et l'horodatage au conteneur
        messageContainer.getChildren().addAll(messageLabel, timestamp);

        // Ajouter le conteneur de message à la ligne
        messageRow.getChildren().add(messageContainer);

        // Ajouter la ligne à la conversation
        chatMessagesContainer.getChildren().add(messageRow);

        // Faire défiler vers le bas
        scrollToBottom();
    }

    /**
     * Ajoute un message du bot à la conversation
     * @param message Le message à ajouter
     */
    private void addBotMessage(String message) {
        // Créer un conteneur pour le message du bot
        HBox messageRow = new HBox();
        messageRow.setMaxWidth(Double.MAX_VALUE);
        messageRow.setAlignment(Pos.CENTER_LEFT);

        // Créer un VBox pour contenir le message et l'horodatage
        VBox messageContainer = new VBox(5);
        messageContainer.setMaxWidth(chatMessagesContainer.getWidth() * 0.7);
        messageContainer.setAlignment(Pos.CENTER_LEFT);

        // Créer le label pour le message
        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("bot-message");
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        // Créer le label pour l'horodatage
        Label timestamp = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        timestamp.getStyleClass().add("timestamp");
        timestamp.setAlignment(Pos.CENTER_LEFT);

        // Ajouter le message et l'horodatage au conteneur
        messageContainer.getChildren().addAll(messageLabel, timestamp);

        // Ajouter le conteneur de message à la ligne
        messageRow.getChildren().add(messageContainer);

        // Ajouter la ligne à la conversation
        chatMessagesContainer.getChildren().add(messageRow);

        // Faire défiler vers le bas
        scrollToBottom();
    }

    /**
     * Fait défiler la conversation vers le bas
     */
    private void scrollToBottom() {
        chatScrollPane.applyCss();
        chatScrollPane.layout();
        chatScrollPane.setVvalue(1.0);
    }

    @FXML
    private void filterEvents() {
        currentSearchText = searchField.getText().toLowerCase();
        updateEventDisplay();
    }

    @FXML
    private void sortEvents() {
        updateEventDisplay();
    }

    protected void loadEvents() {
        try {
            allEvents = eventService.getAllEvents();
            updateEventDisplay();
        } catch (Exception e) {
            e.printStackTrace();
            eventContainer.getChildren().clear();
            Label errorLabel = new Label("Erreur lors du chargement des événements : " + e.getMessage());
            errorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #888888; -fx-font-style: italic;");
            eventContainer.getChildren().add(errorLabel);
        }
    }

    private void updateEventDisplay() {
        eventContainer.getChildren().clear();

        // Apply search filter
        List<Event> filteredEvents = allEvents.stream()
                .filter(event -> event.getTitre().toLowerCase().contains(currentSearchText))
                .collect(Collectors.toList());

        // Mettre à jour le compteur d'événements
        updateEventCount(filteredEvents.size());

        // Apply sorting
        String sortOption = sortComboBox.getValue();
        if (sortOption != null) {
            switch (sortOption) {
                case "Date (Plus récent d'abord)":
                    filteredEvents.sort(Comparator.comparing(Event::getDateDebut).reversed());
                    break;
                case "Date (Plus ancien d'abord)":
                    filteredEvents.sort(Comparator.comparing(Event::getDateDebut));
                    break;
                case "Titre (A-Z)":
                    filteredEvents.sort(Comparator.comparing(Event::getTitre));
                    break;
                case "Titre (Z-A)":
                    filteredEvents.sort(Comparator.comparing(Event::getTitre).reversed());
                    break;
            }
        }

        // Display the events
        if (filteredEvents.isEmpty()) {
            Label noEventsLabel = new Label(currentSearchText.isEmpty() ? "Aucun événement trouvé. Ajoutez-en un !" : "Aucun événement trouvé pour cette recherche.");
            noEventsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #888888; -fx-font-style: italic;");
            eventContainer.getChildren().add(noEventsLabel);
        } else {
            for (Event event : filteredEvents) {
                eventContainer.getChildren().add(createEventCard(event));
            }
        }
    }



    protected HBox createEventCard(Event event) {
        HBox card = new HBox(20);
        card.getStyleClass().add("event-card");
        card.setOpacity(0);

        // Fade-in animation
        FadeTransition fade = new FadeTransition(Duration.millis(500), card);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        // Event Image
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
                    System.out.println("Image chargée depuis le chemin absolu: " + imageFile.getAbsolutePath());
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
                            System.out.println("Image chargée depuis le chemin relatif: " + relativeFile.getAbsolutePath());
                        } else {
                            // Essayer avec le chemin complet stocké dans la base de données
                            File directFile = new File(event.getImage());
                            if (directFile.exists()) {
                                Image image = new Image(directFile.toURI().toString());
                                eventImageView.setImage(image);
                                System.out.println("Image chargée depuis le chemin direct: " + directFile.getAbsolutePath());
                            } else {
                                System.err.println("Image introuvable, utilisation de l'image par défaut. Chemins essayés: \n" +
                                        "1. " + imageFile.getAbsolutePath() + "\n" +
                                        "2. " + relativeFile.getAbsolutePath() + "\n" +
                                        "3. " + directFile.getAbsolutePath());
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
        likesContainer.setOpacity(0); // Initialement invisible

        // Compteur de likes
        HBox likesBox = new HBox(5);
        likesBox.setAlignment(javafx.geometry.Pos.CENTER);
        Label likesIcon = new Label("\u2764"); // Symbole de cœur
        likesIcon.getStyleClass().add("likes-icon");
        Label likesCount = new Label(String.valueOf(event.getLikes()));
        likesCount.getStyleClass().add("like-count");
        likesBox.getChildren().addAll(likesIcon, likesCount);

        // Compteur de dislikes
        HBox dislikesBox = new HBox(5);
        dislikesBox.setAlignment(javafx.geometry.Pos.CENTER);
        Label dislikesIcon = new Label("\u2716"); // Symbole X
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

        // Bouton pour voir les détails
        Button viewDetailsButton = new Button("Voir Détails");
        viewDetailsButton.getStyleClass().add("button");
        viewDetailsButton.setTooltip(new Tooltip("Voir les détails de cet événement"));
        viewDetailsButton.setOnAction(e -> openEventDetailsWindow(event));

        // Ajouter le bouton "Participer" pour les apprenants
        Button participateButton = new Button();
        participateButton.getStyleClass().add("participate-button");

        // Vérifier si l'utilisateur participe déjà à cet événement
        boolean isParticipating = false;
        if (currentUser != null) {
            isParticipating = participationService.isParticipating(currentUser.getId(), event.getId());
        }

        // Mettre à jour le texte et le style du bouton en fonction de la participation
        if (isParticipating) {
            participateButton.setText("Ne plus participer");
            participateButton.getStyleClass().add("cancel-participation-button");
        } else {
            participateButton.setText("Participer");
            participateButton.getStyleClass().add("confirm-participation-button");
        }

        // Ajouter l'action au bouton de participation
        participateButton.setOnAction(e -> {
            if (currentUser == null) {
                showAlert("Erreur", "Vous devez être connecté pour participer à un événement.");
                return;
            }

            boolean participating = participationService.isParticipating(currentUser.getId(), event.getId());

            if (participating) {
                // Annuler la participation
                boolean success = participationService.removeParticipation(currentUser.getId(), event.getId());
                if (success) {
                    showAlert("Succès", "Vous ne participez plus à cet événement.");
                    participateButton.setText("Participer");
                    participateButton.getStyleClass().removeAll("cancel-participation-button");
                    participateButton.getStyleClass().add("confirm-participation-button");
                } else {
                    showAlert("Erreur", "Impossible d'annuler votre participation.");
                }
            } else {
                // Ajouter la participation
                Participation participation = new Participation(currentUser.getId(), event.getId());
                // Le constructeur initialise déjà dateParticipation avec LocalDateTime.now()

                boolean success = participationService.addParticipation(participation);
                if (success) {
                    showAlert("Succès", "Vous participez maintenant à cet événement.");
                    participateButton.setText("Ne plus participer");
                    participateButton.getStyleClass().removeAll("confirm-participation-button");
                    participateButton.getStyleClass().add("cancel-participation-button");
                } else {
                    showAlert("Erreur", "Impossible d'ajouter votre participation.");
                }
            }
        });

        // Ajouter les boutons appropriés en fonction du rôle de l'utilisateur
        if (currentUser != null && currentUser.getRoles() != null && currentUser.getRoles().contains("ROLE_ADMIN")) {
            // Boutons d'administration pour les administrateurs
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

            buttonBox.getChildren().addAll(viewDetailsButton, modifyButton, deleteButton);
        } else if (currentUser != null && currentUser.getRoles() != null && currentUser.getRoles().contains("ROLE_APPRENANT")) {
            // Boutons pour les apprenants
            buttonBox.getChildren().addAll(viewDetailsButton, participateButton);
        } else {
            // Boutons pour les utilisateurs non connectés ou autres rôles
            buttonBox.getChildren().add(viewDetailsButton);
        }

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

        // Add click handler for viewing details
        card.setOnMouseClicked(e -> openEventDetailsWindow(event));

        return card;
    }

    protected void openEventFormForEditing(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventForm.fxml"));
            Parent formRoot = loader.load();

            // Le contrôleur est maintenant EventFormController, pas EventController
            EventFormController controller = loader.getController();
            controller.setEditMode(event); // Utiliser setEditMode au lieu de setEvent

            Scene currentScene = root.getScene();
            Stage stage = (Stage) currentScene.getWindow();
            Scene formScene = new Scene(formRoot, currentScene.getWidth(), currentScene.getHeight());
            formScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(formScene);
            stage.setTitle("Modifier l'Événement");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de modification d'événement : " + e.getMessage());
        }
    }

    protected void openEventDetailsWindow(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventDetails.fxml"));
            Parent detailsRoot = loader.load();
            EventController controller = loader.getController();
            controller.setEvent(event); // Ensure event is passed
            Scene currentScene = root.getScene();
            Stage stage = (Stage) currentScene.getWindow();
            Scene detailsScene = new Scene(detailsRoot, currentScene.getWidth(), currentScene.getHeight());
            detailsScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setScene(detailsScene);
            stage.setTitle("Détails de l'Événement");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les détails de l'événement : " + e.getMessage());
        }
    }



    /**
     * Gère la déconnexion de l'utilisateur
     */
    @FXML
    private void handleLogout() {
        // Vider la session
        SessionManager.clearSession();

        try {
            // Rediriger vers la page de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent loginRoot = loader.load();

            Scene loginScene = new Scene(loginRoot);
            loginScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

            Stage stage = (Stage) root.getScene().getWindow();
            stage.setScene(loginScene);
            stage.setTitle("Connexion");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de connexion : " + e.getMessage());
        }
    }
}