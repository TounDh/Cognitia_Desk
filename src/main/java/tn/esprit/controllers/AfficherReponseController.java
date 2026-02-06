package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import tn.esprit.models.Question;
import tn.esprit.models.Reponse;
import tn.esprit.services.ReponseService;

import java.util.List;

public class AfficherReponseController {

    @FXML
    private VBox reponsesContainer;

    private final ReponseService reponseService = new ReponseService();

    public void setQuestion(Question question) {
        chargerReponses(question);
    }

    private void chargerReponses(Question question) {
        reponsesContainer.getChildren().clear();

        try {
            List<Reponse> reponses = reponseService.getByQuestionId(question.getId());

            if (reponses.isEmpty()) {
                afficherMessageVide("Aucune réponse disponible");
                return;
            }

            for (Reponse reponse : reponses) {
                reponsesContainer.getChildren().add(creerCarteReponse(reponse));
            }
        } catch (Exception e) {
            afficherMessageVide("Erreur de chargement des réponses");
        }
    }

    private void afficherMessageVide(String message) {
        Label emptyLabel = new Label(message);
        emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
        reponsesContainer.getChildren().add(emptyLabel);
    }

    private VBox creerCarteReponse(Reponse reponse) {
        VBox card = new VBox(10);
        card.setStyle("-fx-padding: 15; -fx-background-color: #ffffff; -fx-background-radius: 5; "
                + "-fx-border-radius: 5; -fx-border-color: #dddddd; -fx-border-width: 1;");

        Label contenuLabel = new Label("Réponse : " + reponse.getContenu());
        contenuLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #000000;");

        HBox buttonsBox = new HBox(10);
        buttonsBox.setStyle("-fx-alignment: CENTER;");

        Button deleteBtn = new Button("Supprimer");

        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> supprimerReponse(reponse));

        buttonsBox.getChildren().add(deleteBtn);
        card.getChildren().addAll(contenuLabel, buttonsBox);

        return card;
    }

    private void supprimerReponse(Reponse reponse) {
        try {
            reponseService.supprimer(reponse.getId());
            chargerReponses(reponse.getQuestion());  // Recharger les réponses de la question
        } catch (Exception e) {
            afficherMessageVide("Erreur lors de la suppression de la réponse");
        }
    }
}
