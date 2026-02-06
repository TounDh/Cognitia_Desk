package tn.esprit.models;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Modèle pour les logs utilisateur
 */
public class UserLog {
    private int id;
    private User user;
    private String action;
    private LocalDateTime createdAt;
    private String details;
    private String modifiedFields; // Stocké en JSON

    /**
     * Constructeur par défaut
     */
    public UserLog() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructeur avec paramètres
     * @param user Utilisateur qui a effectué l'action
     * @param action Type d'action
     * @param details Détails de l'action
     * @param modifiedFields Champs modifiés (format JSON)
     */
    public UserLog(User user, String action, String details, Map<String, Object> modifiedFields) {
        this.user = user;
        this.action = action;
        this.createdAt = LocalDateTime.now();
        this.details = details;
        this.modifiedFields = modifiedFields != null ? convertMapToJson(modifiedFields) : null;
    }

    /**
     * Constructeur avec paramètres sans champs modifiés
     * @param user Utilisateur qui a effectué l'action
     * @param action Type d'action
     * @param details Détails de l'action
     */
    public UserLog(User user, String action, String details) {
        this(user, action, details, null);
    }

    /**
     * Crée un objet UserLog à partir d'un ResultSet
     * @param rs ResultSet contenant les données
     * @return Objet UserLog
     * @throws SQLException En cas d'erreur SQL
     */
    public static UserLog fromResultSet(ResultSet rs) throws SQLException {
        UserLog log = new UserLog();
        log.setId(rs.getInt("id"));
        log.setAction(rs.getString("action"));
        log.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        log.setDetails(rs.getString("details"));
        log.setModifiedFields(rs.getString("modified_fields"));

        // Récupérer l'utilisateur associé
        try {
            int userId = rs.getInt("user_id");
            User user = User.fromResultSet(rs); // Cela suppose que les colonnes de l'utilisateur sont incluses dans le ResultSet
            log.setUser(user);
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de l'utilisateur associé au log: " + e.getMessage());
        }

        return log;
    }

    /**
     * Convertit une Map en chaîne JSON
     * @param map Map à convertir
     * @return Chaîne JSON
     */
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }

        StringBuilder json = new StringBuilder("{");
        boolean first = true;

        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\"");
            first = false;
        }

        json.append("}");
        return json.toString();
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getModifiedFields() {
        return modifiedFields;
    }

    public void setModifiedFields(String modifiedFields) {
        this.modifiedFields = modifiedFields;
    }

    @Override
    public String toString() {
        return "UserLog{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", action='" + action + '\'' +
                ", createdAt=" + createdAt +
                ", details='" + details + '\'' +
                ", modifiedFields='" + modifiedFields + '\'' +
                '}';
    }
}