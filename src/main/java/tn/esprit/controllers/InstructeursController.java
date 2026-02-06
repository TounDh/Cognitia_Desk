package tn.esprit.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import tn.esprit.models.User;
import tn.esprit.services.UserService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javafx.application.Platform;


public class InstructeursController {

    @FXML private TableView<User> instructeursTable;
    @FXML private TableColumn<User, String> colNom;
    @FXML private TableColumn<User, String> colPrenom;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colPhone;
    @FXML private TableColumn<User, Void> colActions;



    private void redirectToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();

            // Solution 1: Utiliser la fenêtre principale si disponible
            if (instructeursTable.getScene() != null && instructeursTable.getScene().getWindow() != null) {
                Stage stage = (Stage) instructeursTable.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            }
            // Solution 2: Créer une nouvelle fenêtre si la scène n'est pas encore disponible
            else {
                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    private void addButtonToTable() {
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox pane = new HBox(10, btnModifier, btnSupprimer);

            {
                btnModifier.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                btnSupprimer.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");

                btnModifier.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleModifierInstructeur(user);
                });

                btnSupprimer.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleSupprimerInstructeur(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    @FXML
    private void handleAjouterInstructeur() {
        System.out.println("Bouton Ajouter cliqué"); // <== AJOUTE CETTE LIGNE

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/instructeur_form.fxml"));
            Parent root = loader.load();

            InstructeurFormController controller = loader.getController();
            controller.setUser(null);

            Stage stage = new Stage();
            stage.setTitle("Ajouter un Instructeur");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadInstructeurs();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    private void handleModifierInstructeur(User user) {
        if (user == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/instructeur_form.fxml"));
            Parent root = loader.load();

            InstructeurFormController controller = loader.getController();
            controller.setUser(user); // Préremplir les champs

            Stage stage = new Stage();
            stage.setTitle("Modifier un instructeur");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadInstructeurs(); // Rafraîchir
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void handleSupprimerInstructeur(User user) {
        if (user == null) return;

        try {
            UserService userService = new UserService();
            userService.deleteUser(user.getId());
            loadInstructeurs();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Pour les boutons globaux (sélection depuis la TableView)
    @FXML
    private void handleModifierInstructeur() {
        handleModifierInstructeur(instructeursTable.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void handleSupprimerInstructeur() {
        handleSupprimerInstructeur(instructeursTable.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void loadInstructeurs() {
        try {
            UserService userService = new UserService();
            List<User> instructeurs = userService.getUsersByRole("ROLE_INSTRUCTEUR");

            // Afficher des informations de débogage
            System.out.println("Nombre d'instructeurs trouvés: " + instructeurs.size());
            for (User user : instructeurs) {
                System.out.println("Instructeur: " + user.getFirstName() + " " + user.getLastName() + ", Rôle: " + user.getRoles());
            }

            ObservableList<User> observableList = FXCollections.observableArrayList(instructeurs);
            instructeursTable.setItems(observableList);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement des instructeurs: " + e.getMessage());
        }
    }


    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) instructeursTable.getScene().getWindow(); // ou apprenantsTable selon le contrôleur
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    @FXML
    public void initialize() {
        // Initialisation de la table d'abord
        colNom.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));

        addButtonToTable();

        // Vérification différée de la session
        Platform.runLater(() -> {
            if (currentUser == null || !tn.esprit.services.SessionManager.isAdmin()) {
                showAlert(Alert.AlertType.ERROR, "Accès refusé", "Session invalide ou droits insuffisants");
                redirectToLogin();
            } else {
                loadInstructeurs();
            }
        });
    }


}
