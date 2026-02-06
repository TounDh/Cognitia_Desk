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
import tn.esprit.test.QuizTest;

public class AjoutQuizController {

    @FXML private TextField titreField;
    @FXML private TextField tempsField;
    @FXML private TextField coursIdField;
    @FXML private TextField instructeurIdField;

    private final QuizService quizService = new QuizService();

    @FXML
    private void ajouterQuiz() {
        try {
            // Vérifier que tous les champs sont remplis
            if (titreField.getText().trim().isEmpty() || tempsField.getText().trim().isEmpty() ||
                    coursIdField.getText().trim().isEmpty() || instructeurIdField.getText().trim().isEmpty()) {
                showAlert("Erreur de saisie", "Tous les champs sont obligatoires.");
                return;
            }

            // Conversion des champs numériques
            int tempsMax = Integer.parseInt(tempsField.getText().trim());
            int coursId = Integer.parseInt(coursIdField.getText().trim());
            int instructeurId = Integer.parseInt(instructeurIdField.getText().trim());

            // Vérification des valeurs numériques
            if (tempsMax <= 0) {
                showAlert("Erreur de saisie", "La durée du quiz doit être supérieure à 0.");
                return;
            }

            if (coursId <= 0 || instructeurId <= 0) {
                showAlert("Erreur de saisie", "Les ID du cours et de l'instructeur doivent être des entiers positifs.");
                return;
            }

            // Création du quiz
            Quiz nouveauQuiz = new Quiz();
            nouveauQuiz.setTitre(titreField.getText().trim());
            nouveauQuiz.setTempsMax(tempsMax);
            nouveauQuiz.setCoursId(coursId);
            nouveauQuiz.setInstructeurId(instructeurId);

            quizService.ajouter(nouveauQuiz);

            showAlert("Succès", "Quiz ajouté avec succès.");
            retourALaListe();

        } catch (NumberFormatException e) {
            showAlert("Erreur de saisie", "Les champs durée, ID cours et ID instructeur doivent être des nombres entiers.");
        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue : " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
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
            showAlert("Erreur", "Impossible de retourner à la liste : " + e.getMessage());
        }
    }
}
