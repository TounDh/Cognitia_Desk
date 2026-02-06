package tn.esprit.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Classe utilitaire pour filtrer les mots inappropriés dans les commentaires en utilisant l'API d'APILayer
 */
public class BadWordFilter {
    private static final String API_KEY = "umvUZcQw2x2ioLafGzb7ZIFfQL9zOCaC";
    private static final String API_URL = "https://api.apilayer.com/bad_words";

    /**
     * Filtre les mots inappropriés dans le texte en utilisant l'API d'APILayer
     * @param text Le texte à filtrer
     * @return Le texte avec les mots inappropriés remplacés par des astérisques
     */
    public static String filterBadWords(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        try {
            // Préparer la connexion HTTP
            URL url = new URL(API_URL + "?censor_character=*");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("apikey", API_KEY);
            connection.setRequestProperty("Content-Type", "text/plain");
            connection.setDoOutput(true);

            // Envoyer le texte à filtrer
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = text.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Lire la réponse
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }

                    // Extraire le contenu filtré de la réponse JSON
                    String jsonResponse = response.toString();
                    String filteredContent = extractCensoredContent(jsonResponse);

                    return filteredContent != null ? filteredContent : text;
                }
            } else {
                System.out.println("Erreur lors de l'appel à l'API de filtrage : " + responseCode);
                return text; // En cas d'erreur, retourner le texte original
            }
        } catch (Exception e) {
            System.out.println("Exception lors de l'appel à l'API de filtrage : " + e.getMessage());
            e.printStackTrace();
            return text; // En cas d'erreur, retourner le texte original
        }
    }

    /**
     * Extrait le contenu filtré de la réponse JSON
     * @param jsonResponse La réponse JSON de l'API
     * @return Le contenu filtré, ou null si non trouvé
     */
    private static String extractCensoredContent(String jsonResponse) {
        // Utiliser une expression régulière pour extraire le contenu filtré
        Pattern pattern = Pattern.compile("\"censored_content\":\s*\"(.*?)\"");
        Matcher matcher = pattern.matcher(jsonResponse);

        if (matcher.find()) {
            String content = matcher.group(1);
            // Remplacer les séquences d'échappement JSON
            return content.replace("\\\"", "\"").replace("\\\\", "\\");
        }

        return null;
    }

    /**
     * Filtre les mots inappropriés dans le texte de manière asynchrone
     * @param text Le texte à filtrer
     * @return Un CompletableFuture contenant le texte filtré
     */
    public static CompletableFuture<String> filterBadWordsAsync(String text) {
        return CompletableFuture.supplyAsync(() -> filterBadWords(text));
    }

    /**
     * Vérifie si le texte contient des mots inappropriés en utilisant l'API d'APILayer
     * @param text Le texte à vérifier
     * @return true si le texte contient des mots inappropriés, false sinon
     */
    public static boolean containsBadWords(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        try {
            // Préparer la connexion HTTP
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("apikey", API_KEY);
            connection.setRequestProperty("Content-Type", "text/plain");
            connection.setDoOutput(true);

            // Envoyer le texte à vérifier
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = text.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Lire la réponse
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }

                    // Vérifier si le texte contient des mots inappropriés
                    String jsonResponse = response.toString();
                    return jsonResponse.contains("\"bad_words_total\":0") ? false : true;
                }
            } else {
                System.out.println("Erreur lors de l'appel à l'API de filtrage : " + responseCode);
                return false; // En cas d'erreur, considérer qu'il n'y a pas de mots inappropriés
            }
        } catch (Exception e) {
            System.out.println("Exception lors de l'appel à l'API de filtrage : " + e.getMessage());
            e.printStackTrace();
            return false; // En cas d'erreur, considérer qu'il n'y a pas de mots inappropriés
        }
    }
}
