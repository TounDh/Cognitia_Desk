package tn.esprit.services;



import tn.esprit.models.Event;
import tn.esprit.utils.MyDataBase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventService {
    private Connection conn = MyDataBase.getInstance().getCnx();

    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM event";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Event e = new Event();
                e.setId(rs.getInt("id"));
                e.setTitre(rs.getString("titre"));
                e.setDescription(rs.getString("description"));
                e.setDateDebut(rs.getTimestamp("date_debut"));
                e.setDateFin(rs.getTimestamp("date_fin"));
                e.setLieu(rs.getString("lieu"));
                e.setType(rs.getString("type"));
                e.setImage(rs.getString("image"));
                e.setLikes(rs.getInt("likes"));
                e.setDislikes(rs.getInt("dislikes"));
                events.add(e);
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors du chargement des événements : " + e.getMessage());
        }
        return events;
    }

    public int addEventAndGetId(Event event) {
        String sql = "INSERT INTO event (titre, description, date_debut, date_fin, lieu, type, image, likes, dislikes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, event.getTitre());
            pstmt.setString(2, event.getDescription());
            pstmt.setTimestamp(3, event.getDateDebut());
            pstmt.setTimestamp(4, event.getDateFin());
            pstmt.setString(5, event.getLieu());
            pstmt.setString(6, event.getType());
            pstmt.setString(7, event.getImage());
            pstmt.setInt(8, event.getLikes());
            pstmt.setInt(9, event.getDislikes());
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de l'événement : " + e.getMessage());
            return -1;
        }
    }

    public boolean addEvent(Event event) {
        int id = addEventAndGetId(event);
        return id > 0;
    }

    public Event getEventById(int id) {
        String sql = "SELECT * FROM event WHERE id = ?";
        Event event = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                event = new Event();
                event.setId(rs.getInt("id"));
                event.setTitre(rs.getString("titre"));
                event.setDescription(rs.getString("description"));
                event.setDateDebut(rs.getTimestamp("date_debut"));
                event.setDateFin(rs.getTimestamp("date_fin"));
                event.setLieu(rs.getString("lieu"));
                event.setType(rs.getString("type"));
                event.setImage(rs.getString("image"));
                event.setLikes(rs.getInt("likes"));
                event.setDislikes(rs.getInt("dislikes"));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de l'événement : " + e.getMessage());
        }
        return event;
    }

    public boolean updateEvent(Event event) {
        String sql = "UPDATE event SET titre = ?, description = ?, date_debut = ?, date_fin = ?, lieu = ?, type = ?, image = ?, likes = ?, dislikes = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, event.getTitre());
            pstmt.setString(2, event.getDescription());
            pstmt.setTimestamp(3, event.getDateDebut());
            pstmt.setTimestamp(4, event.getDateFin());
            pstmt.setString(5, event.getLieu());
            pstmt.setString(6, event.getType());
            pstmt.setString(7, event.getImage());
            pstmt.setInt(8, event.getLikes());
            pstmt.setInt(9, event.getDislikes());
            pstmt.setInt(10, event.getId());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour de l'événement : " + e.getMessage());
            return false;
        }
    }

    public boolean deleteEvent(int id) {
        String sql = "DELETE FROM event WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression de l'événement : " + e.getMessage());
            return false;
        }
    }

    public boolean incrementLikes(int eventId) {
        String sql = "UPDATE event SET likes = likes + 1 WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'incrémentation des likes : " + e.getMessage());
            return false;
        }
    }

    public boolean incrementDislikes(int eventId) {
        String sql = "UPDATE event SET dislikes = dislikes + 1 WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'incrémentation des dislikes : " + e.getMessage());
            return false;
        }
    }
}