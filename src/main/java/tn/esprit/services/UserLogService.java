package tn.esprit.services;

import tn.esprit.models.User;
import tn.esprit.models.UserLog;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service pour gérer les logs utilisateur
 */
public class UserLogService {
    
    private final Connection connection;
    
    /**
     * Constructeur
     */
    public UserLogService() {
        this.connection = MyDataBase.getInstance().getCnx();
    }
    
    /**
     * Ajoute un log utilisateur
     * @param log Log à ajouter
     * @return Le log ajouté avec son ID
     * @throws SQLException En cas d'erreur SQL
     */
    public UserLog addLog(UserLog log) throws SQLException {
        String query = "INSERT INTO user_log (user_id, action, created_at, details, modified_fields) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, log.getUser().getId());
            stmt.setString(2, log.getAction());
            stmt.setTimestamp(3, Timestamp.valueOf(log.getCreatedAt()));
            
            if (log.getDetails() != null) {
                stmt.setString(4, log.getDetails());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }
            
            if (log.getModifiedFields() != null) {
                stmt.setString(5, log.getModifiedFields());
            } else {
                stmt.setNull(5, Types.VARCHAR);
            }
            
            stmt.executeUpdate();
            
            // Récupérer l'ID généré
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    log.setId(generatedKeys.getInt(1));
                }
            }
        }
        
        return log;
    }
    
    /**
     * Enregistre une action utilisateur
     * @param user Utilisateur qui a effectué l'action
     * @param action Type d'action
     * @param details Détails de l'action
     * @param modifiedFields Champs modifiés
     * @return Le log créé
     */
    public UserLog log(User user, String action, String details, Map<String, Object> modifiedFields) {
        try {
            UserLog log = new UserLog(user, action, details, modifiedFields);
            return addLog(log);
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du log : " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Enregistre une action utilisateur sans champs modifiés
     * @param user Utilisateur qui a effectué l'action
     * @param action Type d'action
     * @param details Détails de l'action
     * @return Le log créé
     */
    public UserLog log(User user, String action, String details) {
        return log(user, action, details, null);
    }
    
    /**
     * Récupère tous les logs
     * @return Liste de tous les logs
     * @throws SQLException En cas d'erreur SQL
     */
    public List<UserLog> getAllLogs() throws SQLException {
        List<UserLog> logs = new ArrayList<>();
        String query = "SELECT l.*, u.* FROM user_log l JOIN user u ON l.user_id = u.id ORDER BY l.created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                UserLog log = UserLog.fromResultSet(rs);
                logs.add(log);
            }
        }
        
        return logs;
    }
    
    /**
     * Récupère les logs d'un utilisateur spécifique
     * @param userId ID de l'utilisateur
     * @return Liste des logs de l'utilisateur
     * @throws SQLException En cas d'erreur SQL
     */
    public List<UserLog> getUserLogs(int userId) throws SQLException {
        List<UserLog> logs = new ArrayList<>();
        String query = "SELECT l.*, u.* FROM user_log l JOIN user u ON l.user_id = u.id WHERE l.user_id = ? ORDER BY l.created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UserLog log = UserLog.fromResultSet(rs);
                    logs.add(log);
                }
            }
        }
        
        return logs;
    }
    
    /**
     * Récupère les logs d'une action spécifique
     * @param action Type d'action
     * @return Liste des logs de l'action
     * @throws SQLException En cas d'erreur SQL
     */
    public List<UserLog> getLogsByAction(String action) throws SQLException {
        List<UserLog> logs = new ArrayList<>();
        String query = "SELECT l.*, u.* FROM user_log l JOIN user u ON l.user_id = u.id WHERE l.action = ? ORDER BY l.created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, action);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UserLog log = UserLog.fromResultSet(rs);
                    logs.add(log);
                }
            }
        }
        
        return logs;
    }
    
    /**
     * Récupère les logs d'une période spécifique
     * @param start Date de début
     * @param end Date de fin
     * @return Liste des logs de la période
     * @throws SQLException En cas d'erreur SQL
     */
    public List<UserLog> getLogsByPeriod(LocalDateTime start, LocalDateTime end) throws SQLException {
        List<UserLog> logs = new ArrayList<>();
        String query = "SELECT l.*, u.* FROM user_log l JOIN user u ON l.user_id = u.id WHERE l.created_at BETWEEN ? AND ? ORDER BY l.created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setTimestamp(1, Timestamp.valueOf(start));
            stmt.setTimestamp(2, Timestamp.valueOf(end));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UserLog log = UserLog.fromResultSet(rs);
                    logs.add(log);
                }
            }
        }
        
        return logs;
    }
    
    /**
     * Supprime un log
     * @param logId ID du log à supprimer
     * @return true si la suppression a réussi, false sinon
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean deleteLog(int logId) throws SQLException {
        String query = "DELETE FROM user_log WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, logId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Supprime tous les logs d'un utilisateur
     * @param userId ID de l'utilisateur
     * @return Nombre de logs supprimés
     * @throws SQLException En cas d'erreur SQL
     */
    public int deleteUserLogs(int userId) throws SQLException {
        String query = "DELETE FROM user_log WHERE user_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate();
        }
    }
    
    /**
     * Supprime les logs plus anciens qu'une certaine date
     * @param date Date limite
     * @return Nombre de logs supprimés
     * @throws SQLException En cas d'erreur SQL
     */
    public int deleteOldLogs(LocalDateTime date) throws SQLException {
        String query = "DELETE FROM user_log WHERE created_at < ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setTimestamp(1, Timestamp.valueOf(date));
            return stmt.executeUpdate();
        }
    }
}
