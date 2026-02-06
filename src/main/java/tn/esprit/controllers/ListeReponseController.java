package tn.esprit.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import tn.esprit.models.Question;
import tn.esprit.models.Reponse;
import tn.esprit.services.ReponseService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ListeReponseController {

    @FXML private Label questionLabel;
    @FXML private ListView<Reponse> reponsesList;

    private Question question;
    private int quizId = -1;

    private final ReponseService reponseService = new ReponseService();

    public void setQuestion(Question question) {
        this.question = question;
        this.quizId = question.getQuiz().getId();
        questionLabel.setText("Question: " + question.getContenu());
        chargerReponses();
    }

    private void chargerReponses() {
        try {
            List<Reponse> reponses = reponseService.getByQuestionId(question.getId());
            reponsesList.getItems().setAll(reponses);

            reponsesList.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(Reponse reponse, boolean empty) {
                    super.updateItem(reponse, empty);
                    if (empty || reponse == null) {
                        setGraphic(null);
                    } else {
                        HBox box = new HBox(10);
                        box.setStyle("-fx-padding: 10; -fx-background-color: #f9f9f9; -fx-background-radius: 8; -fx-border-color: #ddd;");

                        Label label = new Label(reponse.getContenu());
                        label.setStyle("-fx-font-size: 14px;");
                        if (reponse.isEstCorrecte()) {
                            label.setStyle("-fx-font-size: 14px; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        }

                        Button btnModifier = new Button("✏️");
                        btnModifier.setOnAction(e -> modifierReponse(reponse));

                        Button btnSupprimer = new Button("🗑️");
                        btnSupprimer.setOnAction(e -> supprimerReponse(reponse));

                        box.getChildren().addAll(label, btnModifier, btnSupprimer);
                        setGraphic(box);
                    }
                }
            });

        } catch (SQLException e) {
            e.printStackTrace();
            reponsesList.getItems().clear();
            reponsesList.getItems().add(null);
            reponsesList.setPlaceholder(new Label("Erreur lors du chargement des réponses."));
        }
    }

    @FXML
    private void ajouterReponse() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajoutReponse.fxml"));
            Parent root = loader.load();

            AjoutReponseController controller = loader.getController();
            controller.setQuestion(question);

            Stage stage = (Stage) reponsesList.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void modifierReponse(Reponse reponse) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/modifierReponse.fxml"));
            Parent root = loader.load();

            ModifierReponseController controller = loader.getController();
            controller.setReponse(reponse);

            Stage stage = (Stage) reponsesList.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void supprimerReponse(Reponse reponse) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setContentText("Voulez-vous vraiment supprimer cette réponse ?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    reponseService.supprimer(reponse.getId());
                    chargerReponses();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void retourAuxQuestions() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeQuestion.fxml"));
                Parent root = loader.load();

                ListeQuestionController controller = loader.getController();
                controller.filterByQuizId(quizId);

                Stage stage = (Stage) reponsesList.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}
