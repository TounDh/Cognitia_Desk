package tn.esprit.models;

import java.util.List;
import java.util.Objects;

public class Question {
    private int id;
    private String contenu;
    private Quiz quiz; // Relation Many-to-One
    private List<Reponse> reponses; // Relation One-to-Many

    // Constructeurs
    public Question() {
    }

    public Question(int id, String contenu, Quiz quiz) {
        this.id = id;
        this.contenu = contenu;
        this.quiz = quiz;
    }

    // Getters & Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public List<Reponse> getReponses() {
        return reponses;
    }

    public void setReponses(List<Reponse> reponses) {
        this.reponses = reponses;
    }

    // Méthodes utilitaires
    public void ajouterReponse(Reponse reponse) {
        this.reponses.add(reponse);
        reponse.setQuestion(this);
    }

    public void supprimerReponse(Reponse reponse) {
        this.reponses.remove(reponse);
        reponse.setQuestion(null);
    }

    // equals() et hashCode()
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return id == question.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // toString()
    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", contenu='" + contenu + '\'' +
                ", quizId=" + (quiz != null ? quiz.getId() : "null") +
                ", nombreReponses=" + (reponses != null ? reponses.size() : 0) +
                '}';
    }
}