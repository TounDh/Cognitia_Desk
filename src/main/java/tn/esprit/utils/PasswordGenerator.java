package tn.esprit.utils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utilitaire pour générer des mots de passe aléatoires et sécurisés
 */
public class PasswordGenerator {
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()_-+=<>?";
    
    private static final SecureRandom random = new SecureRandom();
    
    /**
     * Génère un mot de passe aléatoire et sécurisé
     * @param length Longueur du mot de passe
     * @param useLower Inclure des lettres minuscules
     * @param useUpper Inclure des lettres majuscules
     * @param useDigits Inclure des chiffres
     * @param useSpecial Inclure des caractères spéciaux
     * @return Le mot de passe généré
     */
    public static String generate(int length, boolean useLower, boolean useUpper, boolean useDigits, boolean useSpecial) {
        if (length < 8) {
            throw new IllegalArgumentException("La longueur du mot de passe doit être d'au moins 8 caractères");
        }
        
        // Vérifier qu'au moins un type de caractère est utilisé
        if (!useLower && !useUpper && !useDigits && !useSpecial) {
            throw new IllegalArgumentException("Au moins un type de caractère doit être utilisé");
        }
        
        // Construire le pool de caractères
        StringBuilder pool = new StringBuilder();
        if (useLower) pool.append(LOWERCASE);
        if (useUpper) pool.append(UPPERCASE);
        if (useDigits) pool.append(DIGITS);
        if (useSpecial) pool.append(SPECIAL);
        
        // Générer le mot de passe
        List<Character> result = new ArrayList<>();
        
        // Ajouter au moins un caractère de chaque type demandé
        if (useLower) result.add(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        if (useUpper) result.add(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        if (useDigits) result.add(DIGITS.charAt(random.nextInt(DIGITS.length())));
        if (useSpecial) result.add(SPECIAL.charAt(random.nextInt(SPECIAL.length())));
        
        // Compléter avec des caractères aléatoires
        for (int i = result.size(); i < length; i++) {
            result.add(pool.charAt(random.nextInt(pool.length())));
        }
        
        // Mélanger les caractères
        Collections.shuffle(result, random);
        
        // Convertir en chaîne
        StringBuilder password = new StringBuilder();
        for (Character c : result) {
            password.append(c);
        }
        
        return password.toString();
    }
    
    /**
     * Génère un mot de passe aléatoire avec des paramètres par défaut
     * @return Le mot de passe généré
     */
    public static String generateDefault() {
        return generate(12, true, true, true, true);
    }
}
