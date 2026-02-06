package tn.esprit.services;

import tn.esprit.models.CommentReport;
import tn.esprit.models.CommentReport.ReportStatus;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour gérer les signalements de commentaires
 */
public class CommentReportService {
    private final Connection conn = MyDataBase.getInstance().getCnx();
    
    /**
     * Ajoute un nouveau signalement de commentaire
     * @param report Le signalement à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean addReport(CommentReport report) {
        // Vérifier si l'utilisateur a déjà signalé ce commentaire
        if (hasUserReportedComment(report.getUserId(), report.getCommentId())) {
            return false; // L'utilisateur a déjà signalé ce commentaire
        }
        
        String sql = "INSERT INTO comment_report (comment_id, user_id, reason, details, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, report.getCommentId());
            pstmt.setInt(2, report.getUserId());
            pstmt.setString(3, report.getReason());
            pstmt.setString(4, report.getDetails());
            pstmt.setString(5, report.getStatus().name());
            pstmt.setTimestamp(6, Timestamp.valueOf(report.getCreatedAt()));
            pstmt.setTimestamp(7, Timestamp.valueOf(report.getUpdatedAt()));
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        report.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout du signalement : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Vérifie si un utilisateur a déjà signalé un commentaire
     * @param userId L'ID de l'utilisateur
     * @param commentId L'ID du commentaire
     * @return true si l'utilisateur a déjà signalé ce commentaire, false sinon
     */
    public boolean hasUserReportedComment(int userId, int commentId) {
        String sql = "SELECT COUNT(*) FROM comment_report WHERE user_id = ? AND comment_id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, commentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification du signalement : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Met à jour le statut d'un signalement
     * @param reportId L'ID du signalement
     * @param status Le nouveau statut
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean updateReportStatus(int reportId, ReportStatus status) {
        String sql = "UPDATE comment_report SET status = ?, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(3, reportId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour du statut du signalement : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Récupère tous les signalements avec les informations sur les commentaires et les utilisateurs
     * @return La liste des signalements
     */
    public List<CommentReport> getAllReports() {
        List<CommentReport> reports = new ArrayList<>();
        
        // Adapter la requête en fonction de la structure de votre base de données
        String sql = "SELECT r.*, c.contenu, u.username as reporter_name " +
                     "FROM comment_report r " +
                     "JOIN commentaire c ON r.comment_id = c.id " +
                     "JOIN user u ON r.user_id = u.id " +
                     "ORDER BY r.created_at DESC";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                CommentReport report = new CommentReport();
                report.setId(rs.getInt("id"));
                report.setCommentId(rs.getInt("comment_id"));
                report.setUserId(rs.getInt("user_id"));
                report.setReason(rs.getString("reason"));
                report.setDetails(rs.getString("details"));
                report.setStatus(ReportStatus.valueOf(rs.getString("status")));
                report.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                report.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                
                // Informations supplémentaires
                report.setCommentContent(rs.getString("contenu"));
                report.setReporterName(rs.getString("reporter_name"));
                
                // Récupérer l'auteur du commentaire séparément
                try (PreparedStatement pstmt = conn.prepareStatement("SELECT username FROM user WHERE id = (SELECT user_id FROM commentaire WHERE id = ?)")) {
                    pstmt.setInt(1, report.getCommentId());
                    try (ResultSet authorRs = pstmt.executeQuery()) {
                        if (authorRs.next()) {
                            report.setCommentAuthor(authorRs.getString("username"));
                        } else {
                            report.setCommentAuthor("Utilisateur inconnu");
                        }
                    }
                } catch (SQLException e) {
                    System.out.println("Erreur lors de la récupération de l'auteur du commentaire : " + e.getMessage());
                    report.setCommentAuthor("Erreur");
                }
                
                reports.add(report);
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des signalements : " + e.getMessage());
            e.printStackTrace();
        }
        
        return reports;
    }
    
    /**
     * Récupère tous les signalements en attente
     * @return La liste des signalements en attente
     */
    public List<CommentReport> getPendingReports() {
        List<CommentReport> reports = new ArrayList<>();
        
        // Adapter la requête en fonction de la structure de votre base de données
        String sql = "SELECT r.*, c.contenu, u.username as reporter_name " +
                     "FROM comment_report r " +
                     "JOIN commentaire c ON r.comment_id = c.id " +
                     "JOIN user u ON r.user_id = u.id " +
                     "WHERE r.status = 'PENDING' " +
                     "ORDER BY r.created_at DESC";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                CommentReport report = new CommentReport();
                report.setId(rs.getInt("id"));
                report.setCommentId(rs.getInt("comment_id"));
                report.setUserId(rs.getInt("user_id"));
                report.setReason(rs.getString("reason"));
                report.setDetails(rs.getString("details"));
                report.setStatus(ReportStatus.valueOf(rs.getString("status")));
                report.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                report.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                
                // Informations supplémentaires
                report.setCommentContent(rs.getString("contenu"));
                report.setReporterName(rs.getString("reporter_name"));
                
                // Récupérer l'auteur du commentaire séparément
                try (PreparedStatement pstmt = conn.prepareStatement("SELECT username FROM user WHERE id = (SELECT user_id FROM commentaire WHERE id = ?)")) {
                    pstmt.setInt(1, report.getCommentId());
                    try (ResultSet authorRs = pstmt.executeQuery()) {
                        if (authorRs.next()) {
                            report.setCommentAuthor(authorRs.getString("username"));
                        } else {
                            report.setCommentAuthor("Utilisateur inconnu");
                        }
                    }
                } catch (SQLException e) {
                    System.out.println("Erreur lors de la récupération de l'auteur du commentaire : " + e.getMessage());
                    report.setCommentAuthor("Erreur");
                }
                
                reports.add(report);
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des signalements en attente : " + e.getMessage());
            e.printStackTrace();
        }
        
        return reports;
    }
    
    /**
     * Supprime un signalement
     * @param reportId L'ID du signalement
     * @return true si la suppression a réussi, false sinon
     */
    public boolean deleteReport(int reportId) {
        String sql = "DELETE FROM comment_report WHERE id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, reportId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression du signalement : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Supprime tous les signalements d'un commentaire
     * @param commentId L'ID du commentaire
     * @return true si la suppression a réussi, false sinon
     */
    public boolean deleteReportsByCommentId(int commentId) {
        String sql = "DELETE FROM comment_report WHERE comment_id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, commentId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression des signalements du commentaire : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Compte le nombre de signalements en attente
     * @return Le nombre de signalements en attente
     */
    public int countPendingReports() {
        String sql = "SELECT COUNT(*) FROM comment_report WHERE status = 'PENDING'";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors du comptage des signalements en attente : " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
}
