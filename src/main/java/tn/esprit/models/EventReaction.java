package tn.esprit.models;

import java.time.LocalDateTime;

/**
 * Classe représentant la réaction d'un utilisateur à un événement (like ou dislike)
 */
public class EventReaction {
    
    public enum ReactionType {
        LIKE, DISLIKE
    }
    
    private int id;
    private int userId;
    private int eventId;
    private ReactionType reactionType;
    private LocalDateTime dateReaction;
    
    public EventReaction() {
    }
    
    public EventReaction(int userId, int eventId, ReactionType reactionType) {
        this.userId = userId;
        this.eventId = eventId;
        this.reactionType = reactionType;
        this.dateReaction = LocalDateTime.now();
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
    
    public int getEventId() {
        return eventId;
    }
    
    public void setEventId(int eventId) {
        this.eventId = eventId;
    }
    
    public ReactionType getReactionType() {
        return reactionType;
    }
    
    public void setReactionType(ReactionType reactionType) {
        this.reactionType = reactionType;
    }
    
    public LocalDateTime getDateReaction() {
        return dateReaction;
    }
    
    public void setDateReaction(LocalDateTime dateReaction) {
        this.dateReaction = dateReaction;
    }
    
    @Override
    public String toString() {
        return "EventReaction{" +
                "id=" + id +
                ", userId=" + userId +
                ", eventId=" + eventId +
                ", reactionType=" + reactionType +
                ", dateReaction=" + dateReaction +
                '}';
    }
}
