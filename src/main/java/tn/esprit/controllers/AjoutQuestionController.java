package tn.esprit.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import tn.esprit.models.Question;
import tn.esprit.models.Quiz;
import tn.esprit.models.Reponse;
import tn.esprit.services.QuestionService;
import tn.esprit.services.ReponseService;

import java.io.IOException;

public class AjoutQuestionController {
    @FXML private TextArea contenuField;
    @FXML private TextField quizIdField;
    @FXML private ListView<Reponse> reponsesList;
    @FXML private TextField nouvelleReponseField;
    @FXML private CheckBox correcteCheckBox;

    private final QuestionService questionService = new QuestionService();
    private final ReponseService reponseService = new ReponseService();
    private final ObservableList<Reponse> reponses = FXCollections.observableArrayList();

    private int quizId; // ID du quiz passé par un autre contrôleur

    @FXML
    public void initialize() {
        reponsesList.setItems(reponses);
    }

    // Appelé par un autre contrôleur pour passer l'ID du quiz
    public void setQuizId(int id) {
        this.quizId = id;
        quizIdField.setText(String.valueOf(id));
        quizIdField.setEditable(false); // pour empêcher modification manuelle
    }

    // Ajouter une nouvelle réponse à la question
    @FXML
    private void ajouterReponse() {
        String texte = nouvelleReponseField.getText();
        if (!texte.isEmpty()) {
            Reponse reponse = new Reponse();
            reponse.setContenu(texte);
            reponse.setEstCorrecte(correcteCheckBox.isSelected());
            reponses.add(reponse);

            nouvelleReponseField.clear();
            correcteCheckBox.setSelected(false);
        } else {
            showAlert("Erreur", "La réponse ne peut pas être vide.");
        }
    }

    // Enregistrer la question et ses réponses
    @FXML
    private void ajouterQuestion() {
        try {
            String contenu = contenuField.getText().trim();

            // Vérifier que le contenu de la question n'est pas vide
            if (contenu.isEmpty()) {
                showAlert("Erreur de saisie", "Le contenu de la question ne peut pas être vide.");
                return;
            }

            // Vérifier qu'il y a au moins deux réponses
            if (reponses.size() < 2) {
                showAlert("Erreur de saisie", "Veuillez ajouter au moins deux réponses.");
                return;
            }

            // Vérifier qu'il y a au moins une réponse correcte
            boolean hasCorrectAnswer = reponses.stream().anyMatch(Reponse::isEstCorrecte);
            if (!hasCorrectAnswer) {
                showAlert("Erreur de saisie", "Veuillez marquer au moins une réponse comme correcte.");
                return;
            }

            // Créer la question et l'associer au quiz
            Question question = new Question();
            question.setContenu(contenu);

            Quiz quiz = new Quiz();
            quiz.setId(quizId);
            question.setQuiz(quiz);

            // Enregistrer la question
            questionService.ajouter(question);

            // Enregistrer les réponses associées à la question
            for (Reponse reponse : reponses) {
                reponse.setQuestion(question);
                reponseService.ajouter(reponse);
            }

            showAlert("Succès", "Question ajoutée avec succès.");
            retourALaListe();

        } catch (Exception e) {
            showAlert("Erreur", "Une erreur s'est produite : " + e.getMessage());
        }
    }

    // Retour à la liste des questions
    @FXML
    private void retourALaListe() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeQuestion.fxml"));
            Parent root = loader.load();

            ListeQuestionController controller = loader.getController();
            controller.filterByQuizId(quizId); // Affiche uniquement les questions du quiz

            Stage stage = (Stage) contenuField.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
        } catch (IOException e) {
            showAlert("Erreur", "Échec du chargement de la liste des questions.");
        }
    }

    // Afficher une alerte d'information
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
