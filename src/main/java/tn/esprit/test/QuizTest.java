package tn.esprit.test;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import tn.esprit.utils.CohereClient;
import tn.esprit.models.User;
import tn.esprit.services.SessionManager;
import tn.esprit.services.SessionPersistenceManager;
import tn.esprit.services.UserService;
import tn.esprit.exceptions.UserNotFoundException;
import tn.esprit.utils.DatabaseSetup;
import tn.esprit.utils.DatabaseSetupCommentaire;
import tn.esprit.utils.DatabaseSetupCommentaireUserId;
import tn.esprit.utils.DatabaseSetupParticipation;
import tn.esprit.utils.DatabaseSetupEventReaction;

import java.io.IOException;
import java.sql.SQLException;

public class QuizTest extends Application {
    public static Stage primaryStage; // 👈 On rend ça public et static

    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    @Override
    public void start(Stage primaryStage) throws Exception {
        QuizTest.primaryStage = primaryStage;

        // Exécuter les scripts SQL pour configurer la base de données
        try {
            boolean setupSuccess = DatabaseSetup.setupAccountLockingFields();
            if (setupSuccess) {
                System.out.println("Configuration des champs de verrouillage de compte réussie !");
            } else {
                System.err.println("Erreur lors de la configuration des champs de verrouillage de compte.");
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la configuration des champs de verrouillage de compte : " + e.getMessage());
            e.printStackTrace();
        }

        // Configurer la table commentaire
        try {
            DatabaseSetupCommentaire.setupCommentaireTable();
        } catch (Exception e) {
            System.err.println("Erreur lors de la configuration de la table commentaire : " + e.getMessage());
            e.printStackTrace();
        }

        // Configurer la colonne user_id dans la table commentaire
        try {
            DatabaseSetupCommentaireUserId.setupUserIdField();
        } catch (Exception e) {
            System.err.println("Erreur lors de la configuration de la colonne user_id : " + e.getMessage());
            e.printStackTrace();
        }

        // Configurer la table participation
        try {
            DatabaseSetupParticipation.setupParticipationTable();
        } catch (Exception e) {
            System.err.println("Erreur lors de la configuration de la table participation : " + e.getMessage());
            e.printStackTrace();
        }

        // Configurer la table event_reaction
        try {
            DatabaseSetupEventReaction.setupEventReactionTable();
        } catch (Exception e) {
            System.err.println("Erreur lors de la configuration de la table event_reaction : " + e.getMessage());
            e.printStackTrace();
        }

        // Ajouter un gestionnaire d'événements pour la fermeture de l'application
        primaryStage.setOnCloseRequest(event -> {
            // Si un utilisateur est connecté, sauvegarder sa session
            if (SessionManager.isUserLoggedIn()) {
                User currentUser = SessionManager.getCurrentUser();
                if (currentUser != null) {
                    SessionPersistenceManager.saveSession(currentUser);
                    System.out.println("Session sauvegardée pour l'utilisateur: " + currentUser.getEmail());
                }
            }
        });

        // Vérifier s'il existe une session sauvegardée
        if (SessionPersistenceManager.sessionExists()) {
            String email = SessionPersistenceManager.loadSessionEmail();
            if (email != null && !email.isEmpty()) {
                try {
                    // Tenter de charger l'utilisateur et de le connecter automatiquement
                    UserService userService = new UserService();
                    User user = userService.getUserByEmail(email);
                    if (user != null) {
                        SessionManager.setCurrentUser(user, true);
                        String role = user.getRoles();

                        // Rediriger vers la page appropriée en fonction du rôle
                        if (role != null && role.contains("ROLE_ADMIN")) {
                            Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/admin_dashboard.fxml")));
                            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
                            primaryStage.setScene(scene);
                        } else {
                            // Pour les autres rôles (non-admin), charger EventList.fxml
                            Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/EventList.fxml")));
                            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
                            primaryStage.setScene(scene);
                        }

                        primaryStage.setTitle("Cognitia Application");
                        primaryStage.setMaximized(true);
                        primaryStage.show();
                        return; // Sortir de la méthode pour éviter de charger la page de connexion
                    }
                } catch (UserNotFoundException | SQLException | IOException e) {
                    System.out.println("Erreur lors de la connexion automatique: " + e.getMessage());
                    // En cas d'erreur, continuer et afficher la page de connexion
                }
            }
        }

        // Si aucune session n'existe ou si la connexion automatique a échoué, afficher la page de connexion
        Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/Login.fxml")));
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setTitle("Cognitia Application");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public static void showInstructeursList() throws IOException {
        Parent root = FXMLLoader.load(QuizTest.class.getResource("/apprenantsList.fxml"));
        primaryStage.setScene(new Scene(root, WIDTH, HEIGHT));
        primaryStage.setTitle("Ma Liste");
    }

    @Override
    public void stop() {
        // Fermer l'exécuteur de tâches asynchrones de CohereClient
        try {
            CohereClient.shutdown();
            System.out.println("Exécuteur de tâches asynchrones de CohereClient fermé.");
        } catch (Exception e) {
            System.err.println("Erreur lors de la fermeture de l'exécuteur de tâches asynchrones : " + e.getMessage());
        }
    }

}
