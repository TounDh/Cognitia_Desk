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

public class ApprenantsController {

    @FXML private TableView<User> apprenantsTable;
    @FXML private TableColumn<User, String> colNom;
    @FXML private TableColumn<User, String> colPrenom;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colPhone;
    @FXML private TableColumn<User, Void> colActions;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    @FXML
    public void initialize() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));

        addButtonToTable();

        // Vérification différée de la session
        javafx.application.Platform.runLater(() -> {
            if (!tn.esprit.services.SessionManager.isAdmin()) {
                showAlert(Alert.AlertType.ERROR, "Accès refusé", "Session invalide ou droits insuffisants");
                redirectToLogin();
            } else {
                loadApprenants();
            }
        });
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
                    handleModifierApprenant(user);
                });

                btnSupprimer.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleSupprimerApprenant(user);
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
    private void handleAjouterApprenant() {
        System.out.println("Bouton Ajouter cliqué");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/apprenant_form.fxml"));
            Parent root = loader.load();

            ApprenantFormController controller = loader.getController();
            controller.setUser(null);

            Stage stage = new Stage();
            stage.setTitle("Ajouter un Apprenant");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadApprenants();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleModifierApprenant(User user) {
        if (user == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/apprenant_form.fxml"));
            Parent root = loader.load();

            ApprenantFormController controller = loader.getController();
            controller.setUser(user);

            Stage stage = new Stage();
            stage.setTitle("Modifier un Apprenant");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadApprenants(); // Rafraîchir
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleSupprimerApprenant(User user) {
        if (user == null) return;

        try {
            UserService userService = new UserService();
            userService.deleteUser(user.getId());
            loadApprenants();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void loadApprenants() {
        try {
            UserService userService = new UserService();
            List<User> apprenants = userService.getUsersByRole("ROLE_APPRENANT");

            // Afficher des informations de débogage
            System.out.println("Nombre d'apprenants trouvés: " + apprenants.size());
            for (User user : apprenants) {
                System.out.println("Apprenant: " + user.getFirstName() + " " + user.getLastName() + ", Rôle: " + user.getRoles());
            }

            ObservableList<User> observableList = FXCollections.observableArrayList(apprenants);
            apprenantsTable.setItems(observableList);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement des apprenants: " + e.getMessage());
        }
    }



    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        redirectToLogin();
    }

    private void redirectToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();

            // Solution 1: Utiliser la fenêtre principale si disponible
            if (apprenantsTable.getScene() != null && apprenantsTable.getScene().getWindow() != null) {
                Stage stage = (Stage) apprenantsTable.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Login");
                stage.show();
            }
            // Solution 2: Créer une nouvelle fenêtre si la scène n'est pas encore disponible
            else {
                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Login");
                stage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}

