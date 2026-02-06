package tn.esprit.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.esprit.models.Event;

/**
 * Client pour interagir avec l'API Cohere
 */
public class CohereClient {
    private static final String API_KEY = "FvtM2i9Md9EmkmiZdSa9cePxrxCAO3pSPv0GyjOH";
    private static final String API_URL = "https://api.cohere.ai/v1/chat";
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * Envoie une requête à l'API Cohere et retourne la réponse
     * @param prompt Le prompt à envoyer à l'API
     * @return La réponse de l'API
     */
    public static String askCohere(String prompt) {
        try {
            // Créer la connexion HTTP
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + API_KEY);
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);

            // Créer le corps de la requête JSON
            String requestBody = "{\n" +
                    "  \"message\": \"" + escapeJson(prompt) + "\",\n" +
                    "  \"model\": \"command\",\n" +
                    "  \"temperature\": 0.7,\n" +
                    "  \"max_tokens\": 1024,\n" +
                    "  \"preamble\": \"Tu es un assistant spécialisé dans les événements. Tu réponds de manière concise et précise aux questions sur les événements.\"\n" +
                    "}";

            System.out.println("Requête envoyée à l'API Cohere : " + requestBody);

            // Envoyer la requête
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // Lire la réponse
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }

                    String responseString = response.toString();
                    System.out.println("Réponse de l'API Cohere : " + responseString);

                    // Extraire le texte de la réponse JSON
                    return extractTextFromResponse(responseString);
                }
            } else {
                System.out.println("Erreur lors de l'appel à l'API Cohere : " + responseCode);
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    System.out.println("Réponse d'erreur : " + response.toString());
                }
                return "Désolé, je n'ai pas pu obtenir de réponse. Veuillez réessayer plus tard.";
            }
        } catch (Exception e) {
            System.out.println("Exception lors de l'appel à l'API Cohere : " + e.getMessage());
            e.printStackTrace();
            return "Désolé, une erreur s'est produite. Veuillez réessayer plus tard.";
        }
    }

    /**
     * Envoie une requête à l'API Cohere de manière asynchrone
     * @param prompt Le prompt à envoyer à l'API
     * @return Un CompletableFuture contenant la réponse de l'API
     */
    public static CompletableFuture<String> askCohereAsync(String prompt) {
        return CompletableFuture.supplyAsync(() -> askCohere(prompt), executor);
    }

    /**
     * Génère un prompt pour poser une question sur les événements
     * @param question La question de l'utilisateur
     * @param events La liste des événements disponibles
     * @return Le prompt à envoyer à l'API
     */
    public static String generateEventPrompt(String question, List<Event> events) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Voici la liste des événements disponibles:\n\n");

        // Ajouter les informations sur les événements
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            prompt.append("Événement ").append(i + 1).append(" : ").append(event.getTitre()).append("\n");
            prompt.append("Description : ").append(event.getDescription()).append("\n");
            prompt.append("Date de début : ").append(event.getDateDebut()).append("\n");
            prompt.append("Date de fin : ").append(event.getDateFin()).append("\n");
            prompt.append("Lieu : ").append(event.getLieu()).append("\n");
            prompt.append("Type : ").append(event.getType()).append("\n");
            prompt.append("Likes : ").append(event.getLikes()).append(", Dislikes : ").append(event.getDislikes()).append("\n\n");
        }

        // Ajouter la question de l'utilisateur
        prompt.append("Question : ").append(question).append("\n\n");
        prompt.append("Réponds à la question en te basant uniquement sur les informations fournies sur les événements. ");
        prompt.append("Si la question ne concerne pas les événements listés, indique poliment que tu ne peux répondre qu'aux questions concernant les événements disponibles.");

        return prompt.toString();
    }

    /**
     * Échappe les caractères spéciaux dans une chaîne JSON
     * @param input La chaîne à échapper
     * @return La chaîne échappée
     */
    private static String escapeJson(String input) {
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Extrait le texte de la réponse JSON de l'API Cohere
     * @param jsonResponse La réponse JSON
     * @return Le texte extrait
     */
    private static String extractTextFromResponse(String jsonResponse) {
        try {
            // Format de réponse spécifique à Cohere
            int textIndex = jsonResponse.indexOf("\"text\":");
            if (textIndex == -1) {
                // Essayer avec le format de réponse standard de Cohere
                int responseIndex = jsonResponse.indexOf("\"response\":");
                if (responseIndex != -1) {
                    // Trouver le début du texte (après les guillemets)
                    int startIndex = jsonResponse.indexOf("\"", responseIndex + 11) + 1;

                    // Trouver la fin du texte (avant les guillemets de fermeture)
                    // Pour Cohere, nous devons trouver la dernière occurrence de guillemet avant la virgule ou l'accolade
                    int commaIndex = jsonResponse.indexOf(",", startIndex);
                    int braceIndex = jsonResponse.indexOf("}", startIndex);
                    int endIndex;

                    if (commaIndex == -1) {
                        endIndex = braceIndex - 1;
                    } else if (braceIndex == -1) {
                        endIndex = commaIndex - 1;
                    } else {
                        endIndex = Math.min(commaIndex, braceIndex) - 1;
                    }

                    // Reculer jusqu'à trouver un guillemet
                    while (endIndex > startIndex && jsonResponse.charAt(endIndex) != '"') {
                        endIndex--;
                    }

                    // Extraire le texte
                    if (startIndex != -1 && endIndex > startIndex) {
                        String text = jsonResponse.substring(startIndex, endIndex);

                        // Décoder les séquences d'échappement JSON
                        text = text.replace("\\n", "\n")
                                .replace("\\\"", "\"")
                                .replace("\\\\", "\\");

                        return text;
                    }
                }
            } else {
                // Traitement pour le format avec "text"
                // Trouver le début du texte (après les guillemets)
                int startIndex = jsonResponse.indexOf("\"", textIndex + 7) + 1;

                // Trouver la fin du texte (avant les guillemets de fermeture)
                int endIndex = jsonResponse.indexOf("\"", startIndex);

                // Extraire le texte
                if (startIndex != -1 && endIndex != -1) {
                    String text = jsonResponse.substring(startIndex, endIndex);

                    // Décoder les séquences d'échappement JSON
                    text = text.replace("\\n", "\n")
                            .replace("\\\"", "\"")
                            .replace("\\\\", "\\");

                    return text;
                }
            }

            // Si aucune méthode ne fonctionne, retourner la réponse brute pour le débogage
            System.out.println("Impossible d'extraire le texte, réponse brute : " + jsonResponse);
            return "Désolé, je n'ai pas pu extraire la réponse. Veuillez réessayer avec une question différente.";
        } catch (Exception e) {
            System.out.println("Erreur lors de l'extraction du texte : " + e.getMessage());
            e.printStackTrace();
            return "Désolé, je n'ai pas pu traiter la réponse.";
        }
    }

    /**
     * Ferme l'exécuteur de tâches asynchrones
     */
    public static void shutdown() {
        executor.shutdown();
    }
}
