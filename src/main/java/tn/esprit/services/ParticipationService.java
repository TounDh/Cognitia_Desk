package tn.esprit.services;

import tn.esprit.models.Participation;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour gérer les participations aux événements
 */
public class ParticipationService {
    private final Connection conn = MyDataBase.getInstance().getCnx();

    /**
     * Ajoute une participation à un événement
     * @param participation La participation à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean addParticipation(Participation participation) {
        String sql = "INSERT INTO participation (user_id, event_id, date_participation) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, participation.getUserId());
            pstmt.setInt(2, participation.getEventId());
            pstmt.setTimestamp(3, Timestamp.valueOf(participation.getDateParticipation()));

            System.out.println("Tentative d'ajout de participation: User ID=" + participation.getUserId() + ", Event ID=" + participation.getEventId());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        participation.setId(rs.getInt(1));
                        System.out.println("Participation ajoutée avec succès, ID=" + participation.getId());
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la participation : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Supprime une participation à un événement
     * @param userId L'ID de l'utilisateur
     * @param eventId L'ID de l'événement
     * @return true si la suppression a réussi, false sinon
     */
    public boolean removeParticipation(int userId, int eventId) {
        String sql = "DELETE FROM participation WHERE user_id = ? AND event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, eventId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression de la participation : " + e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie si un utilisateur participe à un événement
     * @param userId L'ID de l'utilisateur
     * @param eventId L'ID de l'événement
     * @return true si l'utilisateur participe à l'événement, false sinon
     */
    public boolean isParticipating(int userId, int eventId) {
        String sql = "SELECT COUNT(*) FROM participation WHERE user_id = ? AND event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, eventId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification de la participation : " + e.getMessage());
            return false;
        }
    }

    /**
     * Récupère la liste des participants à un événement
     * @param eventId L'ID de l'événement
     * @return La liste des participations
     */
    public List<Participation> getParticipantsByEventId(int eventId) {
        List<Participation> participants = new ArrayList<>();
        String sql = "SELECT p.id, p.user_id, p.event_id, p.date_participation " +
                     "FROM participation p " +
                     "WHERE p.event_id = ?";

        System.out.println("Recherche des participants pour l'événement ID: " + eventId);

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);

            // Afficher la requête SQL pour déboguer
            System.out.println("Requête SQL: " + pstmt.toString());

            try (ResultSet rs = pstmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    Participation participation = new Participation();
                    participation.setId(rs.getInt("id"));
                    participation.setUserId(rs.getInt("user_id"));
                    participation.setEventId(rs.getInt("event_id"));
                    participation.setDateParticipation(rs.getTimestamp("date_participation").toLocalDateTime());

                    // Récupérer les informations de l'utilisateur séparément
                    int userId = participation.getUserId();
                    try (PreparedStatement userStmt = conn.prepareStatement("SELECT * FROM user WHERE id = ?")) {
                        userStmt.setInt(1, userId);
                        try (ResultSet userRs = userStmt.executeQuery()) {
                            if (userRs.next()) {
                                // Essayer de récupérer le nom d'utilisateur (peut être dans différentes colonnes selon votre schéma)
                                String userName = "";
                                try {
                                    // Essayer différentes colonnes possibles pour le nom
                                    userName = userRs.getString("username");
                                } catch (SQLException e1) {
                                    try {
                                        userName = userRs.getString("name");
                                    } catch (SQLException e2) {
                                        try {
                                            // Si nom et prénom sont séparés
                                            String nom = userRs.getString("nom");
                                            String prenom = userRs.getString("prenom");
                                            userName = prenom + " " + nom;
                                        } catch (SQLException e3) {
                                            // Utiliser l'ID comme nom par défaut
                                            userName = "Utilisateur " + userId;
                                        }
                                    }
                                }

                                // Essayer de récupérer l'email
                                String userEmail = "";
                                try {
                                    userEmail = userRs.getString("email");
                                } catch (SQLException e) {
                                    userEmail = "email non disponible";
                                }

                                participation.setUserName(userName);
                                participation.setUserEmail(userEmail);

                                System.out.println("Participant trouvé: " + userName + " (" + userEmail + ")");
                            } else {
                                participation.setUserName("Utilisateur " + userId);
                                participation.setUserEmail("email non disponible");
                                System.out.println("Utilisateur non trouvé pour l'ID: " + userId);
                            }
                        }
                    } catch (SQLException e) {
                        System.out.println("Erreur lors de la récupération des informations utilisateur : " + e.getMessage());
                        participation.setUserName("Utilisateur " + userId);
                        participation.setUserEmail("email non disponible");
                    }

                    participants.add(participation);
                }
                System.out.println("Nombre de participants trouvés: " + count);
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des participants : " + e.getMessage());
            e.printStackTrace();
        }

        return participants;
    }

    /**
     * Récupère toutes les participations
     * @return La liste de toutes les participations
     */
    public List<Participation> getAllParticipations() {
        List<Participation> participations = new ArrayList<>();

        // D'abord, vérifions la structure de la table user
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("DESCRIBE user")) {
            System.out.println("Structure de la table user:");
            while (rs.next()) {
                System.out.println("- Colonne: " + rs.getString("Field") + ", Type: " + rs.getString("Type"));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de la structure de la table user : " + e.getMessage());
        }

        // Utiliser une requête simplifiée sans joindre les informations utilisateur
        String sql = "SELECT p.id, p.user_id, p.event_id, p.date_participation " +
                     "FROM participation p";

        System.out.println("Récupération de toutes les participations");

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int count = 0;
            while (rs.next()) {
                count++;
                Participation participation = new Participation();
                participation.setId(rs.getInt("id"));
                participation.setUserId(rs.getInt("user_id"));
                participation.setEventId(rs.getInt("event_id"));
                participation.setDateParticipation(rs.getTimestamp("date_participation").toLocalDateTime());

                // Récupérer les informations de l'utilisateur séparément
                int userId = participation.getUserId();
                try (PreparedStatement userStmt = conn.prepareStatement("SELECT * FROM user WHERE id = ?")) {
                    userStmt.setInt(1, userId);
                    try (ResultSet userRs = userStmt.executeQuery()) {
                        if (userRs.next()) {
                            // Essayer de récupérer le nom d'utilisateur (peut être dans différentes colonnes selon votre schéma)
                            String userName = "";
                            try {
                                // Essayer différentes colonnes possibles pour le nom
                                userName = userRs.getString("username");
                            } catch (SQLException e1) {
                                try {
                                    userName = userRs.getString("name");
                                } catch (SQLException e2) {
                                    try {
                                        // Si nom et prénom sont séparés
                                        String nom = userRs.getString("nom");
                                        String prenom = userRs.getString("prenom");
                                        userName = prenom + " " + nom;
                                    } catch (SQLException e3) {
                                        // Utiliser l'ID comme nom par défaut
                                        userName = "Utilisateur " + userId;
                                    }
                                }
                            }

                            // Essayer de récupérer l'email
                            String userEmail = "";
                            try {
                                userEmail = userRs.getString("email");
                            } catch (SQLException e) {
                                userEmail = "email non disponible";
                            }

                            participation.setUserName(userName);
                            participation.setUserEmail(userEmail);

                            System.out.println("Informations utilisateur récupérées: " + userName + " (" + userEmail + ")");
                        } else {
                            participation.setUserName("Utilisateur " + userId);
                            participation.setUserEmail("email non disponible");
                            System.out.println("Utilisateur non trouvé pour l'ID: " + userId);
                        }
                    }
                } catch (SQLException e) {
                    System.out.println("Erreur lors de la récupération des informations utilisateur : " + e.getMessage());
                    participation.setUserName("Utilisateur " + userId);
                    participation.setUserEmail("email non disponible");
                }

                System.out.println("Participation trouvée: User ID=" + participation.getUserId() + ", Event ID=" + participation.getEventId());

                participations.add(participation);
            }

            System.out.println("Nombre total de participations: " + count);
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de toutes les participations : " + e.getMessage());
            e.printStackTrace();
        }

        return participations;
    }

    /**
     * Vérifie si la table participation existe et contient des données
     * @return true si la table existe et contient des données, false sinon
     */
    public boolean checkParticipationTable() {
        try {
            // Vérifier si la table participation existe
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'participation'")) {
                    if (!rs.next()) {
                        System.out.println("La table participation n'existe pas");
                        return false;
                    }
                }
            }

            // Vérifier si la table participation contient des données
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM participation")) {
                    if (rs.next()) {
                        int count = rs.getInt(1);
                        System.out.println("La table participation contient " + count + " enregistrements");
                        return count > 0;
                    }
                }
            }

            return false;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification de la table participation : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Récupère le nombre de participants à un événement
     * @param eventId L'ID de l'événement
     * @return Le nombre de participants
     */
    public int getParticipantCount(int eventId) {
        String sql = "SELECT COUNT(*) FROM participation WHERE event_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors du comptage des participants : " + e.getMessage());
            return 0;
        }
    }

    /**
     * Récupère la liste des événements auxquels un utilisateur participe
     * @param userId L'ID de l'utilisateur
     * @return La liste des IDs d'événements
     */
    public List<Integer> getEventsByUserId(int userId) {
        List<Integer> eventIds = new ArrayList<>();
        String sql = "SELECT event_id FROM participation WHERE user_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    eventIds.add(rs.getInt("event_id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des événements : " + e.getMessage());
        }

        return eventIds;
    }

    /**
     * Vérifie si un utilisateur participe à un événement
     * @param userId L'ID de l'utilisateur
     * @param eventId L'ID de l'événement
     * @return true si l'utilisateur participe à l'événement, false sinon
     */
    public boolean isUserParticipating(int userId, int eventId) {
        String sql = "SELECT COUNT(*) FROM participation WHERE user_id = ? AND event_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, eventId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification de la participation : " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Ajoute une nouvelle participation
     * @param participation La participation à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean add(Participation participation) {
        String sql = "INSERT INTO participation (user_id, event_id, date_participation) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, participation.getUserId());
            pstmt.setInt(2, participation.getEventId());

            // Convertir LocalDateTime en Timestamp
            if (participation.getDateParticipation() != null) {
                pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(participation.getDateParticipation()));
            } else {
                pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            }

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la participation : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Alias pour add() pour compatibilité
     * @param participation La participation à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean create(Participation participation) {
        return add(participation);
    }

    /**
     * Alias pour add() pour compatibilité
     * @param participation La participation à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean save(Participation participation) {
        return add(participation);
    }
}
