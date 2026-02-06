package tn.esprit.services;

import tn.esprit.models.Quiz;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizService {

    private Connection connection;

    public QuizService() {
        connection = MyDataBase.getInstance().getCnx();
    }

    public void ajouter(Quiz quiz) {
        String sql = "INSERT INTO quiz (cours_id, instructeur_id, titre, temps_max) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quiz.getCoursId());
            ps.setInt(2, quiz.getInstructeurId());
            ps.setString(3, quiz.getTitre());
            ps.setInt(4, quiz.getTempsMax());
            ps.executeUpdate();
            System.out.println("Quiz ajouté !");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void modifier(Quiz quiz) {
        String sql = "UPDATE quiz SET cours_id = ?, instructeur_id = ?, titre = ?, temps_max = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quiz.getCoursId());
            ps.setInt(2, quiz.getInstructeurId());
            ps.setString(3, quiz.getTitre());
            ps.setInt(4, quiz.getTempsMax());
            ps.setInt(5, quiz.getId());
            ps.executeUpdate();
            System.out.println("Quiz modifié !");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void supprimer(int id) {
        String sql = "DELETE FROM quiz WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Quiz supprimé !");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Quiz> afficher() {
        List<Quiz> quizList = new ArrayList<>();
        String sql = "SELECT * FROM quiz";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Quiz quiz = new Quiz(
                        rs.getInt("id"),
                        rs.getInt("cours_id"),
                        rs.getInt("instructeur_id"),
                        rs.getString("titre"),
                        rs.getInt("temps_max")
                );
                quizList.add(quiz);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return quizList;
    }
}