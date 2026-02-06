package tn.esprit.services;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service pour la gestion des codes de vérification
 */
public class VerificationCodeService {
    // Map pour stocker les codes de vérification avec leur date d'expiration
    private static final Map<String, CodeInfo> verificationCodes = new HashMap<>();
    
    // Durée de validité du code en minutes
    private static final int CODE_VALIDITY_MINUTES = 15;
    
    // Longueur du code de vérification
    private static final int CODE_LENGTH = 6;
    
    /**
     * Génère un code de vérification pour l'email spécifié
     * @param email Email de l'utilisateur
     * @return Le code de vérification généré
     */
    public String generateCode(String email) {
        // Générer un code aléatoire
        String code = generateRandomCode(CODE_LENGTH);
        
        // Calculer la date d'expiration
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(CODE_VALIDITY_MINUTES);
        
        // Stocker le code avec sa date d'expiration
        verificationCodes.put(email, new CodeInfo(code, expiryTime));
        
        return code;
    }
    
    /**
     * Vérifie si le code fourni est valide pour l'email spécifié
     * @param email Email de l'utilisateur
     * @param code Code de vérification à vérifier
     * @return true si le code est valide, false sinon
     */
    public boolean verifyCode(String email, String code) {
        // Vérifier si un code existe pour cet email
        if (!verificationCodes.containsKey(email)) {
            return false;
        }
        
        CodeInfo codeInfo = verificationCodes.get(email);
        
        // Vérifier si le code n'est pas expiré
        if (LocalDateTime.now().isAfter(codeInfo.expiryTime)) {
            // Supprimer le code expiré
            verificationCodes.remove(email);
            return false;
        }
        
        // Vérifier si le code correspond
        boolean isValid = codeInfo.code.equals(code);
        
        // Si le code est valide, le supprimer pour qu'il ne puisse pas être réutilisé
        if (isValid) {
            verificationCodes.remove(email);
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
