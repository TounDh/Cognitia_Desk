package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.models.Reponse;
import tn.esprit.services.ReponseService;

import java.io.IOException;
import java.sql.SQLException;

public class ModifierReponseController {
    @FXML private TextField contenuField;
    @FXML private CheckBox estCorrecteCheck;

    private Reponse reponse;
    private final ReponseService reponseService = new ReponseService();

    public void setReponse(Reponse reponse) {
        this.reponse = reponse;
        contenuField.setText(reponse.getContenu());
        estCorrecteCheck.setSelected(reponse.isEstCorrecte());
    }

    @FXML
    private void modifierReponse() {
        reponse.setContenu(contenuField.getText());
        reponse.setEstCorrecte(estCorrecteCheck.isSelected());

        try {
            reponseService.modifier(reponse); // ⚠️ peut lancer SQLException → try/catch obligatoire
            // Fermer la fenêtre après modification
            Stage stage = (Stage) contenuField.getScene().getWindow();
            stage.close();
        } catch (SQLException e) {
            e.printStackTrace();
            // Affichage d’une alerte en cas d’erreur
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur SQL");
            alert.setHeaderText("Échec de la modification");
            alert.setContentText("Une erreur est survenue lors de la modification de la réponse.");
            alert.showAndWait();
        }
    }

    @FXML
    private void retourListeReponses() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeReponse.fxml"));
            Parent root = loader.load();

            ListeReponseController controller = loader.getController();
            controller.setQuestion(reponse.getQuestion()); // On renvoie à la question d'origine

            Stage stage = (Stage) contenuField.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Impossible de revenir à la liste des réponses.");
            alert.showAndWait();
        }
    }

}
