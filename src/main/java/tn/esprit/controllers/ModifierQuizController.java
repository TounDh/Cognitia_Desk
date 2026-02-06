package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import tn.esprit.models.Quiz;
import tn.esprit.services.QuizService;
import tn.esprit.test.MainFx;
import tn.esprit.test.QuizTest;

public class ModifierQuizController {

    @FXML private TextField titreField;
    @FXML private TextField tempsField;
    @FXML private TextField coursIdField;
    @FXML private TextField instructeurIdField;

    private Quiz quiz;
    private final QuizService quizService = new QuizService();

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
        titreField.setText(quiz.getTitre());
        tempsField.setText(String.valueOf(quiz.getTempsMax()));
        coursIdField.setText(String.valueOf(quiz.getCoursId()));
        instructeurIdField.setText(String.valueOf(quiz.getInstructeurId()));
    }

    @FXML
    private void modifierQuiz() {
        try {
            // Validation des champs
            if (titreField.getText().isEmpty() || tempsField.getText().isEmpty() ||
                    coursIdField.getText().isEmpty() || instructeurIdField.getText().isEmpty()) {
                showAlert("Erreur", "Tous les champs sont obligatoires");
                return;
            }

            quiz.setTitre(titreField.getText());
            quiz.setTempsMax(Integer.parseInt(tempsField.getText()));
            quiz.setCoursId(Integer.parseInt(coursIdField.getText()));
            quiz.setInstructeurId(Integer.parseInt(instructeurIdField.getText()));

            quizService.modifier(quiz);
            showAlert("Succès", "Quiz modifié avec succès");
            retourALaListe();

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Veuillez entrer des valeurs numériques valides");
        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void retourALaListe() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/listeQuiz.fxml"));
            Stage stage = (Stage) titreField.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root, QuizTest.WIDTH, QuizTest.HEIGHT));
        } catch (Exception e) {
            showAlert("Erreur", "Impossible de retourner à la liste: " + e.getMessage());
        }
    }
}