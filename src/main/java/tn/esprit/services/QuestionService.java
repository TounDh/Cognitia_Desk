package tn.esprit.services;

import tn.esprit.models.Question;
import tn.esprit.models.Quiz;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionService {
    private final Connection connection;

    public QuestionService() {
        this.connection = MyDataBase.getInstance().getCnx();
    }

    // CREATE - Ajouter une nouvelle question
    public void ajouter(Question question) throws SQLException {
        String sql = "INSERT INTO question (contenu, quiz_id) VALUES (?, ?)";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, question.getContenu());
                ps.setInt(2, question.getQuiz().getId());

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Échec de l'ajout, aucune ligne affectée");
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        question.setId(rs.getInt(1));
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

    // READ - Récupérer toutes les questions
    public List<Question> getAll() throws SQLException {
        List<Question> questions = new ArrayList<>();
        // Modifier cette ligne:
        String sql = "SELECT * FROM question"; // Suppression du ORDER BY
        // Ou si vous voulez trier par id:
        // String sql = "SELECT * FROM question ORDER BY id";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                questions.add(mapResultSetToQuestion(rs));
            }
        }
        return questions;
    }

    // READ - Récupérer une question par ID
    public Question getById(int id) throws SQLException {
        String sql = "SELECT * FROM question WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToQuestion(rs);
                }
            }
        }
        return null;
    }

    // READ - Récupérer les questions d'un quiz avec pagination
    public List<Question> getByQuizId(int quizId) throws SQLException {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM question WHERE quiz_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                questions.add(mapResultSetToQuestion(rs));
            }
        }
        return questions;
    }

    // READ - Récupérer une question avec son quiz
    public Question getByIdWithQuiz(int id) throws SQLException {
        String sql = "SELECT q.*, qz.titre as quiz_titre, qz.temps_max as quiz_temps_max " +
                "FROM question q JOIN quiz qz ON q.quiz_id = qz.id WHERE q.id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Question question = mapResultSetToQuestion(rs);
                    Quiz quiz = new Quiz();
                    quiz.setId(rs.getInt("quiz_id"));
                    quiz.setTitre(rs.getString("quiz_titre"));
                    quiz.setTempsMax(rs.getInt("quiz_temps_max"));
                    question.setQuiz(quiz);
                    return question;
                }
            }
        }
        return null;
    }

    // UPDATE - Modifier une question
    public void modifier(Question question) throws SQLException {
        String sql = "UPDATE question SET contenu = ?, quiz_id = ? WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, question.getContenu());
                ps.setInt(2, question.getQuiz().getId());
                ps.setInt(3, question.getId());

                int affectedRows = ps.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Aucune question trouvée avec l'ID: " + question.getId());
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

    // DELETE - Supprimer une question
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM question WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, id);

                int affectedRows = ps.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Aucune question trouvée avec l'ID: " + id);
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

    // DELETE - Supprimer toutes les questions d'un quiz
    public void supprimerParQuizId(int quizId) throws SQLException {
        String sql = "DELETE FROM question WHERE quiz_id = ?";

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, quizId);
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

    // SEARCH - Rechercher des questions par contenu
    public List<Question> rechercherParContenu(String searchTerm) throws SQLException {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM question WHERE contenu LIKE ? ORDER BY id DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + searchTerm + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    questions.add(mapResultSetToQuestion(rs));
                }
            }
        }
        return questions;
    }

    // COUNT - Compter les questions d'un quiz
    public int countByQuizId(int quizId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM question WHERE quiz_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quizId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Méthode utilitaire pour mapper un ResultSet à un objet Question
    private Question mapResultSetToQuestion(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setId(rs.getInt("id"));
        question.setContenu(rs.getString("contenu"));

        // Initialisation minimale du quiz (seulement l'ID)
        Quiz quiz = new Quiz();
        quiz.setId(rs.getInt("quiz_id"));
        question.setQuiz(quiz);

        return question;
    }
}