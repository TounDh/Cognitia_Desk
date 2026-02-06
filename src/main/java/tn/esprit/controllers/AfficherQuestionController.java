package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import tn.esprit.models.Question;
import tn.esprit.models.Reponse;
import tn.esprit.services.ReponseService;

public class AfficherQuestionController {
    @FXML private Label titreLabel;
    @FXML private TextArea contenuField;
    @FXML private ListView<Reponse> reponsesList;

    private final ReponseService reponseService = new ReponseService();
    private Question question;
    private int quizId;

    public void setQuestion(Question question) {
        this.question = question;
        this.quizId = question.getQuiz().getId();
        afficherDetailsQuestion();
    }

    private void afficherDetailsQuestion() {
        try {
            // Configuration de l'affichage
            titreLabel.setText("Détails de la question #" + question.getId());
            contenuField.setText(question.getContenu());
            contenuField.setEditable(false);

            // Configuration de la ListView
            configurerListViewReponses();

            // Chargement des réponses
            chargerReponses();

        } catch (Exception e) {
            showAlert("Erreur", "Impossible de charger les détails: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void configurerListViewReponses() {
        reponsesList.getItems().clear();
        reponsesList.setCellFactory(lv -> new ListCell<Reponse>() {
            @Override
            protected void updateItem(Reponse reponse, boolean empty) {
                super.updateItem(reponse, empty);
                if (empty || reponse == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(reponse.getContenu() + " - " +
                            (reponse.isEstCorrecte() ? "✅ Correcte" : "❌ Fausse"));
                    setStyle(reponse.isEstCorrecte() ?
                            "-fx-font-weight: bold; -fx-text-fill: green;" :
                            "-fx-text-fill: red;");
                }
            }
        });
    }

    private void chargerReponses() throws Exception {
        reponsesList.getItems().addAll(
                reponseService.getByQuestionId(question.getId())
        );
    }

    @FXML
    private void handleRetour() {
        naviguerVersListeQuestions(quizId);
    }

    @FXML
    private void handleModifier() {
        naviguerVersModificationQuestion();
    }

    private void naviguerVersListeQuestions(int quizId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeQuestion.fxml"));
            Parent root = loader.load();

            ListeQuestionController controller = loader.getController();
            controller.filterByQuizId(quizId);

            Stage stage = (Stage) titreLabel.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            ajusterTailleStage(stage, root);

        } catch (Exception e) {
            showAlert("Erreur de navigation", e.getMessage());
        }
    }

    private void naviguerVersModificationQuestion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/modifierQuestion.fxml"));
            Parent root = loader.load();

            ModifierQuestionController controller = loader.getController();
            controller.setQuestion(question);

            Stage stage = (Stage) titreLabel.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            ajusterTailleStage(stage, root);

        } catch (Exception e) {
            showAlert("Erreur de navigation", e.getMessage());
        }
    }

    private void ajusterTailleStage(Stage stage, Parent root) {
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setWidth(800);
        stage.setHeight(600);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}