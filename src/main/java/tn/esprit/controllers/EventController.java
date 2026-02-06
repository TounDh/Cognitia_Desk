package tn.esprit.controllers;


import javafx.geometry.Insets;
import tn.esprit.models.Event;
import tn.esprit.models.Commentaire;
import tn.esprit.models.EventReaction;
import tn.esprit.models.EventReaction.ReactionType;
import tn.esprit.models.User;
import tn.esprit.models.CommentReport;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import tn.esprit.services.EventService;
import tn.esprit.services.CommentaireService;
import tn.esprit.services.EventReactionService;
import tn.esprit.services.CommentReportService;
import tn.esprit.services.SessionManager;
import tn.esprit.utils.BadWordFilter;



import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class EventController {
    private Event event;
    private User currentUser;
    private final EventService eventService = new EventService();
    private final CommentaireService commentaireService = new CommentaireService();
    private final EventReactionService reactionService = new EventReactionService();
    private final CommentReportService reportService = new CommentReportService();

    @FXML private ImageView logoImage;
    @FXML private GridPane eventDetails;
    @FXML private VBox commentsPanel;
    @FXML private Label commentsLabel;
    @FXML private ListView<Commentaire> commentsListView;
    @FXML private VBox commentForm;
    @FXML private TextField commentTitleField;
    @FXML private TextArea commentContentArea;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private TextField lieuField;
    @FXML private TextField typeField;
    @FXML private Button uploadImageButton;
    @FXML private ImageView imagePreview;
    @FXML private Label formTitle;
    @FXML private Button likeButton;
    @FXML private Button dislikeButton;
    @FXML private Label likeCountLabel;
    @FXML private Label dislikeCountLabel;
    @FXML private Button shareButton;

    private File selectedImageFile;

    public void setEvent(Event event) {
        this.event = event;
        if (event != null) {
            if (titleField != null) {
                populateFields();
                formTitle.setText(event.getId() != 0 ? "Modifier un Événement" : "Créer un Événement");
            }
            if (eventDetails != null) {
                showEventDetails();
            }
            updateLikeDislikeCounts();
            updateReactionButtons();
        }
    }

    private void populateFields() {
        // Existing populateFields method (unchanged)
        if (event != null) {
            titleField.setText(event.getTitre());
            descriptionField.setText(event.getDescription());
            if (event.getDateDebut() != null) {
                dateDebutPicker.setValue(event.getDateDebut().toLocalDateTime().toLocalDate());
            }
            if (event.getDateFin() != null) {
                dateFinPicker.setValue(event.getDateFin().toLocalDateTime().toLocalDate());
            }
            lieuField.setText(event.getLieu());
            typeField.setText(event.getType());
            if (event.getImage() != null && !event.getImage().isEmpty()) {
                try {
                    File imageFile = new File("src/main/resources/" + event.getImage());
                    if (imageFile.exists()) {
                        Image image = new Image(imageFile.toURI().toString());
                        imagePreview.setImage(image);
                    } else {
                        System.err.println("Image file not found: " + imageFile.getAbsolutePath());
                        imagePreview.setImage(null);
                    }
                } catch (Exception e) {
                    System.err.println("Error loading image for preview: " + e.getMessage());
                    imagePreview.setImage(null);
                }
            }
        }
    }

    @FXML
    private void saveEvent() {
        // Existing saveEvent method (unchanged)
        String titre = titleField.getText().trim();
        String description = descriptionField.getText().trim();
        LocalDate dateDebut = dateDebutPicker.getValue();
        LocalDate dateFin = dateFinPicker.getValue();
        String lieu = lieuField.getText().trim();
        String type = typeField.getText().trim();

        if (titre.isEmpty() || description.isEmpty() || dateDebut == null || dateFin == null || lieu.isEmpty() || type.isEmpty()) {
            showAlert("Erreur", "Tous les champs doivent être remplis !");
            return;
        }
        if (!Character.isUpperCase(titre.charAt(0))) {
            showAlert("Erreur", "Le titre doit commencer par une lettre majuscule !");
            return;
        }
        if (dateDebut.isAfter(dateFin)) {
            showAlert("Erreur", "La date de début doit être avant la date de fin !");
            return;
        }

        Event newEvent = (event != null) ? event : new Event();
        newEvent.setTitre(titre);
        newEvent.setDescription(description);
        newEvent.setDateDebut(Timestamp.valueOf(dateDebut.atStartOfDay()));
        newEvent.setDateFin(Timestamp.valueOf(dateFin.atStartOfDay()));
        newEvent.setLieu(lieu);
        newEvent.setType(type);

        String imagePath = handleImageUpload(newEvent);
        newEvent.setImage(imagePath);

        int eventId;
        if (event != null && event.getId() != 0) {
            eventService.updateEvent(newEvent);
            eventId = newEvent.getId();
        } else {
            eventId = eventService.addEventAndGetId(newEvent);
        }

        if (eventId != -1) {
            showAlert("Succès", "Événement " + (event != null && event.getId() != 0 ? "modifié" : "ajouté") + " avec succès !");
            navigateToEventList();
            clearForm();
        } else {
            showAlert("Erreur", "Erreur lors de la création de l'événement.");
        }
    }

    @FXML
    private void uploadImage() {
        // Existing uploadImage method (unchanged)
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        Stage stage = (Stage) titleField.getScene().getWindow();
        selectedImageFile = fileChooser.showOpenDialog(stage);

        if (selectedImageFile != null) {
            try {
                Image image = new Image(selectedImageFile.toURI().toString());
                imagePreview.setImage(image);
                showAlert("Succès", "Image sélectionnée avec succès !");
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Erreur lors de la prévisualisation de l'image : " + e.getMessage());
            }
        }
    }

    private String handleImageUpload(Event event) {
        // Existing handleImageUpload method (unchanged)
        if (selectedImageFile != null) {
            try {
                String targetDir = "src/main/resources/images/";
                File targetDirectory = new File(targetDir);
                if (!targetDirectory.exists()) {
                    targetDirectory.mkdirs();
                }

                String uniqueFileName;
                if (event.getId() != 0) {
                    uniqueFileName = event.getId() + "_" + selectedImageFile.getName();
                } else {
                    uniqueFileName = UUID.randomUUID().toString() + "_" + selectedImageFile.getName();
                }
                Path targetPath = new File(targetDir + uniqueFileName).toPath();

                Files.copy(selectedImageFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Image saved to: " + targetPath);

                return "images/" + uniqueFileName;
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Erreur", "Erreur lors du téléchargement de l'image : " + e.getMessage());
                return null;
            }
        } else if (event.getImage() != null && !event.getImage().isEmpty()) {
            return event.getImage();
        }
        return null;
    }

    @FXML
    private void returnToMainView() {
        navigateToEventList();
    }

    private void navigateToEventList() {
        try {
            Stage stage = (Stage) (eventDetails != null ? eventDetails.getScene().getWindow() : titleField.getScene().getWindow());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventList.fxml"));
            Parent mainRoot = loader.load();
            Scene currentScene = stage.getScene();
            Scene mainScene = new Scene(mainRoot, currentScene.getWidth(), currentScene.getHeight());
            mainScene.getStylesheets().addAll(currentScene.getStylesheets());
            stage.setScene(mainScene);
            stage.setTitle("Gestion des Événements");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de revenir à la liste principale : " + e.getMessage());
        }
    }

    private void clearForm() {
        // Existing clearForm method (unchanged)
        titleField.clear();
        descriptionField.clear();
        dateDebutPicker.setValue(null);
        dateFinPicker.setValue(null);
        lieuField.clear();
        typeField.clear();
        imagePreview.setImage(null);
        selectedImageFile = null;
        if (event != null) {
            event.setImage(null);
        }
    }

    protected void showAlert(String title, String message) {
        Alert alert = new Alert(title.equals("Erreur") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }

    /**
     * Affiche une alerte avec un type spécifique
     * @param type Le type d'alerte
     * @param title Le titre de l'alerte
     * @param message Le message de l'alerte
     */
    protected void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }

    /**
     * Vérifie si une chaîne contient des émojis
     * @param text Le texte à vérifier
     * @return true si le texte contient des émojis, false sinon
     */
    private boolean containsEmoji(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        // Vérifier la présence de codes d'échappement Unicode
        if (text.contains("\\u")) {
            return true;
        }

        // Vérifier la présence de caractères emoji
        for (int i = 0; i < text.length(); i++) {
            int type = Character.getType(text.charAt(i));
            // Les émojis sont généralement de type OTHER_SYMBOL ou OTHER_PUNCTUATION
            if (type == Character.OTHER_SYMBOL || type == Character.OTHER_PUNCTUATION) {
                return true;
            }
        }

        return false;
    }

    /**
     * Affiche une boîte de dialogue pour signaler un commentaire
     * @param commentaire Le commentaire à signaler
     */
    private void showReportDialog(Commentaire commentaire) {
        if (currentUser == null) {
            showAlert("Erreur", "Vous devez être connecté pour signaler un commentaire.");
            return;
        }

        // Vérifier si l'utilisateur a déjà signalé ce commentaire
        if (reportService.hasUserReportedComment(currentUser.getId(), commentaire.getId())) {
            showAlert("Information", "Vous avez déjà signalé ce commentaire.");
            return;
        }

        // Créer la boîte de dialogue
        Dialog<CommentReport> dialog = new Dialog<>();
        dialog.setTitle("Signaler un commentaire");
        dialog.setHeaderText("Pourquoi souhaitez-vous signaler ce commentaire ?");

        // Configurer les boutons
        ButtonType signalButtonType = new ButtonType("Signaler", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(signalButtonType, ButtonType.CANCEL);

        // Créer le contenu de la boîte de dialogue
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<String> reasonComboBox = new ComboBox<>();
        reasonComboBox.getItems().addAll(
                "Contenu inapproprié",
                "Harcèlement",
                "Spam",
                "Fausse information",
                "Autre");
        reasonComboBox.setValue("Contenu inapproprié");

        TextArea detailsTextArea = new TextArea();
        detailsTextArea.setPromptText("Détails supplémentaires (facultatif)");
        detailsTextArea.setPrefRowCount(5);

        grid.add(new Label("Raison :"), 0, 0);
        grid.add(reasonComboBox, 1, 0);
        grid.add(new Label("Détails :"), 0, 1);
        grid.add(detailsTextArea, 1, 1);

        dialog.getDialogPane().setContent(grid);

        // Convertir le résultat en CommentReport lorsque le bouton Signaler est cliqué
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == signalButtonType) {
                CommentReport report = new CommentReport(
                        commentaire.getId(),
                        currentUser.getId(),
                        reasonComboBox.getValue(),
                        detailsTextArea.getText());
                return report;
            }
            return null;
        });

        // Afficher la boîte de dialogue et traiter le résultat
        Optional<CommentReport> result = dialog.showAndWait();
        result.ifPresent(report -> {
            boolean success = reportService.addReport(report);
            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Le commentaire a été signalé avec succès.");
            } else {
                showAlert("Erreur", "Impossible de signaler le commentaire.");
            }
        });
    }

    @FXML
    public void showEventDetails() {
        if (event == null) {
            showAlert("Erreur", "Aucun événement sélectionné.");
            return;
        }

        Event refreshedEvent = eventService.getEventById(event.getId());
        if (refreshedEvent == null) {
            showAlert("Erreur", "Événement introuvable dans la base de données.");
            return;
        }
        this.event = refreshedEvent;

        eventDetails.getChildren().clear();

        Label titleLabel = new Label("Titre:");
        titleLabel.getStyleClass().add("header-label");
        Label titleValue = new Label(event.getTitre());
        titleValue.getStyleClass().add("label");
        eventDetails.add(titleLabel, 0, 0);
        eventDetails.add(titleValue, 1, 0);

        Label descriptionLabel = new Label("Description:");
        descriptionLabel.getStyleClass().add("label");
        Label descriptionValue = new Label(event.getDescription());
        descriptionValue.getStyleClass().add("label");
        eventDetails.add(descriptionLabel, 0, 1);
        eventDetails.add(descriptionValue, 1, 1);

        Label dateDebutLabel = new Label("Date de début:");
        dateDebutLabel.getStyleClass().add("label");
        Label dateDebutValue = new Label(event.getDateDebut() != null ? new SimpleDateFormat("yyyy-MM-dd").format(event.getDateDebut()) : "N/A");
        dateDebutValue.getStyleClass().add("label");
        eventDetails.add(dateDebutLabel, 0, 2);
        eventDetails.add(dateDebutValue, 1, 2);

        Label dateFinLabel = new Label("Date de fin:");
        dateFinLabel.getStyleClass().add("label");
        Label dateFinValue = new Label(event.getDateFin() != null ? new SimpleDateFormat("yyyy-MM-dd").format(event.getDateFin()) : "N/A");
        dateFinValue.getStyleClass().add("label");
        eventDetails.add(dateFinLabel, 0, 3);
        eventDetails.add(dateFinValue, 1, 3);

        Label lieuLabel = new Label("Lieu:");
        lieuLabel.getStyleClass().add("label");
        Label lieuValue = new Label(event.getLieu());
        lieuValue.getStyleClass().add("label");
        eventDetails.add(lieuLabel, 0, 4);
        eventDetails.add(lieuValue, 1, 4);

        Label typeLabel = new Label("Type:");
        typeLabel.getStyleClass().add("label");
        Label typeValue = new Label(event.getType());
        typeValue.getStyleClass().add("label");
        eventDetails.add(typeLabel, 0, 5);
        eventDetails.add(typeValue, 1, 5);

        Label imageLabel = new Label("Image:");
        imageLabel.getStyleClass().add("label");
        ImageView eventImageView = new ImageView();
        eventImageView.setFitWidth(300);
        eventImageView.setFitHeight(250);
        eventImageView.setPreserveRatio(true);
        if (event.getImage() != null && !event.getImage().isEmpty()) {
            try {
                File imageFile = new File("src/main/resources/" + event.getImage());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    eventImageView.setImage(image);
                } else {
                    eventImageView.setImage(null);
                    System.err.println("Image file not found: " + imageFile.getAbsolutePath());
                }
            } catch (Exception e) {
                System.err.println("Error loading image for event: " + e.getMessage());
                eventImageView.setImage(null);
            }
        }
        eventDetails.add(imageLabel, 0, 6);
        eventDetails.add(eventImageView, 1, 6);

        loadCommentsForEvent();
    }

    private void loadCommentsForEvent() {
        System.out.println("Chargement des commentaires pour l'événement ID: " + event.getId());
        commentsListView.getItems().clear();

        // Définir la factory de cellules avant de charger les éléments
        commentsListView.setCellFactory(lv -> new ListCell<Commentaire>() {
            private final Label titleLabel = new Label();
            private final Label contentLabel = new Label();
            private final Label dateLabel = new Label();
            private final Label adminBadge = new Label("ADMIN");
            private final Label userNameLabel = new Label(); // Nouveau label pour le nom de l'utilisateur
            private final Button reportButton = new Button("Signaler");
            private final HBox titleContainer = new HBox(5);
            private final HBox headerBox = new HBox(10);
            private final HBox actionsBox = new HBox(10);
            private final VBox contentBox = new VBox(8);

            {
                // Configuration des styles
                titleLabel.getStyleClass().add("comment-title");
                contentLabel.getStyleClass().add("comment-content");
                dateLabel.getStyleClass().add("comment-date");
                contentBox.getStyleClass().add("comment-cell");

                // Configuration du badge admin
                adminBadge.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 2 5; " +
                                  "-fx-background-radius: 3; -fx-font-size: 10px; -fx-font-weight: bold;");
                adminBadge.setVisible(false); // Caché par défaut

                // Configuration du label du nom de l'utilisateur
                userNameLabel.getStyleClass().add("user-name-label");
                userNameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");

                // Configuration du conteneur de titre
                titleContainer.setAlignment(Pos.CENTER_LEFT);
                titleContainer.getChildren().add(titleLabel);

                // Configuration du bouton de signalement
                reportButton.getStyleClass().add("report-button");
                reportButton.setVisible(false); // Caché par défaut

                // Configuration du conteneur d'en-tête
                headerBox.getChildren().addAll(userNameLabel, titleContainer, dateLabel);

                // Configuration du conteneur d'actions
                actionsBox.getChildren().add(reportButton);
                actionsBox.setAlignment(Pos.CENTER_RIGHT);

                // Ajouter les éléments au conteneur principal
                contentBox.getChildren().addAll(headerBox, contentLabel, actionsBox);

                // Assurer que le contenu s'adapte à la largeur disponible
                contentLabel.setWrapText(true);
                contentLabel.setMaxWidth(Double.MAX_VALUE);

                // Aligner la date à droite
                HBox.setHgrow(titleContainer, Priority.ALWAYS);
                headerBox.setAlignment(Pos.CENTER_LEFT);

                // Afficher le bouton de signalement au survol
                contentBox.setOnMouseEntered(e -> {
                    if (currentUser != null) {
                        reportButton.setVisible(true);
                    }
                });

                contentBox.setOnMouseExited(e -> {
                    reportButton.setVisible(false);
                });
            }

            @Override
            protected void updateItem(Commentaire commentaire, boolean empty) {
                super.updateItem(commentaire, empty);
                if (empty || commentaire == null) {
                    setText(null);
                    setGraphic(null);
                } else if (commentaire.getEvenementId() == 0) {
                    setText("Aucun commentaire pour cet événement.");
                    setStyle("-fx-font-size: 14px; -fx-text-fill: #888888; -fx-font-style: italic; -fx-padding: 20px;");
                    setGraphic(null);
                } else {
                    // Définir le titre et le contenu
                    titleLabel.setText(commentaire.getTitre());
                    contentLabel.setText(commentaire.getContenu());

                    // Configurer l'action du bouton de signalement
                    reportButton.setOnAction(e -> showReportDialog(commentaire));

                    // Gérer l'affichage du badge admin et du nom de l'utilisateur
                    titleContainer.getChildren().clear();
                    titleContainer.getChildren().add(titleLabel);

                    // Afficher le nom de l'utilisateur
                    String userName = commentaire.getUserName();
                    if (userName != null && !userName.isEmpty()) {
                        userNameLabel.setText(userName + " :");
                        userNameLabel.setVisible(true);
                        System.out.println("Affichage du nom d'utilisateur: " + userName + " pour le commentaire ID: " + commentaire.getId());
                    } else {
                        // Si le nom d'utilisateur n'est pas disponible, afficher un nom par défaut
                        if (commentaire.getUserId() > 0) {
                            userNameLabel.setText("Apprenant " + commentaire.getUserId() + " :");
                            userNameLabel.setVisible(true);
                            System.out.println("Affichage du nom par défaut: Apprenant " + commentaire.getUserId() + " pour le commentaire ID: " + commentaire.getId());
                        } else {
                            userNameLabel.setVisible(false);
                            System.out.println("Nom d'utilisateur non disponible pour le commentaire ID: " + commentaire.getId());
                        }
                    }

                    if (commentaire.isAdmin()) {
                        // Afficher le badge admin et appliquer un effet spécial à la cellule
                        adminBadge.setVisible(true);
                        titleContainer.getChildren().add(adminBadge);
                        contentBox.setStyle("-fx-background-color: #fff8f8; -fx-border-color: #e74c3c; -fx-border-width: 0 0 0 3px;");
                        userNameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c;");
                    } else if (userName != null && commentaire.getUserRole() != null && commentaire.getUserRole().contains("ROLE_APPRENANT")) {
                        // Style spécifique pour les apprenants
                        adminBadge.setVisible(false);
                        contentBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #3498db; -fx-border-width: 0 0 0 3px;");
                        userNameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498db;");
                    } else {
                        // Masquer le badge admin et réinitialiser le style
                        adminBadge.setVisible(false);
                        contentBox.setStyle("");
                        contentBox.getStyleClass().add("comment-cell");
                    }

                    // Formater la date pour une meilleure lisibilité
                    LocalDateTime date = commentaire.getDateActuelle();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
                    dateLabel.setText(date.format(formatter));

                    setGraphic(contentBox);
                    setStyle("-fx-padding: 5px;");
                }
            }
        });

        try {
            List<Commentaire> commentaires = commentaireService.getCommentairesByEventId(event.getId());
            System.out.println("Nombre de commentaires trouvés: " + commentaires.size());

            if (commentaires.isEmpty()) {
                Commentaire placeholder = new Commentaire();
                placeholder.setEvenementId(0);
                commentsListView.getItems().add(placeholder);
            } else {
                commentsListView.getItems().addAll(commentaires);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors du chargement des commentaires : " + e.getMessage());
        }
    }

    @FXML
    protected void addComment() {
        String title = commentTitleField.getText().trim();
        String content = commentContentArea.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            showAlert("Erreur", "Le titre et le contenu du commentaire ne peuvent pas être vides !");
            return;
        }

        // Désactiver les champs pendant le traitement
        commentTitleField.setDisable(true);
        commentContentArea.setDisable(true);

        try {
            // Filtrer les mots inappropriés dans le contenu et le titre
            String filteredContent = BadWordFilter.filterBadWords(content);
            String filteredTitle = BadWordFilter.filterBadWords(title);

            // Afficher les émojis pour débogage
            if (containsEmoji(filteredContent) || containsEmoji(filteredTitle)) {
                System.out.println("Le commentaire contient des émojis :");
                System.out.println("Titre : " + filteredTitle);
                System.out.println("Contenu : " + filteredContent);
            }

            // Vérifier si le contenu ou le titre a été filtré
            boolean contentWasFiltered = !content.equals(filteredContent);
            boolean titleWasFiltered = !title.equals(filteredTitle);
            boolean wasFiltered = contentWasFiltered || titleWasFiltered;

            // Créer le commentaire avec le contenu et le titre filtrés
            Commentaire commentaire = new Commentaire();
            commentaire.setEvenementId(event.getId());
            commentaire.setTitre(filteredTitle);
            commentaire.setContenu(filteredContent);
            commentaire.setDateActuelle(LocalDateTime.now());

            // Associer l'ID de l'utilisateur si connecté
            if (currentUser != null) {
                commentaire.setUserId(currentUser.getId());
                System.out.println("Commentaire associé à l'utilisateur ID: " + currentUser.getId() + ", nom: " + currentUser.getUsername());

                // Pré-remplir les informations de l'utilisateur pour l'affichage immédiat
                commentaire.setUserName(currentUser.getUsername());
                commentaire.setUserRole(currentUser.getRoles());
            } else {
                System.out.println("Aucun utilisateur connecté, le commentaire sera anonyme");
            }

            if (commentaireService.addCommentaire(commentaire)) {
                loadCommentsForEvent();
                commentTitleField.clear();
                commentContentArea.clear();

                if (wasFiltered) {
                    String message = "Commentaire ajouté avec succès ! ";
                    if (contentWasFiltered && titleWasFiltered) {
                        message += "Des mots inappropriés ont été filtrés dans le titre et le contenu.";
                    } else if (titleWasFiltered) {
                        message += "Des mots inappropriés ont été filtrés dans le titre.";
                    } else {
                        message += "Des mots inappropriés ont été filtrés dans le contenu.";
                    }
                    showAlert("Succès", message);
                } else {
                    showAlert("Succès", "Commentaire ajouté avec succès !");
                }
            } else {
                showAlert("Erreur", "Échec de l'ajout du commentaire.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors de l'ajout du commentaire : " + e.getMessage());
        } finally {
            // Réactiver les champs après le traitement
            commentTitleField.setDisable(false);
            commentContentArea.setDisable(false);
        }
    }

    @FXML
    protected void insertEmoji() {
        Stage stage = (Stage) commentContentArea.getScene().getWindow();
        Dialog<String> emojiDialog = EmojiPicker.createEmojiPicker(stage);

        // Utiliser getResult() au lieu de ifPresent() pour éviter les problèmes de type
        java.util.Optional<String> result = emojiDialog.showAndWait();
        if (result.isPresent() && result.get() instanceof String) {
            String emoji = result.get();
            commentContentArea.appendText(emoji);
        }
    }

    @FXML
    public void initialize() {
        // Récupérer l'utilisateur courant
        currentUser = SessionManager.getCurrentUser();

        // Initialiser la table event_reaction si nécessaire
        reactionService.setupEventReactionTable();
    }

    @FXML
    private void likeEvent() {
        if (currentUser == null) {
            showAlert("Erreur", "Vous devez être connecté pour aimer un événement.");
            return;
        }

        if (event == null) {
            showAlert("Erreur", "Aucun événement sélectionné.");
            return;
        }

        // Vérifier si l'utilisateur a déjà réagi à cet événement
        EventReaction existingReaction = reactionService.getReactionByUserAndEvent(currentUser.getId(), event.getId());

        if (existingReaction != null && existingReaction.getReactionType() == ReactionType.LIKE) {
            // Si l'utilisateur a déjà aimé cet événement, supprimer sa réaction
            boolean success = reactionService.removeReaction(currentUser.getId(), event.getId());
            if (success) {
                showAlert("Succès", "Vous n'aimez plus cet événement.");
                event = eventService.getEventById(event.getId());
                updateLikeDislikeCounts();
                updateReactionButtons();
            } else {
                showAlert("Erreur", "Impossible de supprimer votre réaction.");
            }
        } else {
            // Sinon, ajouter une réaction de type LIKE
            EventReaction reaction = new EventReaction(currentUser.getId(), event.getId(), ReactionType.LIKE);
            boolean success = reactionService.addOrUpdateReaction(reaction);
            if (success) {
                showAlert("Succès", "Vous aimez cet événement.");
                event = eventService.getEventById(event.getId());
                updateLikeDislikeCounts();
                updateReactionButtons();
            } else {
                showAlert("Erreur", "Impossible d'ajouter votre réaction.");
            }
        }
    }

    @FXML
    private void dislikeEvent() {
        if (currentUser == null) {
            showAlert("Erreur", "Vous devez être connecté pour ne pas aimer un événement.");
            return;
        }

        if (event == null) {
            showAlert("Erreur", "Aucun événement sélectionné.");
            return;
        }

        // Vérifier si l'utilisateur a déjà réagi à cet événement
        EventReaction existingReaction = reactionService.getReactionByUserAndEvent(currentUser.getId(), event.getId());

        if (existingReaction != null && existingReaction.getReactionType() == ReactionType.DISLIKE) {
            // Si l'utilisateur a déjà disliké cet événement, supprimer sa réaction
            boolean success = reactionService.removeReaction(currentUser.getId(), event.getId());
            if (success) {
                showAlert("Succès", "Vous ne détestez plus cet événement.");
                event = eventService.getEventById(event.getId());
                updateLikeDislikeCounts();
                updateReactionButtons();
            } else {
                showAlert("Erreur", "Impossible de supprimer votre réaction.");
            }
        } else {
            // Sinon, ajouter une réaction de type DISLIKE
            EventReaction reaction = new EventReaction(currentUser.getId(), event.getId(), ReactionType.DISLIKE);
            boolean success = reactionService.addOrUpdateReaction(reaction);
            if (success) {
                showAlert("Succès", "Vous n'aimez pas cet événement.");
                event = eventService.getEventById(event.getId());
                updateLikeDislikeCounts();
                updateReactionButtons();
            } else {
                showAlert("Erreur", "Impossible d'ajouter votre réaction.");
            }
        }
    }

    private void updateLikeDislikeCounts() {
        if (likeCountLabel != null && dislikeCountLabel != null) {
            likeCountLabel.setText(event.getLikes() + " J'aime");
            dislikeCountLabel.setText(event.getDislikes() + " Je n'aime pas");
        }
    }

    private void updateReactionButtons() {
        if (likeButton != null && dislikeButton != null && currentUser != null && event != null) {
            // Vérifier si l'utilisateur a déjà réagi à cet événement
            EventReaction existingReaction = reactionService.getReactionByUserAndEvent(currentUser.getId(), event.getId());

            // Réinitialiser les styles des boutons
            likeButton.getStyleClass().remove("active-like-button");
            dislikeButton.getStyleClass().remove("active-dislike-button");

            // Appliquer le style actif au bouton correspondant à la réaction de l'utilisateur
            if (existingReaction != null) {
                if (existingReaction.getReactionType() == ReactionType.LIKE) {
                    likeButton.getStyleClass().add("active-like-button");
                } else if (existingReaction.getReactionType() == ReactionType.DISLIKE) {
                    dislikeButton.getStyleClass().add("active-dislike-button");
                }
            }
        }
    }

    @FXML
    private void shareToFacebook() {
        String eventUrl = "http://yourapp.com/events/" + event.getId();
        String shareUrl = String.format(
                "https://www.facebook.com/sharer/sharer.php?u=%s&quote=%s",
                java.net.URLEncoder.encode(eventUrl, java.nio.charset.StandardCharsets.UTF_8),
                java.net.URLEncoder.encode(event.getTitre() + ": " + event.getDescription(), java.nio.charset.StandardCharsets.UTF_8)
        );
        try {
            java.awt.Desktop.getDesktop().browse(java.net.URI.create(shareUrl));
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le lien de partage : " + e.getMessage());
        }
    }
}
