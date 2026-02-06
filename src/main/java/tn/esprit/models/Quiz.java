package tn.esprit.models;

import java.util.ArrayList;
import java.util.List;

public class Quiz {

    private int id;
    private int coursId;
    private int instructeurId;
    private String titre;
    private int tempsMax;
    private List<Question> questions = new ArrayList<>(); // Relation One-to-Many


    public Quiz() {
    }

    public Quiz(int id, int coursId, int instructeurId, String titre, int tempsMax) {
        this.id = id;
        this.coursId = coursId;
        this.instructeurId = instructeurId;
        this.titre = titre;
        this.tempsMax = tempsMax;
    }

    // Méthodes pour gérer les questions
    public void ajouterQuestion(Question question) {
        questions.add(question);
        question.setQuiz(this);
    }

    public void supprimerQuestion(Question question) {
        questions.remove(question);
        question.setQuiz(null);
    }

    // Getters et Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCoursId() {
        return coursId;
    }

    public void setCoursId(int coursId) {
        this.coursId = coursId;
    }

    public int getInstructeurId() {
        return instructeurId;
    }

    public void setInstructeurId(int instructeurId) {
        this.instructeurId = instructeurId;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public int getTempsMax() {
        return tempsMax;
    }

    public void setTempsMax(int tempsMax) {
        this.tempsMax = tempsMax;
    }

    @Override
    public String toString() {
        return "Quiz{" +
                "id=" + id +
                ", coursId=" + coursId +
                ", instructeurId=" + instructeurId +
                ", titre='" + titre + '\'' +
                ", tempsMax=" + tempsMax +
                '}';
    }
}

