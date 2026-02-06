package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.models.Question;
import tn.esprit.models.Quiz;
import tn.esprit.services.QuestionService;

public class ModifierQuestionController {
    @FXML private TextArea contenuField;
    @FXML private TextField quizIdField;

    private Question question;
    private int currentQuizId; // Stocke l'ID du quiz associé
    private final QuestionService questionService = new QuestionService();

    public void setQuestion(Question question) {
        this.question = question;
        this.currentQuizId = question.getQuiz().getId(); // Initialise currentQuizId
        contenuField.setText(question.getContenu());
        quizIdField.setText(String.valueOf(question.getQuiz().getId()));
    }

    @FXML
    private void modifierQuestion() {
        try {
            // Validation des champs
            if (contenuField.getText().isEmpty() || quizIdField.getText().isEmpty()) {
                showAlert("Erreur", "Veuillez remplir tous les champs");
                return;
            }

            if (!quizIdField.getText().matches("\\d+")) {
                showAlert("Erreur", "L'ID du quiz doit être un nombre");
                return;
            }

            // Mise à jour de la question
            question.setContenu(contenuField.getText());

            // Mise à jour du quiz associé
            Quiz quiz = new Quiz();
            quiz.setId(Integer.parseInt(quizIdField.getText()));
            question.setQuiz(quiz);

            // Sauvegarde des modifications
            questionService.modifier(question);

            showAlert("Succès", "Question modifiée avec succès");
            handleRetour(); // Utilisez la méthode sans paramètre
        } catch (Exception e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    @FXML
    private void handleRetour() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeQuestion.fxml"));
            Parent root = loader.load();

            ListeQuestionController controller = loader.getController();
            controller.filterByQuizId(this.currentQuizId); // Utilise l'ID stocké

            Stage stage = (Stage) contenuField.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
            stage.setWidth(800);
            stage.setHeight(600);
        } catch (Exception e) {
            showAlert("Erreur", "Impossible de retourner à la liste: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}