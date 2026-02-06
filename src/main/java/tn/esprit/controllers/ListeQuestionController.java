package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import tn.esprit.models.Question;
import tn.esprit.services.QuestionService;

import java.io.IOException;
import java.util.List;

public class ListeQuestionController {
    @FXML private VBox questionsContainer;
    private int quizId = -1;

    private final QuestionService questionService = new QuestionService();

    @FXML
    public void initialize() {
        // Debug: Vérifiez que le conteneur est accessible
        System.out.println("Initialisation du contrôleur - questionsContainer: " + questionsContainer);
        chargerQuestions();
    }

    private void chargerQuestions() {
        // Debug: Vérifiez que la méthode est appelée
        System.out.println("Chargement des questions...");

        questionsContainer.getChildren().clear();

        try {
            List<Question> questions = questionService.getAll();
            // Debug: Vérifiez le nombre de questions récupérées
            System.out.println("Nombre de questions trouvées: " + questions.size());

            if (questions.isEmpty()) {
                afficherMessageVide("Aucune question disponible");
                return;
            }

            for (Question question : questions) {
                // Debug: Affichez chaque question dans la console
                System.out.println("Ajout de la question: " + question.getId());

                questionsContainer.getChildren().add(creerCarteQuestion(question));
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement: " + e.getMessage());
            e.printStackTrace();
            afficherMessageVide("Erreur de chargement des questions");
        }
    }

    private void afficherMessageVide(String message) {
        Label emptyLabel = new Label(message);
        emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
        questionsContainer.getChildren().add(emptyLabel);
    }

    private VBox creerCarteQuestion(Question question) {
        VBox card = new VBox(10);
        card.setStyle("-fx-padding: 15; -fx-background-color: #ffffff; -fx-background-radius: 8; "
                + "-fx-border-radius: 8; -fx-border-color: #dddddd; -fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 10, 0.5, 0, 0);");

        // Contenu de la question sécurisé
        String contenu = question.getContenu() != null ? question.getContenu() : "Contenu indisponible";
        String contenuTronque = contenu.length() > 50 ? contenu.substring(0, 50) + "..." : contenu;

        Label contentLabel = new Label("Contenu : " + contenuTronque);
        contentLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333333;");

        // Quiz associé (protection contre null)
        String quizInfo = (question.getQuiz() != null)
                ? "Quiz associé : Quiz #" + question.getQuiz().getId()
                : "Quiz non associé";

        Label quizLabel = new Label(quizInfo);
        quizLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #777777;");

        // Boutons d'action
        HBox buttonsBox = new HBox(10);
        buttonsBox.setStyle("-fx-alignment: CENTER;");

        Button viewBtn = new Button("Voir");
        Button answersBtn = new Button("Voir Réponses");
        Button editBtn = new Button("Modifier");
        Button deleteBtn = new Button("Supprimer");

        // Style des boutons avec effets au survol
        viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;");
        viewBtn.setOnMouseEntered(e -> viewBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;"));
        viewBtn.setOnMouseExited(e -> viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;"));

        answersBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-min-width: 100; -fx-background-radius: 5;");
        answersBtn.setOnMouseEntered(e -> answersBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-min-width: 100; -fx-background-radius: 5;"));
        answersBtn.setOnMouseExited(e -> answersBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-min-width: 100; -fx-background-radius: 5;"));

        editBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;");
        editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;"));
        editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;"));

        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;");
        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;"));
        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-min-width: 80; -fx-background-radius: 5;"));

        // Actions des boutons
        viewBtn.setOnAction(e -> afficherDetailsQuestion(question));
        answersBtn.setOnAction(e -> afficherReponsesQuestion(question));
        editBtn.setOnAction(e -> modifierQuestion(question));
        deleteBtn.setOnAction(e -> supprimerQuestion(question));

        // Ajout des éléments dans la carte
        buttonsBox.getChildren().addAll(viewBtn, answersBtn, editBtn, deleteBtn);
        card.getChildren().addAll(contentLabel, quizLabel, buttonsBox);

        return card;
    }

    private void afficherReponsesQuestion(Question question) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeReponse.fxml"));
            Parent root = loader.load();

            ListeReponseController controller = loader.getController();
            controller.setQuestion(question);

            Stage stage = (Stage) questionsContainer.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setTitle("Réponses de la question: " + question.getContenu());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            afficherErreur("Erreur de navigation", e);
        } catch (Exception e) {
            afficherErreur("Erreur inattendue", e);
        }
    }

    private Button creerBouton(String texte, String couleur) {
        Button btn = new Button(texte);
        btn.setStyle("-fx-background-color: " + couleur + "; -fx-text-fill: white;");
        return btn;
    }

    public void filterByQuizId(int quizId) {
        this.quizId = quizId;
        try {
            List<Question> questions = questionService.getByQuizId(quizId);
            questionsContainer.getChildren().clear();

            if (questions.isEmpty()) {
                afficherMessageVide("Aucune question disponible pour ce quiz");
                return;
            }

            for (Question question : questions) {
                questionsContainer.getChildren().add(creerCarteQuestion(question));
            }
        } catch (Exception e) {
            afficherErreur("Erreur de filtrage", e);
        }
    }

    private void afficherDetailsQuestion(Question question) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/afficherQuestion.fxml"));
            Parent root = loader.load();

            AfficherQuestionController controller = loader.getController();
            controller.setQuestion(question);

            Stage stage = (Stage) questionsContainer.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
        } catch (IOException e) {
            afficherErreur("Erreur de navigation", e);
        }
    }

    private void modifierQuestion(Question question) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/modifierQuestion.fxml"));
            Parent root = loader.load();

            ModifierQuestionController controller = loader.getController();
            controller.setQuestion(question);

            Stage stage = (Stage) questionsContainer.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
        } catch (IOException e) {
            afficherErreur("Erreur de navigation", e);
        }
    }

    private void supprimerQuestion(Question question) {
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirmation de suppression");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText("Êtes-vous sûr de vouloir supprimer cette question ?");

        ButtonType oui = new ButtonType("Oui", ButtonBar.ButtonData.YES);
        ButtonType non = new ButtonType("Non", ButtonBar.ButtonData.NO);

        confirmationAlert.getButtonTypes().setAll(oui, non);

        confirmationAlert.showAndWait().ifPresent(response -> {
            if (response == oui) {
                try {
                    questionService.supprimer(question.getId());
                    afficherAlerte("Succès", "Question supprimée avec succès", Alert.AlertType.INFORMATION);
                    filterByQuizId(quizId);
                } catch (Exception e) {
                    afficherErreur("Erreur de suppression", e);
                }
            }
        });
    }


    @FXML
    private void retourALaListeQuiz() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/listeQuiz.fxml"));
            Stage stage = (Stage) questionsContainer.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
        } catch (IOException e) {
            afficherErreur("Erreur de navigation", e);
        }
    }

    @FXML
    private void naviguerVersAjout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajoutQuestion.fxml"));
            Parent root = loader.load();

            AjoutQuestionController controller = loader.getController();
            controller.setQuizId(quizId); // 👈 passage de l'id du quiz

            Stage stage = (Stage) questionsContainer.getScene().getWindow();

            stage.setResizable(true); // Permet au stage de se redimensionner
            stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
            stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

            stage.setScene(new Scene(root));
        } catch (IOException e) {
            afficherErreur("Erreur de navigation", e);
        }
    }


    private void afficherErreur(String titre, Exception e) {
        e.printStackTrace();
        afficherAlerte(titre, e.getMessage(), Alert.AlertType.ERROR);
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}