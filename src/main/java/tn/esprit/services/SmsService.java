package tn.esprit.services;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service pour l'envoi et la vérification de SMS
 */
public class SmsService {
    // Informations d'identification Twilio
    private static final String ACCOUNT_SID = "AC90780710d1f9ec43ee7660212efc5524";
    private static final String AUTH_TOKEN = "985c9f8f59409eb23129ede72b664fe8";
    private static final String TWILIO_PHONE_NUMBER = "+17178835906";

    // Mode développement (pas d'envoi réel de SMS)
    private static final boolean DEV_MODE = false;

    // Stockage des codes de vérification avec leur date d'expiration
    private static final Map<String, CodeInfo> verificationCodes = new HashMap<>();

    // Durée de validité du code en minutes
    private static final int CODE_VALIDITY_MINUTES = 15;

    // Longueur du code de vérification
    private static final int CODE_LENGTH = 6;

    /**
     * Initialise le client Twilio
     */
    private static void initTwilio() {
        if (!DEV_MODE) {
            Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        }
    }

    /**
     * Envoie un code de vérification par SMS
     * @param phoneNumber Numéro de téléphone du destinataire
     * @return Le code de vérification généré
     */
    public String sendVerificationCode(String phoneNumber) {
        // Générer un code aléatoire
        String code = generateRandomCode(CODE_LENGTH);

        // Calculer la date d'expiration
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(CODE_VALIDITY_MINUTES);

        // Stocker le code avec sa date d'expiration
        verificationCodes.put(phoneNumber, new CodeInfo(code, expiryTime));

        // En mode développement, on simule l'envoi de SMS
        if (DEV_MODE) {
            System.out.println("\n========== SIMULATION D'ENVOI DE SMS ==========\n");
            System.out.println("Destinataire : " + phoneNumber);
            System.out.println("Message : Votre code de vérification pour Cognitia est : " + code);
            System.out.println("Ce code est valable pendant " + CODE_VALIDITY_MINUTES + " minutes.");
            System.out.println("\n==============================================\n");
            return code;
        }

        // Initialiser Twilio
        initTwilio();

        try {
            // Formater le numéro de téléphone au format international si nécessaire
            String formattedPhoneNumber = formatPhoneNumber(phoneNumber);

            System.out.println("Envoi d'un SMS au numéro : " + formattedPhoneNumber);

            // Envoyer le SMS
            Message message = Message.creator(
                    new PhoneNumber(formattedPhoneNumber),
                    new PhoneNumber(TWILIO_PHONE_NUMBER),
                    "Votre code de vérification pour Cognitia est : " + code + ". Ce code est valable pendant " + CODE_VALIDITY_MINUTES + " minutes."
            ).create();

            System.out.println("SMS envoyé avec succès !");
            System.out.println("ID du message : " + message.getSid());
            System.out.println("Statut du message : " + message.getStatus());
            return code;
        } catch (com.twilio.exception.ApiException e) {
            System.err.println("Erreur Twilio lors de l'envoi du SMS : " + e.getMessage());
            System.err.println("Code d'erreur : " + e.getCode());
            System.err.println("Plus d'informations : " + e.getMoreInfo());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.err.println("Erreur inattendue lors de l'envoi du SMS : " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Vérifie si le code fourni est valide pour le numéro de téléphone spécifié
     * @param phoneNumber Numéro de téléphone
     * @param code Code de vérification à vérifier
     * @return true si le code est valide, false sinon
     */
    public boolean verifyCode(String phoneNumber, String code) {
        // Vérifier si un code existe pour ce numéro de téléphone
        if (!verificationCodes.containsKey(phoneNumber)) {
            return false;
        }

        CodeInfo codeInfo = verificationCodes.get(phoneNumber);

        // Vérifier si le code n'est pas expiré
        if (LocalDateTime.now().isAfter(codeInfo.expiryTime)) {
            // Supprimer le code expiré
            verificationCodes.remove(phoneNumber);
            return false;
        }

        // Vérifier si le code correspond
        boolean isValid = codeInfo.code.equals(code);

        // Si le code est valide, le supprimer pour qu'il ne puisse pas être réutilisé
        if (isValid) {
            verificationCodes.remove(phoneNumber);
        }

        return isValid;
    }

    /**
     * Génère un code aléatoire de la longueur spécifiée
     * @param length Longueur du code
     * @return Le code généré
     */
    private String generateRandomCode(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10)); // Ajouter un chiffre aléatoire entre 0 et 9
        }

        return sb.toString();
    }

    /**
     * Formate le numéro de téléphone au format international
     * @param phoneNumber Numéro de téléphone à formater
     * @return Le numéro de téléphone formaté
     */
    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            throw new IllegalArgumentException("Le numéro de téléphone ne peut pas être vide");
        }

        // Supprimer les espaces, tirets et parenthèses
        String cleaned = phoneNumber.replaceAll("[\\s\\-()]", "");

        // Si le numéro ne commence pas par +, ajouter le code pays de la Tunisie (+216)
        if (!cleaned.startsWith("+")) {
            // Si le numéro commence par 0, le remplacer par le code pays
            if (cleaned.startsWith("0")) {
                cleaned = "+216" + cleaned.substring(1);
            } else {
                cleaned = "+216" + cleaned;
            }
        }

        // Vérifier que le numéro est au format E.164 (format international)
        if (!cleaned.matches("\\+[1-9]\\d{1,14}")) {
            System.err.println("Attention: Le numéro " + cleaned + " ne semble pas être au format international E.164");
        }

        return cleaned;
    }

    /**
     * Vérifie si le service est en mode développement
     * @return true si le service est en mode développement, false sinon
     */
    public boolean isDevMode() {
        return DEV_MODE;
    }

    /**
     * Classe interne pour stocker les informations du code
     */
    private static class CodeInfo {
        private final String code;
        private final LocalDateTime expiryTime;

        public CodeInfo(String code, LocalDateTime expiryTime) {
            this.code = code;
            this.expiryTime = expiryTime;
        }
    }
}
