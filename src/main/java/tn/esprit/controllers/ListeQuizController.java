    package tn.esprit.controllers;

    import javafx.fxml.FXML;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.scene.control.Button;
    import javafx.scene.control.Label;
    import javafx.scene.layout.HBox;
    import javafx.scene.layout.Priority;
    import javafx.scene.layout.VBox;
    import javafx.stage.Stage;
    import tn.esprit.models.Quiz;
    import tn.esprit.services.QuizService;
    import tn.esprit.test.MainFx;
    import tn.esprit.test.QuizTest;

    import java.io.IOException;
    import java.util.List;

    public class ListeQuizController {

        @FXML private VBox quizContainer;
        private final QuizService quizService = new QuizService();

        @FXML
        public void initialize() {
            afficherTousLesQuiz();
        }

        private void afficherTousLesQuiz() {
            quizContainer.getChildren().clear();
            List<Quiz> quizList = quizService.afficher();

            for (Quiz quiz : quizList) {
                VBox quizCard = creerCarteQuiz(quiz);
                quizContainer.getChildren().add(quizCard);
            }
        }

        private VBox creerCarteQuiz(Quiz quiz) {
            VBox card = new VBox(10);
            card.setStyle("-fx-padding: 15; -fx-background-color: #ffffff; -fx-background-radius: 10; "
                    + "-fx-border-radius: 10; -fx-border-color: #dddddd; -fx-border-width: 1; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 10, 0.5, 0, 0);");

            Label titreLabel = new Label(quiz.getTitre());
            titreLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            Label coursLabel = new Label("📘 Cours ID: " + quiz.getCoursId());
            Label instructeurLabel = new Label("👨‍🏫 Instructeur ID: " + quiz.getInstructeurId());
            Label tempsLabel = new Label("⏱ Durée: " + quiz.getTempsMax() + " secondes");

            String infoStyle = "-fx-font-size: 14px; -fx-text-fill: #555;";
            coursLabel.setStyle(infoStyle);
            instructeurLabel.setStyle(infoStyle);
            tempsLabel.setStyle(infoStyle);

            HBox boutonsBox = new HBox(10);

            Button questionsBtn = new Button("Questions");
            questionsBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");
            questionsBtn.setOnAction(e -> naviguerVersQuestions(quiz));

            Button modifierBtn = new Button("Modifier");
            modifierBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
            modifierBtn.setOnAction(e -> naviguerVersModification(quiz));

            Button supprimerBtn = new Button("Supprimer");
            supprimerBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            supprimerBtn.setOnAction(e -> supprimerQuiz(quiz));

            boutonsBox.getChildren().addAll(questionsBtn, modifierBtn, supprimerBtn);
            boutonsBox.setSpacing(10);

            card.getChildren().addAll(titreLabel, coursLabel, instructeurLabel, tempsLabel, boutonsBox);

            return card;
        }

        @FXML
        private void naviguerVersAjout() {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/ajoutQuiz.fxml"));
                Stage stage = (Stage) quizContainer.getScene().getWindow();

                stage.setResizable(true); // Permet au stage de se redimensionner
                stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
                stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

                stage.setScene(new Scene(root));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void naviguerVersModification(Quiz quiz) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/modifierQuiz.fxml"));
                Parent root = loader.load();

                ModifierQuizController controller = loader.getController();
                controller.setQuiz(quiz);

                Stage stage = (Stage) quizContainer.getScene().getWindow();

                stage.setResizable(true); // Permet au stage de se redimensionner
                stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
                stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

                stage.setScene(new Scene(root));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Ajoutez cette méthode pour naviguer vers la liste des questions
        private void naviguerVersQuestions(Quiz quiz) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/listeQuestion.fxml"));
                Parent root = loader.load();

                ListeQuestionController controller = loader.getController();
                // Vous devrez peut-être ajouter une méthode dans ListeQuestionController
                // pour filtrer les questions par quiz
                controller.filterByQuizId(quiz.getId());

                Stage stage = (Stage) quizContainer.getScene().getWindow();

                stage.setResizable(true); // Permet au stage de se redimensionner
                stage.setWidth(stage.getWidth()); // Laisse la largeur inchangée
                stage.setHeight(stage.getHeight()); // Laisse la hauteur inchangée

                stage.setScene(new Scene(root));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void supprimerQuiz(Quiz quiz) {
            quizService.supprimer(quiz.getId());
            afficherTousLesQuiz();
        }

        private void chargerScene(String fxmlPath) {
            try {
                Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
                Stage stage = (Stage) quizContainer.getScene().getWindow();
                stage.setScene(new Scene(root));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }