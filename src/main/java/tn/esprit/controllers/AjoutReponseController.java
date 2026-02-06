package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.models.Question;
import tn.esprit.models.Reponse;
import tn.esprit.services.ReponseService;

import java.io.IOException;
import java.sql.SQLException;

public class AjoutReponseController {
    @FXML private TextField contenuField;
    @FXML private CheckBox estCorrecteCheck;

    private Question question;
    private final ReponseService reponseService = new ReponseService();

    public void setQuestion(Question question) {
        this.question = question;
    }

    @FXML
    private void ajouterReponse() {
        String contenu = contenuField.getText().trim();  // Utilisation de trim() pour supprimer les espaces inutiles
        boolean estCorrecte = estCorrecteCheck.isSelected();

        // Vérification que le champ contenu n'est pas vide
        if (contenu.isEmpty()) {
            showAlert("Erreur de saisie", "Le contenu de la réponse ne peut pas être vide.");
            return;
        }

        Reponse reponse = new Reponse();
        reponse.setContenu(contenu);
        reponse.setEstCorrecte(estCorrecte);
        reponse.setQuestion(question);

        try {
            reponseService.ajouter(reponse);  // 🛠 SQL Exception gérée ici
            retourListeReponses();  // Retour à la liste des réponses
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Une erreur est survenue lors de l'ajout de la réponse !");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    @FXML
    private void retourListeReponses() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeReponse.fxml"));
            Parent root = loader.load();

            ListeReponseController controller = loader.getController();
            controller.setQuestion(question); // 👈 pour recharger les réponses de la question courante

            Stage stage = (Stage) contenuField.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
