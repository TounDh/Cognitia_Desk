package tn.esprit.services;

import tn.esprit.models.EventReaction;
import tn.esprit.models.EventReaction.ReactionType;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour gérer les réactions aux événements (likes/dislikes)
 */
public class EventReactionService {
    private final Connection conn = MyDataBase.getInstance().getCnx();
    
    /**
     * Ajoute ou met à jour une réaction à un événement
     * @param reaction La réaction à ajouter ou mettre à jour
     * @return true si l'opération a réussi, false sinon
     */
    public boolean addOrUpdateReaction(EventReaction reaction) {
        // Vérifier si l'utilisateur a déjà réagi à cet événement
        EventReaction existingReaction = getReactionByUserAndEvent(reaction.getUserId(), reaction.getEventId());
        
        if (existingReaction != null) {
            // Si la réaction est la même, ne rien faire
            if (existingReaction.getReactionType() == reaction.getReactionType()) {
                return true;
            }
            
            // Sinon, mettre à jour la réaction
            return updateReaction(reaction);
        } else {
            // Sinon, ajouter une nouvelle réaction
            return addReaction(reaction);
        }
    }
    
    /**
     * Ajoute une nouvelle réaction à un événement
     * @param reaction La réaction à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    private boolean addReaction(EventReaction reaction) {
        String sql = "INSERT INTO event_reaction (user_id, event_id, reaction_type, date_reaction) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, reaction.getUserId());
            pstmt.setInt(2, reaction.getEventId());
            pstmt.setString(3, reaction.getReactionType().name());
            pstmt.setTimestamp(4, Timestamp.valueOf(reaction.getDateReaction()));
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        reaction.setId(rs.getInt(1));
                    }
                }
                
                // Mettre à jour le compteur de likes/dislikes de l'événement
                updateEventLikeDislikeCounts(reaction.getEventId());
                
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la réaction : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Met à jour une réaction existante
     * @param reaction La réaction à mettre à jour
     * @return true si la mise à jour a réussi, false sinon
     */
    private boolean updateReaction(EventReaction reaction) {
        String sql = "UPDATE event_reaction SET reaction_type = ?, date_reaction = ? WHERE user_id = ? AND event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reaction.getReactionType().name());
            pstmt.setTimestamp(2, Timestamp.valueOf(reaction.getDateReaction()));
            pstmt.setInt(3, reaction.getUserId());
            pstmt.setInt(4, reaction.getEventId());
            
            int rowsAffected = pstmt.executeUpdate();
            
            // Mettre à jour le compteur de likes/dislikes de l'événement
            updateEventLikeDislikeCounts(reaction.getEventId());
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour de la réaction : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Supprime une réaction
     * @param userId L'ID de l'utilisateur
     * @param eventId L'ID de l'événement
     * @return true si la suppression a réussi, false sinon
     */
    public boolean removeReaction(int userId, int eventId) {
        String sql = "DELETE FROM event_reaction WHERE user_id = ? AND event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, eventId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            // Mettre à jour le compteur de likes/dislikes de l'événement
            updateEventLikeDislikeCounts(eventId);
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression de la réaction : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Récupère la réaction d'un utilisateur à un événement
     * @param userId L'ID de l'utilisateur
     * @param eventId L'ID de l'événement
     * @return La réaction de l'utilisateur, ou null s'il n'a pas réagi
     */
    public EventReaction getReactionByUserAndEvent(int userId, int eventId) {
        String sql = "SELECT * FROM event_reaction WHERE user_id = ? AND event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, eventId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    EventReaction reaction = new EventReaction();
                    reaction.setId(rs.getInt("id"));
                    reaction.setUserId(rs.getInt("user_id"));
                    reaction.setEventId(rs.getInt("event_id"));
                    reaction.setReactionType(ReactionType.valueOf(rs.getString("reaction_type")));
                    reaction.setDateReaction(rs.getTimestamp("date_reaction").toLocalDateTime());
                    return reaction;
                }
            }
            return null;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de la réaction : " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Récupère toutes les réactions à un événement
     * @param eventId L'ID de l'événement
     * @return La liste des réactions
     */
    public List<EventReaction> getReactionsByEventId(int eventId) {
        List<EventReaction> reactions = new ArrayList<>();
        String sql = "SELECT * FROM event_reaction WHERE event_id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    EventReaction reaction = new EventReaction();
                    reaction.setId(rs.getInt("id"));
                    reaction.setUserId(rs.getInt("user_id"));
                    reaction.setEventId(rs.getInt("event_id"));
                    reaction.setReactionType(ReactionType.valueOf(rs.getString("reaction_type")));
                    reaction.setDateReaction(rs.getTimestamp("date_reaction").toLocalDateTime());
                    reactions.add(reaction);
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des réactions : " + e.getMessage());
            e.printStackTrace();
        }
        
        return reactions;
    }
    
    /**
     * Compte le nombre de likes pour un événement
     * @param eventId L'ID de l'événement
     * @return Le nombre de likes
     */
    public int countLikes(int eventId) {
        String sql = "SELECT COUNT(*) FROM event_reaction WHERE event_id = ? AND reaction_type = 'LIKE'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors du comptage des likes : " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
    
    /**
     * Compte le nombre de dislikes pour un événement
     * @param eventId L'ID de l'événement
     * @return Le nombre de dislikes
     */
    public int countDislikes(int eventId) {
        String sql = "SELECT COUNT(*) FROM event_reaction WHERE event_id = ? AND reaction_type = 'DISLIKE'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors du comptage des dislikes : " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
    
    /**
     * Met à jour les compteurs de likes et dislikes dans la table event
     * @param eventId L'ID de l'événement
     */
    private void updateEventLikeDislikeCounts(int eventId) {
        int likes = countLikes(eventId);
        int dislikes = countDislikes(eventId);
        
        String sql = "UPDATE event SET likes = ?, dislikes = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, likes);
            pstmt.setInt(2, dislikes);
            pstmt.setInt(3, eventId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour des compteurs de likes/dislikes : " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Vérifie si la table event_reaction existe et la crée si nécessaire
     */
    public void setupEventReactionTable() {
        try {
            // Vérifier si la table event_reaction existe
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, "event_reaction", null);
            
            if (!tables.next()) {
                // La table n'existe pas, la créer
                System.out.println("Création de la table event_reaction...");
                
                try (Statement stmt = conn.createStatement()) {
                    String sql = "CREATE TABLE IF NOT EXISTS event_reaction (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
                            "user_id INT NOT NULL, " +
                            "event_id INT NOT NULL, " +
                            "reaction_type ENUM('LIKE', 'DISLIKE') NOT NULL, " +
                            "date_reaction TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                            "FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE, " +
                            "FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE, " +
                            "UNIQUE KEY unique_user_event_reaction (user_id, event_id)" +
                            ")";
                    
                    stmt.execute(sql);
                    System.out.println("Table event_reaction créée avec succès.");
                }
            } else {
                System.out.println("La table event_reaction existe déjà.");
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification/création de la table event_reaction : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
