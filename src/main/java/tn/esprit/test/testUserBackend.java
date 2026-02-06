package tn.esprit.test;

import tn.esprit.models.User;
import tn.esprit.services.UserService;
import tn.esprit.utils.MyDataBase;
import tn.esprit.exceptions.UserAlreadyExistsException;
import tn.esprit.exceptions.UserNotFoundException;



import java.sql.SQLException;
import java.util.List;


public class testUserBackend {
    public static void main(String[] args) {
        try {
            UserService userService = new UserService();

            // 1. Test d'insertion (Apprenant)
            System.out.println("=== TEST INSERTION APPRENANT ===");
            User nouvelApprenant = new User();
            nouvelApprenant.setUsername("apprenant1");
            nouvelApprenant.setEmail("apprenant1@test.com");
            nouvelApprenant.setPassword("pass123");
            nouvelApprenant.setFirstName("Jean");
            nouvelApprenant.setLastName("Dupont");
            nouvelApprenant.setPhoneNumber("0612345678");
            nouvelApprenant.setLevel(1);
            nouvelApprenant.setInterests(List.of("Java", "Spring"));

            User apprenantCree = userService.registerApprenant(nouvelApprenant);
            System.out.println("Apprenant créé avec ID: " + apprenantCree.getId());

            // 2. Test d'insertion (Instructeur)
            System.out.println("\n=== TEST INSERTION INSTRUCTEUR ===");
            User nouvelInstructeur = new User();
            nouvelInstructeur.setUsername("instructeur1");
            nouvelInstructeur.setEmail("instructeur1@test.com");
            nouvelInstructeur.setPassword("pass456");
            nouvelInstructeur.setFirstName("Marie");
            nouvelInstructeur.setLastName("Martin");
            nouvelInstructeur.setPhoneNumber("0698765432");
            nouvelInstructeur.setBiographie("Expert en Java avec 10 ans d'expérience");
            nouvelInstructeur.setPhoto("marie.jpg");

            User instructeurCree = userService.addInstructeur(nouvelInstructeur);
            System.out.println("Instructeur créé avec ID: " + instructeurCree.getId());

            // 3. Test de récupération par rôle
            System.out.println("\n=== TEST RECUPERATION PAR ROLE ===");
            List<User> apprenants = userService.getUsersByRole("ROLE_APPRENANT");
            System.out.println("Nombre d'apprenants: " + apprenants.size());
            apprenants.forEach(a -> System.out.println(a.getFirstName() + " " + a.getLastName()));

            List<User> instructeurs = userService.getUsersByRole("ROLE_INSTRUCTEUR");
            System.out.println("Nombre d'instructeurs: " + instructeurs.size());
            instructeurs.forEach(i -> System.out.println(i.getFirstName() + " " + i.getLastName()));

            // 4. Test de mise à jour
            System.out.println("\n=== TEST MISE A JOUR ===");
            apprenantCree.setFirstName("Jean-Pierre");
            apprenantCree.setLevel(2);
            User apprenantModifie = userService.updateUser(apprenantCree);
            System.out.println("Apprenant modifié: " + apprenantModifie.getFirstName() + " niveau " + apprenantModifie.getLevel());

            // 5. Test de suppression
            System.out.println("\n=== TEST SUPPRESSION ===");
            System.out.println("Suppression de l'apprenant ID: " + apprenantCree.getId());
            userService.deleteUser(apprenantCree.getId());
            System.out.println("Suppression réussie!");

            // Vérification suppression
            try {
                userService.getUserById(apprenantCree.getId());
                System.err.println("ERREUR: L'utilisateur devrait être supprimé");
            } catch (UserNotFoundException e) {
                System.out.println("Test de suppression validé: " + e.getMessage());
            }

            // 6. Tests de login
            System.out.println("\n=== TESTS DE LOGIN ===");

            // 6.1 Test login réussi (instructeur)
            System.out.println("\n--- Test login réussi ---");
            User loggedIn = userService.login("instructeur1@test.com", "pass456");
            System.out.println("Login réussi! Bonjour " + loggedIn.getFirstName() + " " + loggedIn.getLastName());
            System.out.println("Dernière connexion: " + loggedIn.getLastConnexion());

            // 6.2 Test mauvais mot de passe
            System.out.println("\n--- Test mauvais mot de passe ---");
            try {
                userService.login("instructeur1@test.com", "mauvaispass");
                System.err.println("ERREUR: Le login aurait dû échouer");
            } catch (UserNotFoundException e) {
                System.out.println("Test réussi: " + e.getMessage());
            }

            // 6.3 Test email inexistant
            System.out.println("\n--- Test email inexistant ---");
            try {
                userService.login("inexistant@test.com", "anypass");
                System.err.println("ERREUR: Le login aurait dû échouer");
            } catch (UserNotFoundException e) {
                System.out.println("Test réussi: " + e.getMessage());
            }

            // 6.4 Test compte désactivé (si implémenté)
            // (Ajoutez cette partie si vous avez un champ is_active dans votre table)

        } catch (UserAlreadyExistsException e) {
            System.err.println("Erreur: Email déjà utilisé - " + e.getMessage());
        } catch (UserNotFoundException e) {
            System.err.println("Erreur: Utilisateur non trouvé - " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Erreur SQL: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Nettoyage
            MyDataBase.getInstance().closeConnection();
        }
    }
}