package tn.esprit.services;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

/**
 * Service pour l'envoi d'emails
 */
public class EmailService {
    // Mode de développement (pas d'envoi réel d'email)
    private static final boolean DEV_MODE = false;

    /**
     * Vérifie si le service est en mode développement
     * @return true si le service est en mode développement, false sinon
     */
    public boolean isDevMode() {
        return DEV_MODE;
    }

    // Paramètres d'authentification pour Gmail
    private static final String EMAIL_USERNAME = "oussema.riahi555@gmail.com"; // Adresse email de l'application
    private static final String EMAIL_PASSWORD = "ygcn dxyy fnir zemt"; // Mot de passe d'application

    /**
     * Envoie un email avec le code de vérification
     * @param to Adresse email du destinataire
     * @param code Code de vérification
     * @return true si l'email a été envoyé avec succès, false sinon
     */
    public boolean sendVerificationCode(String to, String code) {
        // En mode développement, on simule l'envoi d'email
        if (DEV_MODE) {
            System.out.println("========== SIMULATION D'ENVOI D'EMAIL ==========");
            System.out.println("Destinataire : " + to);
            System.out.println("Objet : Code de vérification pour réinitialisation de mot de passe");
            System.out.println("Code de vérification : " + code);
            System.out.println("=================================================");
            return true;
        }

        // Configuration des propriétés pour le serveur SMTP de Gmail
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        props.put("mail.debug", "true"); // Activer le débogage

        // Création de la session avec authentification
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
            }
        });

        try {
            // Création du message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject("Code de vérification pour réinitialisation de mot de passe");

            // Corps du message
            String htmlContent = "<html><body>"
                    + "<h2>Réinitialisation de mot de passe</h2>"
                    + "<p>Vous avez demandé à réinitialiser votre mot de passe.</p>"
                    + "<p>Voici votre code de vérification : <strong style='font-size: 18px; color: #007bff;'>" + code + "</strong></p>"
                    + "<p>Ce code est valable pendant 15 minutes.</p>"
                    + "<p>Si vous n'avez pas demandé cette réinitialisation, veuillez ignorer cet email.</p>"
                    + "<p>Cordialement,<br>L'équipe Cognitia</p>"
                    + "</body></html>";

            message.setContent(htmlContent, "text/html; charset=utf-8");

            // Envoi du message
            Transport.send(message);
            System.out.println("Email envoyé avec succès à " + to);
            return true;
        } catch (MessagingException e) {
            System.err.println("Erreur lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Envoie un email avec les identifiants de connexion à un nouvel instructeur
     * @param to Adresse email du destinataire
     * @param firstName Prénom de l'instructeur
     * @param lastName Nom de l'instructeur
     * @param password Mot de passe généré
     * @return true si l'email a été envoyé avec succès, false sinon
     */
    public boolean sendInstructorCredentials(String to, String firstName, String lastName, String password) {
        // En mode développement, on simule l'envoi d'email
        if (DEV_MODE) {
            System.out.println("\n========== SIMULATION D'ENVOI D'EMAIL ==========\n");
            System.out.println("Type : Identifiants de connexion pour nouvel instructeur");
            System.out.println("Destinataire : " + to);
            System.out.println("Objet : Bienvenue sur la plateforme Cognitia - Vos identifiants de connexion");
            System.out.println("\nContenu de l'email :\n");
            System.out.println("Bonjour " + firstName + " " + lastName + ",");
            System.out.println("Nous sommes ravis de vous accueillir en tant qu'instructeur sur notre plateforme de formation en ligne.");
            System.out.println("\nVoici vos identifiants de connexion :");
            System.out.println("Email : " + to);
            System.out.println("Mot de passe : " + password);
            System.out.println("\nNous vous recommandons de changer votre mot de passe après votre première connexion.");
            System.out.println("\n=================================================\n");
            return true;
        }

        // Configuration des propriétés pour le serveur SMTP de Gmail
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        // Création de la session avec authentification
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
            }
        });

        try {
            // Création du message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject("Bienvenue sur la plateforme Cognitia - Vos identifiants de connexion");

            // Corps du message
            String htmlContent = "<html><body style='font-family: Arial, sans-serif; line-height: 1.6;'>"
                    + "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 5px;'>"
                    + "<h2 style='color: #3498db;'>Bienvenue sur la plateforme Cognitia</h2>"
                    + "<p>Bonjour " + firstName + " " + lastName + ",</p>"
                    + "<p>Nous sommes ravis de vous accueillir en tant qu'instructeur sur notre plateforme de formation en ligne.</p>"
                    + "<p>Voici vos identifiants de connexion :</p>"
                    + "<div style='background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 15px 0;'>"
                    + "<p><strong>Email :</strong> " + to + "</p>"
                    + "<p><strong>Mot de passe :</strong> " + password + "</p>"
                    + "</div>"
                    + "<p>Nous vous recommandons de changer votre mot de passe après votre première connexion.</p>"
                    + "<p>Pour vous connecter, rendez-vous sur <a href='http://www.cognitia.tn'>www.cognitia.tn</a> et cliquez sur 'Se connecter'.</p>"
                    + "<p>Si vous avez des questions, n'hésitez pas à contacter notre équipe de support.</p>"
                    + "<p>Cordialement,<br>L'équipe Cognitia</p>"
                    + "</div>"
                    + "</body></html>";

            message.setContent(htmlContent, "text/html; charset=utf-8");

            // Envoi du message
            Transport.send(message);
            System.out.println("Email avec identifiants envoyé avec succès à " + to);
            return true;
        } catch (MessagingException e) {
            System.err.println("Erreur lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
