package tn.esprit.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import tn.esprit.models.User;
import tn.esprit.models.UserLog;
import tn.esprit.services.UserLogService;
import tn.esprit.services.UserService;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LogsViewController {

    @FXML private TableView<UserLog> logsTableView;
    @FXML private TableColumn<UserLog, Integer> idColumn;
    @FXML private TableColumn<UserLog, String> userColumn;
    @FXML private TableColumn<UserLog, String> actionColumn;
    @FXML private TableColumn<UserLog, String> dateColumn;
    @FXML private TableColumn<UserLog, String> detailsColumn;
    @FXML private TableColumn<UserLog, String> modifiedFieldsColumn;

    @FXML private ComboBox<String> filterComboBox;
    @FXML private ComboBox<User> userFilterComboBox;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label statusLabel;

    @FXML private VBox detailsPane;
    @FXML private Label detailIdLabel;
    @FXML private Label detailUserLabel;
    @FXML private Label detailActionLabel;
    @FXML private Label detailDateLabel;
    @FXML private TextArea detailDetailsTextArea;
    @FXML private TextArea detailModifiedFieldsTextArea;

    private UserLogService logService;
    private UserService userService;
    private ObservableList<UserLog> allLogs;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML
    public void initialize() {
        logService = new UserLogService();
        userService = new UserService();

        // Initialiser les colonnes de la table
        setupTableColumns();

        // Ajouter un écouteur de sélection pour afficher les détails
        logsTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                showLogDetails(newSelection);
            }
        });

        // Permettre la sélection multiple
        logsTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Initialiser les filtres
        initializeFilters();

        // Charger les logs
        loadLogs();
    }

    /**
     * Configure les colonnes de la table
     */
    private void setupTableColumns() {
        // Colonne ID
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setStyle("-fx-alignment: CENTER;");

        // Colonne Utilisateur
        userColumn.setCellValueFactory(cellData -> {
            User user = cellData.getValue().getUser();
            return new SimpleStringProperty(user != null ? user.getUsername() : "Inconnu");
        });

        // Colonne Action - Formater pour une meilleure lisibilité
        actionColumn.setCellValueFactory(cellData -> {
            String action = cellData.getValue().getAction();
            String formattedAction = formatActionName(action);
            return new SimpleStringProperty(formattedAction);
        });

        // Colonne Date
        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getCreatedAt();
            return new SimpleStringProperty(date != null ? date.format(dateFormatter) : "");
        });

        // Colonne Détails - Limiter la longueur pour une meilleure lisibilité
        detailsColumn.setCellValueFactory(cellData -> {
            String details = cellData.getValue().getDetails();
            return new SimpleStringProperty(truncateText(details, 50));
        });

        // Colonne Champs modifiés - Formater pour une meilleure lisibilité
        modifiedFieldsColumn.setCellValueFactory(cellData -> {
            String fields = cellData.getValue().getModifiedFields();
            return new SimpleStringProperty(formatModifiedFields(fields));
        });

        // Ajouter des tooltips aux colonnes pour afficher le contenu complet
        detailsColumn.setCellFactory(column -> {
            TableCell<UserLog, String> cell = new TableCell<UserLog, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setTooltip(null);
                    } else {
                        setText(item);
                        UserLog log = getTableView().getItems().get(getIndex());
                        if (log != null && log.getDetails() != null) {
                            setTooltip(new Tooltip(log.getDetails()));
                        }
                    }
                }
            };
            return cell;
        });

        modifiedFieldsColumn.setCellFactory(column -> {
            TableCell<UserLog, String> cell = new TableCell<UserLog, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setTooltip(null);
                    } else {
                        setText(item);
                        UserLog log = getTableView().getItems().get(getIndex());
                        if (log != null && log.getModifiedFields() != null) {
                            setTooltip(new Tooltip(log.getModifiedFields()));
                        }
                    }
                }
            };
            return cell;
        });
    }

    /**
     * Formate le nom de l'action pour une meilleure lisibilité
     * @param action Nom de l'action
     * @return Nom formaté
     */
    private String formatActionName(String action) {
        if (action == null) return "";

        switch (action) {
            case "login_success":
                return "Connexion réussie";
            case "login_failed":
                return "Échec de connexion";
            case "logout":
                return "Déconnexion";
            case "profile_updated":
                return "Profil modifié";
            case "2fa_enabled":
                return "2FA activée";
            case "2fa_disabled":
                return "2FA désactivée";
            case "instructor_added":
                return "Instructeur ajouté";
            case "instructor_updated":
                return "Instructeur modifié";
            case "learner_added":
                return "Apprenant ajouté";
            case "learner_updated":
                return "Apprenant modifié";
            default:
                return action.replace("_", " ");
        }
    }

    /**
     * Tronque un texte s'il dépasse une certaine longueur
     * @param text Texte à tronquer
     * @param maxLength Longueur maximale
     * @return Texte tronqué
     */
    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }

    /**
     * Formate les champs modifiés pour une meilleure lisibilité
     * @param fields Champs modifiés au format JSON
     * @return Champs formatés
     */
    private String formatModifiedFields(String fields) {
        if (fields == null || fields.isEmpty() || fields.equals("{}")) return "";

        // Simplifier l'affichage en montrant juste les noms des champs
        try {
            // Supprimer les accolades
            String content = fields.substring(1, fields.length() - 1);
            // Séparer les paires clé-valeur
            String[] pairs = content.split(",");

            // Extraire uniquement les noms des champs
            List<String> fieldNames = new ArrayList<>();
            for (String pair : pairs) {
                int colonIndex = pair.indexOf(':');
                if (colonIndex > 0) {
                    // Extraire le nom du champ (sans les guillemets)
                    String fieldName = pair.substring(0, colonIndex).trim();
                    fieldName = fieldName.replace("\"", "");
                    fieldNames.add(fieldName);
                }
            }

            // Limiter à 3 champs maximum pour l'affichage
            if (fieldNames.size() > 3) {
                return String.join(", ", fieldNames.subList(0, 3)) + "...";
            } else {
                return String.join(", ", fieldNames);
            }
        } catch (Exception e) {
            return truncateText(fields, 30);
        }
    }

    /**
     * Initialise les filtres
     */
    private void initializeFilters() {
        // Filtres par type d'action
        List<String> actionTypes = new ArrayList<>();
        actionTypes.add("Tous les logs");
        actionTypes.add("login_success");
        actionTypes.add("login_failed");
        actionTypes.add("logout");
        actionTypes.add("profile_updated");
        actionTypes.add("2fa_enabled");
        actionTypes.add("2fa_disabled");
        actionTypes.add("instructor_added");
        actionTypes.add("instructor_updated");
        actionTypes.add("learner_added");
        actionTypes.add("learner_updated");

        // Convertir les codes d'action en noms lisibles
        List<String> readableActionTypes = new ArrayList<>();
        readableActionTypes.add("Tous les logs");
        for (int i = 1; i < actionTypes.size(); i++) {
            readableActionTypes.add(formatActionName(actionTypes.get(i)));
        }

        filterComboBox.setItems(FXCollections.observableArrayList(readableActionTypes));
        filterComboBox.getSelectionModel().selectFirst();

        // Stocker les codes d'action originaux comme données utilisateur
        filterComboBox.setUserData(actionTypes);

        // Filtres par utilisateur
        try {
            List<User> users = userService.getAllUsers();
            users.add(0, new User()); // Ajouter un utilisateur vide pour "Tous les utilisateurs"
            userFilterComboBox.setItems(FXCollections.observableArrayList(users));
            userFilterComboBox.getSelectionModel().selectFirst();

            // Définir le convertisseur pour afficher le nom d'utilisateur
            userFilterComboBox.setConverter(new StringConverter<User>() {
                @Override
                public String toString(User user) {
                    if (user == null || user.getId() == 0) {
                        return "Tous les utilisateurs";
                    }
                    return user.getUsername();
                }

                @Override
                public User fromString(String string) {
                    return null; // Non utilisé
                }
            });
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement des utilisateurs: " + e.getMessage());
        }

        // Initialiser les DatePickers avec des valeurs par défaut
        startDatePicker.setValue(LocalDate.now().minusMonths(1)); // Par défaut, 1 mois en arrière
        endDatePicker.setValue(LocalDate.now()); // Aujourd'hui
    }

    /**
     * Charge les logs depuis la base de données
     */
    private void loadLogs() {
        try {
            // Afficher un message de chargement
            statusLabel.setText("Chargement des logs...");

            // Récupérer tous les logs
            List<UserLog> logs = logService.getAllLogs();
            allLogs = FXCollections.observableArrayList(logs);
            logsTableView.setItems(allLogs);

            // Mettre à jour le message de statut
            statusLabel.setText(logs.size() + " logs trouvés");

            // Trier les logs par date (les plus récents en premier)
            logsTableView.getSortOrder().add(dateColumn);
            dateColumn.setSortType(TableColumn.SortType.DESCENDING);
            logsTableView.sort();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement des logs: " + e.getMessage());
            statusLabel.setText("Erreur lors du chargement des logs");
        }
    }

    /**
     * Affiche les détails d'un log
     * @param log Log à afficher
     */
    private void showLogDetails(UserLog log) {
        detailIdLabel.setText(String.valueOf(log.getId()));
        detailUserLabel.setText(log.getUser() != null ? log.getUser().getUsername() : "Inconnu");
        detailActionLabel.setText(formatActionName(log.getAction()));
        detailDateLabel.setText(log.getCreatedAt().format(dateFormatter));
        detailDetailsTextArea.setText(log.getDetails() != null ? log.getDetails() : "");
        detailModifiedFieldsTextArea.setText(log.getModifiedFields() != null ? log.getModifiedFields() : "");

        detailsPane.setVisible(true);
    }

    /**
     * Gère le filtrage des logs
     */
    @FXML
    private void handleFilter() {
        // Récupérer les valeurs des filtres
        int selectedActionIndex = filterComboBox.getSelectionModel().getSelectedIndex();
        User userFilter = userFilterComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        // Récupérer le code d'action original
        List<String> actionCodes = (List<String>) filterComboBox.getUserData();
        String actionFilter = actionCodes.get(selectedActionIndex);

        // Afficher un message de chargement
        statusLabel.setText("Application des filtres...");

        // Filtrer les logs
        List<UserLog> filteredLogs = allLogs.stream()
                .filter(log -> {
                    // Filtre par action
                    if (!"Tous les logs".equals(actionFilter) && !log.getAction().equals(actionFilter)) {
                        return false;
                    }

                    // Filtre par utilisateur
                    if (userFilter != null && userFilter.getId() != 0 &&
                            (log.getUser() == null || log.getUser().getId() != userFilter.getId())) {
                        return false;
                    }

                    // Filtre par date de début
                    if (startDate != null) {
                        LocalDateTime startDateTime = startDate.atStartOfDay();
                        if (log.getCreatedAt().isBefore(startDateTime)) {
                            return false;
                        }
                    }

                    // Filtre par date de fin
                    if (endDate != null) {
                        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
                        if (log.getCreatedAt().isAfter(endDateTime)) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());

        // Mettre à jour la table
        logsTableView.setItems(FXCollections.observableArrayList(filteredLogs));

        // Mettre à jour le message de statut
        statusLabel.setText(filteredLogs.size() + " logs trouvés");

        // Fermer le panneau de détails si ouvert
        detailsPane.setVisible(false);
    }

    /**
     * Réinitialise les filtres
     */
    @FXML
    private void handleReset() {
        // Réinitialiser les filtres
        filterComboBox.getSelectionModel().selectFirst();
        userFilterComboBox.getSelectionModel().selectFirst();
        startDatePicker.setValue(LocalDate.now().minusMonths(1));
        endDatePicker.setValue(LocalDate.now());

        // Afficher tous les logs
        logsTableView.setItems(allLogs);

        // Mettre à jour le message de statut
        statusLabel.setText(allLogs.size() + " logs affichés");

        // Fermer le panneau de détails si ouvert
        detailsPane.setVisible(false);
    }

    /**
     * Exporte les logs au format CSV
     */
    @FXML
    private void handleExport() {
        // Récupérer les logs actuellement affichés
        List<UserLog> logsToExport = logsTableView.getItems();

        if (logsToExport.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Aucune donnée", "Il n'y a aucun log à exporter.");
            return;
        }

        // Configurer le sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les logs");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));

        // Générer un nom de fichier par défaut avec la date actuelle
        String defaultFileName = "logs_export_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".csv";
        fileChooser.setInitialFileName(defaultFileName);

        // Afficher la boîte de dialogue de sélection de fichier
        File file = fileChooser.showSaveDialog(logsTableView.getScene().getWindow());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                // Afficher un message de chargement
                statusLabel.setText("Exportation des logs...");

                // Écrire l'en-tête
                writer.println("ID,Utilisateur,Action,Date,Détails,Champs modifiés");

                // Écrire les données
                for (UserLog log : logsToExport) {
                    writer.println(
                            log.getId() + "," +
                            (log.getUser() != null ? log.getUser().getUsername().replace(",", "") : "Inconnu") + "," +
                            formatActionName(log.getAction()).replace(",", "") + "," +
                            log.getCreatedAt().format(dateFormatter) + "," +
                            (log.getDetails() != null ? "\"" + log.getDetails().replace("\"", "\"\"") + "\"" : "") + "," +
                            (log.getModifiedFields() != null ? "\"" + log.getModifiedFields().replace("\"", "\"\"") + "\"" : "")
                    );
                }

                // Mettre à jour le message de statut
                statusLabel.setText(logsToExport.size() + " logs exportés avec succès");

                showAlert(Alert.AlertType.INFORMATION, "Export réussi",
                        "Les logs ont été exportés avec succès dans le fichier:\n" + file.getAbsolutePath());
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'export des logs: " + e.getMessage());
                statusLabel.setText("Erreur lors de l'exportation des logs");
            }
        }
    }

    /**
     * Supprime les logs sélectionnés
     */
    @FXML
    private void handleDelete() {
        // Récupérer les logs sélectionnés
        List<UserLog> selectedLogs = new ArrayList<>(logsTableView.getSelectionModel().getSelectedItems());

        if (selectedLogs.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner au moins un log à supprimer.\n\n" +
                    "Astuce: Vous pouvez sélectionner plusieurs logs en maintenant la touche Ctrl enfoncée.");
            return;
        }

        // Demander confirmation
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation de suppression");
        confirmAlert.setHeaderText("Supprimer les logs sélectionnés");

        String confirmMessage = "\u00cates-vous s\u00fbr de vouloir supprimer " +
                (selectedLogs.size() == 1 ? "ce log" : "ces " + selectedLogs.size() + " logs") + " ?\n\n" +
                "Cette action est irréversible.";

        confirmAlert.setContentText(confirmMessage);

        // Ajouter des boutons personnalisés
        ButtonType buttonTypeYes = new ButtonType("Oui, supprimer");
        ButtonType buttonTypeNo = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == buttonTypeYes) {
                try {
                    // Afficher un message de chargement
                    statusLabel.setText("Suppression des logs...");

                    int deletedCount = 0;
                    for (UserLog log : selectedLogs) {
                        if (logService.deleteLog(log.getId())) {
                            deletedCount++;
                        }
                    }

                    // Recharger les logs
                    loadLogs();

                    // Fermer le panneau de détails si ouvert
                    detailsPane.setVisible(false);

                    // Mettre à jour le message de statut
                    statusLabel.setText(deletedCount + " logs supprimés avec succès");

                    showAlert(Alert.AlertType.INFORMATION, "Suppression réussie",
                            deletedCount + " logs ont été supprimés avec succès.");
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la suppression des logs: " + e.getMessage());
                    statusLabel.setText("Erreur lors de la suppression des logs");
                }
            }
        });
    }

    /**
     * Ferme le panneau de détails
     */
    @FXML
    private void handleCloseDetails() {
        detailsPane.setVisible(false);
    }

    /**
     * Affiche une alerte
     * @param type Type d'alerte
     * @param title Titre de l'alerte
     * @param message Message de l'alerte
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
