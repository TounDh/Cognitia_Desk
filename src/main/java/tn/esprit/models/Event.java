package tn.esprit.models;


public class Event {
    private int id;
    private String titre;
    private String description;
    private java.sql.Timestamp dateDebut;
    private java.sql.Timestamp dateFin;
    private String lieu;
    private String type;
    private String image;
    private int likes;
    private int dislikes;

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getLieu() { return lieu; }
    public String getType() { return type; }
    public java.sql.Timestamp getDateDebut() { return dateDebut; }
    public java.sql.Timestamp getDateFin() { return dateFin; }
    public String getImage() { return image; }
    public int getLikes() { return likes; }
    public int getDislikes() { return dislikes; }

    public void setId(int id) { this.id = id; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setDescription(String description) { this.description = description; }
    public void setLieu(String lieu) { this.lieu = lieu; }
    public void setType(String type) { this.type = type; }
    public void setDateDebut(java.sql.Timestamp dateDebut) { this.dateDebut = dateDebut; }
    public void setDateFin(java.sql.Timestamp dateFin) { this.dateFin = dateFin; }
    public void setImage(String image) { this.image = image; }
    public void setLikes(int likes) { this.likes = likes; }
    public void setDislikes(int dislikes) { this.dislikes = dislikes; }
}