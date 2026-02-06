package tn.esprit.services;

import tn.esprit.models.Reponse;
import tn.esprit.models.Question;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReponseService {
    private final Connection connection;
    private final QuestionService questionService;

    public ReponseService() {
        this.connection = MyDataBase.getInstance().getCnx();
        this.questionService = new QuestionService();
    }

    // CREATE - Ajouter une nouvelle réponse
    public void ajouter(Reponse reponse) throws SQLException {
        String sql = "INSERT INTO reponse (contenu, est_correcte, question_id) VALUES (?, ?, ?)";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, reponse.getContenu());
                ps.setBoolean(2, reponse.isEstCorrecte());
                ps.setInt(3, reponse.getQuestion().getId());

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Échec de l'ajout, aucune ligne affectée");
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        reponse.setId(rs.getInt(1));
                    } else {
                        throw new SQLException("Échec de la récupération de l'ID généré");
                    }
                }
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // READ - Récupérer toutes les réponses d'une question
    public List<Reponse> getByQuestionId(int questionId) throws SQLException {
        List<Reponse> reponses = new ArrayList<>();
        String sql = "SELECT * FROM reponse WHERE question_id = ? ORDER BY id";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, questionId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reponses.add(mapResultSetToReponse(rs));
                }
            }
        }
        return reponses;
    }

    // READ - Récupérer une réponse par ID
    public Reponse getById(int id) throws SQLException {
        String sql = "SELECT * FROM reponse WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReponse(rs);
                }
            }
        }
        return null;
    }

    // READ - Récupérer la réponse correcte d'une question
    public Reponse getReponseCorrecteByQuestionId(int questionId) throws SQLException {
        String sql = "SELECT * FROM reponse WHERE question_id = ? AND est_correcte = true";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, questionId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReponse(rs);
                }
            }
        }
        return null;
    }

    // UPDATE - Modifier une réponse
    public void modifier(Reponse reponse) throws SQLException {
        String sql = "UPDATE reponse SET contenu = ?, est_correcte = ?, question_id = ? WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, reponse.getContenu());
                ps.setBoolean(2, reponse.isEstCorrecte());
                ps.setInt(3, reponse.getQuestion().getId());
                ps.setInt(4, reponse.getId());

                int affectedRows = ps.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Aucune réponse trouvée avec l'ID: " + reponse.getId());
                }
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // DELETE - Supprimer une réponse
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM reponse WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, id);

                int affectedRows = ps.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Aucune réponse trouvée avec l'ID: " + id);
                }
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // DELETE - Supprimer toutes les réponses d'une question
    public void supprimerParQuestionId(int questionId) throws SQLException {
        String sql = "DELETE FROM reponse WHERE question_id = ?";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, questionId);
                ps.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // Méthode utilitaire pour mapper un ResultSet à un objet Reponse
    private Reponse mapResultSetToReponse(ResultSet rs) throws SQLException {
        Reponse reponse = new Reponse();
        reponse.setId(rs.getInt("id"));
        reponse.setContenu(rs.getString("contenu"));
        reponse.setEstCorrecte(rs.getBoolean("est_correcte"));

        // Chargement de la question associée
        Question question = questionService.getById(rs.getInt("question_id"));
        reponse.setQuestion(question);

        return reponse;
    }
}