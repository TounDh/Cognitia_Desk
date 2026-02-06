package tn.esprit.models;



import java.time.LocalDateTime;

public class Commentaire {
    private int id;
    private String titre;
    private String contenu;
    private LocalDateTime dateActuelle;
    private int evenementId; // FK vers Event
    private boolean isAdmin; // Indique si le commentaire a été posté par un administrateur
    private int userId; // ID de l'utilisateur qui a posté le commentaire

    // Champs pour stocker les informations de l'utilisateur (non persistants)
    private String userName; // Nom complet de l'utilisateur
    private String userRole; // Rôle de l'utilisateur

    // Constructeurs
    public Commentaire() {}

    public Commentaire(String titre, String contenu, LocalDateTime dateActuelle, int evenementId) {
        this.titre = titre;
        this.contenu = contenu;
        this.dateActuelle = dateActuelle;
        this.evenementId = evenementId;
    }

    public Commentaire(String titre, String contenu, LocalDateTime dateActuelle, int evenementId, int userId) {
        this.titre = titre;
        this.contenu = contenu;
        this.dateActuelle = dateActuelle;
        this.evenementId = evenementId;
        this.userId = userId;
    }

    // Getters et Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDateActuelle() {
        return dateActuelle;
    }

    public void setDateActuelle(LocalDateTime dateActuelle) {
        this.dateActuelle = dateActuelle;
    }

    public int getEvenementId() {
        return evenementId;
    }

    public void setEvenementId(int evenementId) {
        this.evenementId = evenementId;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
}
