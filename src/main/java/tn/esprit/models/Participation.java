package tn.esprit.models;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * Classe représentant la participation d'un utilisateur à un événement
 */
public class Participation {
    private int id;
    private int userId;
    private int eventId;
    private LocalDateTime dateParticipation;
    private String userName; // Pour afficher le nom de l'utilisateur dans la liste des participants
    private String userEmail; // Pour afficher l'email de l'utilisateur dans la liste des participants

    public Participation() {
    }

    public Participation(int userId, int eventId) {
        this.userId = userId;
        this.eventId = eventId;
        this.dateParticipation = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Alias pour getUserId() pour compatibilité
     * @return L'ID de l'utilisateur
     */
    public int getIdUser() {
        return userId;
    }

    /**
     * Alias pour setUserId() pour compatibilité
     * @param idUser L'ID de l'utilisateur
     */
    public void setIdUser(int idUser) {
        this.userId = idUser;
    }

    /**
     * Alias pour getUserId() pour compatibilité
     * @return L'ID de l'utilisateur
     */
    public int getUser_id() {
        return userId;
    }

    /**
     * Alias pour setUserId() pour compatibilité
     * @param user_id L'ID de l'utilisateur
     */
    public void setUser_id(int user_id) {
        this.userId = user_id;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    /**
     * Alias pour getEventId() pour compatibilité
     * @return L'ID de l'événement
     */
    public int getIdEvent() {
        return eventId;
    }

    /**
     * Alias pour setEventId() pour compatibilité
     * @param idEvent L'ID de l'événement
     */
    public void setIdEvent(int idEvent) {
        this.eventId = idEvent;
    }

    /**
     * Alias pour getEventId() pour compatibilité
     * @return L'ID de l'événement
     */
    public int getEvent_id() {
        return eventId;
    }

    /**
     * Alias pour setEventId() pour compatibilité
     * @param event_id L'ID de l'événement
     */
    public void setEvent_id(int event_id) {
        this.eventId = event_id;
    }

    public LocalDateTime getDateParticipation() {
        return dateParticipation;
    }

    public void setDateParticipation(LocalDateTime dateParticipation) {
        this.dateParticipation = dateParticipation;
    }

    /**
     * Définit la date de participation à partir d'un objet Date
     * @param date La date de participation
     */
    public void setDateParticipation(Date date) {
        if (date != null) {
            this.dateParticipation = LocalDateTime.ofInstant(date.toInstant(), java.time.ZoneId.systemDefault());
        }
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    @Override
    public String toString() {
        return "Participation{" +
                "id=" + id +
                ", userId=" + userId +
                ", eventId=" + eventId +
                ", dateParticipation=" + dateParticipation +
                ", userName='" + userName + '\'' +
                ", userEmail='" + userEmail + '\'' +
                '}';
    }
}
