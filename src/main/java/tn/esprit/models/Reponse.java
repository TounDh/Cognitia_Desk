package tn.esprit.models;

import java.util.Objects;

public class Reponse {
    private int id;
    private String contenu;
    private boolean estCorrecte;
    private Question question; // Relation Many-to-One

    // Constructeurs
    public Reponse() {
    }

    public Reponse(int id, String contenu, boolean estCorrecte) {
        this.id = id;
        this.contenu = contenu;
        this.estCorrecte = estCorrecte;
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

    public boolean isEstCorrecte() {
        return estCorrecte;
    }

    public void setEstCorrecte(boolean estCorrecte) {
        this.estCorrecte = estCorrecte;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    // equals() et hashCode()
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Reponse reponse = (Reponse) o;
        return id == reponse.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // toString()
    @Override
    public String toString() {
        return "Reponse{" +
                "id=" + id +
                ", contenu='" + contenu + '\'' +
                ", estCorrecte=" + estCorrecte +
                ", questionId=" + (question != null ? question.getId() : "null") +
                '}';
    }
}