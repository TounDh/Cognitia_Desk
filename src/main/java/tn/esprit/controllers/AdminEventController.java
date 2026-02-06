package tn.esprit.controllers;

import javafx.geometry.Insets;
import tn.esprit.models.Event;
import tn.esprit.models.Commentaire;
import tn.esprit.models.Participation;
import java.util.List;
import java.util.stream.Collectors;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import tn.esprit.services.EventService;
import tn.esprit.services.CommentaireService;
import tn.esprit.services.ParticipationService;
import tn.esprit.services.CommentReportService;
import tn.esprit.models.CommentReport;
import tn.esprit.models.CommentReport.ReportStatus;
import tn.esprit.utils.BadWordFilter;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminEventController extends EventController {
    // Interface fonctionnelle pour gérer le retour
    public interface ReturnHandler {
        void onReturn();
    }

    private ReturnHandler returnHandler;
    private boolean adminMode = false;
    private Event currentEvent; // Pour stocker l'événement actuel

    @FXML private Button editButton;
    @FXML private Button deleteButton;

    // Déclaration de nos propres variables pour accéder aux éléments de l'interface
    @FXML private GridPane adminEventDetails;
    @FXML private ListView<Commentaire> adminCommentsListView;
    @FXML private ListView<Participation> participantsListView;
    @FXML private ListView<CommentReport> reportedCommentsListView;
    @FXML private Label likeCountLabel;
    @FXML private Label dislikeCountLabel;
    @FXML private Label participantCountLabel;
    @FXML private Label reportCountLabel;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private TextField commentTitleField;
    @FXML private TextArea commentContentArea;

    // Services
    private final ParticipationService participationService = new ParticipationService();
    private final CommentReportService reportService = new CommentReportService();

    /**
     * Configure l'événement à afficher
     * @param event L'événement à afficher
     */
    public void configureEvent(Event event) {
        this.currentEvent = event;

        // Personnaliser l'interface en fonction du mode administrateur
        if (editButton != null) {
            editButton.setVisible(adminMode);
            editButton.setManaged(adminMode);
        }

        if (deleteButton != null) {
            deleteButton.setVisible(adminMode);
            deleteButton.setManaged(adminMode);
        }
    }

    /**
     * Définit l'événement à afficher (méthode utilisée par AdminEventListController)
     * @param event L'événement à afficher
     */
    public void setEvent(Event event) {
        this.currentEvent = event;

        // Personnaliser l'interface en fonction du mode administrateur
        if (editButton != null) {
            editButton.setVisible(adminMode);
            editButton.setManaged(adminMode);
        }

        if (deleteButton != null) {
            deleteButton.setVisible(adminMode);
            deleteButton.setManaged(adminMode);
        }

        // Mettre à jour les compteurs de likes et dislikes
        updateLikeDislikeCounts();

        // Charger les commentaires
        loadComments();

        // Charger les participants
        loadParticipants();

        // Charger les commentaires signalés
        loadReportedComments();
    }

    /**
     * Active ou désactive le mode administrateur
     * @param adminMode true pour activer le mode administrateur, false sinon
     */
    public void setAdminMode(boolean adminMode) {
        this.adminMode = adminMode;

        // Rendre les boutons d'édition et de suppression visibles uniquement en mode administrateur
        if (editButton != null) {
            editButton.setVisible(adminMode);
            editButton.setManaged(adminMode);
        }

        if (deleteButton != null) {
            deleteButton.setVisible(adminMode);
            deleteButton.setManaged(adminMode);
        }
    }

    /**
     * Définit le gestionnaire de retour
     * @param handler Le gestionnaire de retour
     */
    public void setReturnHandler(ReturnHandler handler) {
        this.returnHandler = handler;
    }

    /**
     * Initialise le contrôleur
     */
    // Déclaration des services pour accéder aux méthodes de la classe parente
    protected EventService eventServiceAdmin;
    protected CommentaireService commentaireServiceAdmin;

    @FXML
    public void initialize() {
        // Initialiser nos propres instances de services
        eventServiceAdmin = new EventService();
        commentaireServiceAdmin = new CommentaireService();

        // Vérifier si la table participation existe et contient des données
        boolean participationTableExists = participationService.checkParticipationTable();
        System.out.println("Table participation existe et contient des données: " + participationTableExists);

        // Récupérer toutes les participations pour déboguer
        List<Participation> allParticipations = participationService.getAllParticipations();
        System.out.println("Nombre total de participations dans la base de données: " + allParticipations.size());

        // Personnaliser la cellule de la liste des commentaires pour ajouter un bouton de suppression
        if (adminCommentsListView != null) {
            adminCommentsListView.setCellFactory(listView -> new CommentListCell());
        }

        // Personnaliser la cellule de la liste des participants
        if (participantsListView != null) {
            participantsListView.setCellFactory(listView -> new ParticipantListCell());
            System.out.println("Factory de cellule configurée pour participantsListView");
        } else {
            System.out.println("participantsListView est null dans initialize()");
        }

        // Personnaliser la cellule de la liste des commentaires signalés
        if (reportedCommentsListView != null) {
            reportedCommentsListView.setCellFactory(listView -> new ReportCell());
            System.out.println("Factory de cellule configurée pour reportedCommentsListView");
        } else {
            System.out.println("reportedCommentsListView est null dans initialize()");
        }

        // Configurer le filtre des commentaires signalés
        if (filterComboBox != null) {
            filterComboBox.getItems().addAll("Tous", "En attente", "Examinés", "Rejetés");
            filterComboBox.setValue("En attente");
            filterComboBox.setOnAction(e -> loadReportedComments());
        }

        // Configurer les boutons d'édition et de suppression en fonction du mode administrateur
        if (editButton != null) {
            editButton.setVisible(adminMode);
            editButton.setManaged(adminMode);
        }

        if (deleteButton != null) {
            deleteButton.setVisible(adminMode);
            deleteButton.setManaged(adminMode);
        }
    }

    /**
     * Retourne à la liste des événements administrateur
     */
    @FXML
    public void returnToAdminEventList() {
        // Si un gestionnaire de retour est défini, l'utiliser
        if (returnHandler != null) {
            returnHandler.onReturn();
            return;
        }

        // Sinon, utiliser le comportement par défaut
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AdminEventList.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

            Stage stage = (Stage) adminEventDetails.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Gestion des Événements");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la liste des événements : " + e.getMessage());
        }
    }

    /**
     * Charge les commentaires de l'événement actuel
     */
    private void loadComments() {
        if (adminCommentsListView != null && currentEvent != null) {
            List<Commentaire> commentaires = commentaireServiceAdmin.getCommentairesByEventId(currentEvent.getId());
            adminCommentsListView.getItems().clear();
            adminCommentsListView.getItems().addAll(commentaires);
        }
    }

    /**
     * Charge les participants de l'événement actuel
     */
    private void loadParticipants() {
        System.out.println("Chargement des participants pour l'événement ID: " + (currentEvent != null ? currentEvent.getId() : "null"));

        if (participantsListView != null && currentEvent != null) {
            // Vérifier si la ListView est correctement initialisée
            System.out.println("participantsListView est initialisé: " + (participantsListView != null));

            List<Participation> participants = participationService.getParticipantsByEventId(currentEvent.getId());
            System.out.println("Nombre de participants récupérés: " + participants.size());

            participantsListView.getItems().clear();
            participantsListView.getItems().addAll(participants);

            // Mettre à jour le compteur de participants
            if (participantCountLabel != null) {
                participantCountLabel.setText(String.valueOf(participants.size()));
                System.out.println("Compteur de participants mis à jour: " + participants.size());
            } else {
                System.out.println("participantCountLabel est null");
            }
        } else {
            System.out.println("participantsListView est null ou currentEvent est null");
        }
    }

    /**
     * Supprime l'événement actuel
     */
    @FXML
    public void deleteEvent() {
        if (currentEvent == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText("Supprimer l'événement");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer cet événement ? Cette action est irréversible.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = eventServiceAdmin.deleteEvent(currentEvent.getId());
                if (success) {
                    showAlert("Succès", "L'événement a été supprimé avec succès.");
                    returnToAdminEventList();
                } else {
                    showAlert("Erreur", "Impossible de supprimer l'événement.");
                }
            }
        });
    }

    /**
     * Ouvre le formulaire d'édition de l'événement
     */
    @FXML
    public void editEvent() {
        if (currentEvent == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EventForm.fxml"));
            Parent root = loader.load();

            EventFormController controller = loader.getController();
            controller.setEditMode(currentEvent);
            controller.setAdminMode(true);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

            Stage stage = (Stage) adminEventDetails.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Modifier l'événement");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le formulaire d'édition : " + e.getMessage());
        }
    }

    /**
     * Supprime un commentaire
     * @param commentaire Le commentaire à supprimer
     */
    private void deleteComment(Commentaire commentaire) {
        if (commentaire == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText("Supprimer le commentaire");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer ce commentaire ? Cette action est irréversible.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = commentaireServiceAdmin.deleteCommentaire(commentaire.getId());
                if (success) {
                    showAlert("Succès", "Le commentaire a été supprimé avec succès.");
                    loadComments(); // Recharger les commentaires
                } else {
                    showAlert("Erreur", "Impossible de supprimer le commentaire.");
                }
            }
        });
    }

    /**
     * Cellule personnalisée pour la liste des commentaires avec un bouton de suppression
     */
    private class CommentListCell extends ListCell<Commentaire> {
        private final HBox content;
        private final Label title;
        private final Label body;
        private final Label date;
        private final Label userName; // Nouveau label pour le nom de l'utilisateur
        private final Button deleteButton;
        private final HBox titleContainer;

        public CommentListCell() {
            content = new HBox(10);
            content.getStyleClass().add("comment-cell");

            VBox textContent = new VBox(5);
            textContent.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(textContent, Priority.ALWAYS);

            title = new Label();
            title.getStyleClass().add("comment-title");

            body = new Label();
            body.getStyleClass().add("comment-content");
            body.setWrapText(true);

            date = new Label();
            date.getStyleClass().add("comment-date");

            // Créer le label pour le nom de l'utilisateur
            userName = new Label();
            userName.getStyleClass().add("user-name-label");
            userName.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");

            // Créer un conteneur pour le titre et le badge admin
            titleContainer = new HBox(5);
            titleContainer.setAlignment(Pos.CENTER_LEFT);
            titleContainer.getChildren().add(title);

            // Ajouter les éléments au conteneur de texte
            textContent.getChildren().addAll(userName, titleContainer, body, date);

            deleteButton = new Button("Supprimer");
            deleteButton.getStyleClass().add("delete-button");
            deleteButton.setVisible(adminMode);

            content.getChildren().addAll(textContent, deleteButton);
            content.setAlignment(Pos.CENTER_LEFT);
        }

        @Override
        protected void updateItem(Commentaire commentaire, boolean empty) {
            super.updateItem(commentaire, empty);

            if (empty || commentaire == null) {
                setGraphic(null);
            } else {
                title.setText(commentaire.getTitre());

                // Ajouter le badge admin si le commentaire a été posté par un administrateur
                titleContainer.getChildren().clear();
                titleContainer.getChildren().add(title);

                // Afficher le nom de l'utilisateur
                String userNameText = commentaire.getUserName();
                if (userNameText != null && !userNameText.isEmpty()) {
                    userName.setText(userNameText + " :");
                    userName.setVisible(true);
                    System.out.println("Admin - Affichage du nom d'utilisateur: " + userNameText + " pour le commentaire ID: " + commentaire.getId());
                } else {
                    // Si le nom d'utilisateur n'est pas disponible, afficher un nom par défaut
                    if (commentaire.getUserId() > 0) {
                        userName.setText("Apprenant " + commentaire.getUserId() + " :");
                        userName.setVisible(true);
                        System.out.println("Admin - Affichage du nom par défaut: Apprenant " + commentaire.getUserId() + " pour le commentaire ID: " + commentaire.getId());
                    } else {
                        userName.setVisible(false);
                        System.out.println("Admin - Nom d'utilisateur non disponible pour le commentaire ID: " + commentaire.getId());
                    }
                }

                if (commentaire.isAdmin()) {
                    Label adminBadge = new Label("ADMIN");
                    adminBadge.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 2 5; -fx-background-radius: 3; -fx-font-size: 10px; -fx-font-weight: bold;");
                    titleContainer.getChildren().add(adminBadge);
                    userName.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c;");
                } else if (userNameText != null && commentaire.getUserRole() != null && commentaire.getUserRole().contains("ROLE_APPRENANT")) {
                    // Style spécifique pour les apprenants
                    userName.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498db;");
                } else {
                    userName.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");
                }
                body.setText(commentaire.getContenu());

                // Formater la date
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                if (commentaire.getDateActuelle() != null) {
                    try {
                        date.setText("Posté le " + commentaire.getDateActuelle().format(formatter));
                    } catch (Exception e) {
                        date.setText("Date inconnue");
                    }
                } else {
                    date.setText("Date inconnue");
                }

                // Configurer le bouton de suppression
                deleteButton.setOnAction(e -> deleteComment(commentaire));

                setGraphic(content);
            }
        }
    }


    @FXML
    public void likeEvent() {
        if (currentEvent == null) return;

        boolean success = eventServiceAdmin.incrementLikes(currentEvent.getId());
        if (success) {
            currentEvent = eventServiceAdmin.getEventById(currentEvent.getId());
            updateLikeDislikeCounts();
        } else {
            showAlert("Erreur", "Impossible d'ajouter un j'aime à cet événement.");
        }
    }


    @FXML
    public void dislikeEvent() {
        if (currentEvent == null) return;

        boolean success = eventServiceAdmin.incrementDislikes(currentEvent.getId());
        if (success) {
            currentEvent = eventServiceAdmin.getEventById(currentEvent.getId());
            updateLikeDislikeCounts();
        } else {
            showAlert("Erreur", "Impossible d'ajouter un je n'aime pas à cet événement.");
        }
    }


    private void updateLikeDislikeCounts() {
        if (currentEvent != null) {
            if (likeCountLabel != null) {
                likeCountLabel.setText(currentEvent.getLikes() + " J'aime");
            }

            if (dislikeCountLabel != null) {
                dislikeCountLabel.setText(currentEvent.getDislikes() + " Je n'aime pas");
            }
        }
    }


    @FXML
    @Override
    protected void insertEmoji() {
        if (commentContentArea != null) {
            Stage stage = (Stage) commentContentArea.getScene().getWindow();
            Dialog<String> emojiDialog = EmojiPicker.createEmojiPicker(stage);

            // Utiliser getResult() au lieu de ifPresent() pour éviter les problèmes de type
            java.util.Optional<String> result = emojiDialog.showAndWait();
            if (result.isPresent() && result.get() instanceof String) {
                String emoji = result.get();
                commentContentArea.appendText(emoji);
            }
        }
    }


    @FXML
    @Override
    public void addComment() {
        if (currentEvent == null) {
            showAlert("Erreur", "Aucun événement sélectionné.");
            return;
        }

        String title = commentTitleField.getText().trim();
        String content = commentContentArea.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs.");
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
                System.out.println("Le commentaire admin contient des émojis :");
                System.out.println("Titre : " + filteredTitle);
                System.out.println("Contenu : " + filteredContent);
            }

            // Vérifier si le contenu ou le titre a été filtré
            boolean contentWasFiltered = !content.equals(filteredContent);
            boolean titleWasFiltered = !title.equals(filteredTitle);
            boolean wasFiltered = contentWasFiltered || titleWasFiltered;

            // Créer le commentaire avec le contenu et le titre filtrés
            Commentaire commentaire = new Commentaire();
            commentaire.setEvenementId(currentEvent.getId());
            commentaire.setTitre(filteredTitle);
            commentaire.setContenu(filteredContent);
            commentaire.setDateActuelle(LocalDateTime.now());
            commentaire.setAdmin(true); // Définir l'indicateur d'administrateur

            // Pré-remplir les informations de l'administrateur pour l'affichage immédiat
            commentaire.setUserName("Administrateur");
            commentaire.setUserRole("ROLE_ADMIN");

            if (commentaireServiceAdmin.addCommentaire(commentaire)) {
                loadComments(); // Utiliser notre méthode loadComments au lieu de loadCommentsForEvent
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

    /**
     * Surcharge de la méthode showAlert pour ajouter le préfixe [Admin]
     * @param title Le titre de l'alerte
     * @param message Le message de l'alerte
     */
    @Override
    protected void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle("[Admin] " + title);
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
        alert.setTitle("[Admin] " + title);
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


    private class ParticipantListCell extends ListCell<Participation> {
        private final HBox content;
        private final Label nameLabel;
        private final Label emailLabel;
        private final Label dateLabel;
        private final Button removeButton;

        public ParticipantListCell() {
            content = new HBox(10);
            content.setAlignment(Pos.CENTER_LEFT);
            content.setPadding(new Insets(5, 10, 5, 10));

            VBox textContent = new VBox(5);
            textContent.setPrefWidth(300);

            nameLabel = new Label();
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

            emailLabel = new Label();
            emailLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

            dateLabel = new Label();
            dateLabel.setStyle("-fx-font-size: 11px; -fx-font-style: italic; -fx-text-fill: #999;");

            textContent.getChildren().addAll(nameLabel, emailLabel, dateLabel);

            removeButton = new Button("Retirer");
            removeButton.getStyleClass().add("delete-button");
            removeButton.setVisible(false); // Caché par défaut

            content.getChildren().addAll(textContent, removeButton);

            // Afficher le bouton de suppression au survol
            content.setOnMouseEntered(e -> {
                if (adminMode) {
                    removeButton.setVisible(true);
                }
            });

            content.setOnMouseExited(e -> {
                removeButton.setVisible(false);
            });
        }

        @Override
        protected void updateItem(Participation participation, boolean empty) {
            super.updateItem(participation, empty);

            if (empty || participation == null) {
                setGraphic(null);
            } else {
                // Mettre à jour les labels avec les informations du participant
                nameLabel.setText(participation.getUserName());
                emailLabel.setText(participation.getUserEmail());

                // Formater la date pour une meilleure lisibilité
                LocalDateTime date = participation.getDateParticipation();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
                dateLabel.setText("Inscrit le " + date.format(formatter));

                // Configurer le bouton de suppression
                removeButton.setOnAction(e -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Voulez-vous vraiment retirer ce participant de l'événement ?",
                            ButtonType.YES, ButtonType.NO);
                    confirm.showAndWait().ifPresent(response -> {
                        if (response == ButtonType.YES) {
                            boolean success = participationService.removeParticipation(
                                    participation.getUserId(), participation.getEventId());
                            if (success) {
                                loadParticipants(); // Recharger la liste des participants
                                showAlert("Succès", "Le participant a été retiré avec succès.");
                            } else {
                                showAlert("Erreur", "Impossible de retirer le participant.");
                            }
                        }
                    });
                });

                setGraphic(content);
            }
        }
    }

    /**
     * Charge les commentaires signalés pour l'événement actuel
     */
    private void loadReportedComments() {
        if (reportedCommentsListView != null && filterComboBox != null) {
            List<CommentReport> reports;
            String filter = filterComboBox.getValue();

            // Récupérer tous les signalements
            List<CommentReport> allReports = reportService.getAllReports();

            // Filtrer les signalements en fonction du filtre sélectionné
            switch (filter) {
                case "En attente":
                    reports = allReports.stream()
                            .filter(r -> r.getStatus() == ReportStatus.PENDING)
                            .collect(Collectors.toList());
                    break;
                case "Examinés":
                    reports = allReports.stream()
                            .filter(r -> r.getStatus() == ReportStatus.REVIEWED)
                            .collect(Collectors.toList());
                    break;
                case "Rejetés":
                    reports = allReports.stream()
                            .filter(r -> r.getStatus() == ReportStatus.DISMISSED)
                            .collect(Collectors.toList());
                    break;
                default:
                    reports = allReports;
                    break;
            }

            // Mettre à jour la liste des commentaires signalés
            reportedCommentsListView.getItems().clear();
            reportedCommentsListView.getItems().addAll(reports);

            // Mettre à jour le compteur de signalements
            if (reportCountLabel != null) {
                reportCountLabel.setText(String.valueOf(reports.size()));
            }
        }
    }

    /**
     * Marque un signalement comme examiné
     * @param report Le signalement à marquer
     */
    private void markAsReviewed(CommentReport report) {
        boolean success = reportService.updateReportStatus(report.getId(), ReportStatus.REVIEWED);
        if (success) {
            showAlert("Succès", "Le signalement a été marqué comme examiné.");
            loadReportedComments();
        } else {
            showAlert("Erreur", "Impossible de mettre à jour le statut du signalement.");
        }
    }

    /**
     * Marque un signalement comme rejeté
     * @param report Le signalement à marquer
     */
    private void dismissReport(CommentReport report) {
        boolean success = reportService.updateReportStatus(report.getId(), ReportStatus.DISMISSED);
        if (success) {
            showAlert("Succès", "Le signalement a été rejeté.");
            loadReportedComments();
        } else {
            showAlert("Erreur", "Impossible de mettre à jour le statut du signalement.");
        }
    }

    /**
     * Supprime un commentaire signalé
     * @param report Le signalement du commentaire à supprimer
     */
    private void deleteReportedComment(CommentReport report) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer ce commentaire ? Cette action est irréversible.",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                boolean success = commentaireServiceAdmin.deleteCommentaire(report.getCommentId());
                if (success) {
                    showAlert("Succès", "Le commentaire a été supprimé avec succès.");
                    loadReportedComments();
                    loadComments(); // Recharger aussi la liste des commentaires normaux
                } else {
                    showAlert("Erreur", "Impossible de supprimer le commentaire.");
                }
            }
        });
    }

    /**
     * Classe interne pour afficher les signalements dans une liste
     */
    private class ReportCell extends ListCell<CommentReport> {
        private final VBox content = new VBox(10);
        private final Label reporterLabel = new Label();
        private final Label reasonLabel = new Label();
        private final Label commentLabel = new Label();
        private final Label authorLabel = new Label();
        private final Label dateLabel = new Label();
        private final Label statusLabel = new Label();
        private final HBox buttonsBox = new HBox(10);

        public ReportCell() {
            // Configurer les styles
            content.setPadding(new Insets(10));
            content.getStyleClass().add("report-cell");

            reporterLabel.getStyleClass().add("reporter-label");
            reasonLabel.getStyleClass().add("reason-label");
            commentLabel.getStyleClass().add("comment-label");
            commentLabel.setWrapText(true);
            authorLabel.getStyleClass().add("author-label");
            dateLabel.getStyleClass().add("date-label");
            statusLabel.getStyleClass().add("status-label");

            // Configurer les boutons
            Button reviewButton = new Button("Marquer comme examiné");
            reviewButton.getStyleClass().add("review-button");
            reviewButton.setOnAction(e -> markAsReviewed(getItem()));

            Button dismissButton = new Button("Rejeter");
            dismissButton.getStyleClass().add("dismiss-button");
            dismissButton.setOnAction(e -> dismissReport(getItem()));

            Button deleteButton = new Button("Supprimer le commentaire");
            deleteButton.getStyleClass().add("delete-button");
            deleteButton.setOnAction(e -> deleteReportedComment(getItem()));

            buttonsBox.getChildren().addAll(reviewButton, dismissButton, deleteButton);
            buttonsBox.setAlignment(Pos.CENTER_RIGHT);

            // Ajouter les éléments au conteneur
            content.getChildren().addAll(reporterLabel, reasonLabel, commentLabel, authorLabel, dateLabel, statusLabel, buttonsBox);
            VBox.setVgrow(commentLabel, Priority.ALWAYS);
        }

        @Override
        protected void updateItem(CommentReport report, boolean empty) {
            super.updateItem(report, empty);

            if (empty || report == null) {
                setGraphic(null);
            } else {
                // Mettre à jour les labels avec les informations du signalement
                reporterLabel.setText("Signalé par : " + report.getReporterName());
                reasonLabel.setText("Raison : " + report.getReason());
                commentLabel.setText("Commentaire : " + report.getCommentContent());
                authorLabel.setText("Auteur du commentaire : " + report.getCommentAuthor());

                // Formater la date
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
                dateLabel.setText("Date du signalement : " + report.getCreatedAt().format(formatter));

                // Afficher le statut
                String statusText;
                String statusStyle;
                switch (report.getStatus()) {
                    case PENDING:
                        statusText = "En attente";
                        statusStyle = "-fx-text-fill: #e67e22; -fx-font-weight: bold;";
                        break;
                    case REVIEWED:
                        statusText = "Examiné";
                        statusStyle = "-fx-text-fill: #27ae60; -fx-font-weight: bold;";
                        break;
                    case DISMISSED:
                        statusText = "Rejeté";
                        statusStyle = "-fx-text-fill: #7f8c8d; -fx-font-weight: bold;";
                        break;
                    default:
                        statusText = "Inconnu";
                        statusStyle = "-fx-text-fill: #000000;";
                        break;
                }
                statusLabel.setText("Statut : " + statusText);
                statusLabel.setStyle(statusStyle);

                // Afficher ou masquer les boutons en fonction du statut
                boolean isPending = report.getStatus() == ReportStatus.PENDING;
                buttonsBox.getChildren().get(0).setVisible(isPending); // reviewButton
                buttonsBox.getChildren().get(0).setManaged(isPending);
                buttonsBox.getChildren().get(1).setVisible(isPending); // dismissButton
                buttonsBox.getChildren().get(1).setManaged(isPending);

                setGraphic(content);
            }
        }
    }
}
