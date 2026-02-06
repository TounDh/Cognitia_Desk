package tn.esprit.services;


import tn.esprit.models.Commentaire;
import tn.esprit.utils.MyDataBase;


import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommentaireService {

    /**
     * Convertit les codes d'échappement Unicode en caractères Unicode
     * @param input Le texte contenant des codes d'échappement Unicode
     * @return Le texte avec les caractères Unicode correctement décodés
     */
    private String decodeUnicodeEscapes(String input) {
        if (input == null) {
            return null;
        }


        Pattern pattern = Pattern.compile("\\\\u([0-9a-fA-F]{4})");
        Matcher matcher = pattern.matcher(input);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            // Convertir le code hexadécimal en caractère Unicode
            String hexCode = matcher.group(1);
            int codePoint = Integer.parseInt(hexCode, 16);
            String replacement = String.valueOf((char) codePoint);
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }
    private final Connection conn = MyDataBase.getInstance().getCnx();

    public boolean addCommentaire(Commentaire commentaire) {
        try {
            // Décoder les émojis dans le titre et le contenu
            String titre = commentaire.getTitre();
            String contenu = commentaire.getContenu();

            // Essayer d'abord avec les colonnes is_admin et user_id
            String sql = "INSERT INTO commentaire (titre, contenu, date_actuelle, evenement_id, is_admin, user_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, titre);
                pstmt.setString(2, contenu);
                pstmt.setTimestamp(3, Timestamp.valueOf(commentaire.getDateActuelle()));
                pstmt.setInt(4, commentaire.getEvenementId());
                pstmt.setBoolean(5, commentaire.isAdmin());
                pstmt.setInt(6, commentaire.getUserId());

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            commentaire.setId(rs.getInt(1));
                        }
                    }
                    return true;
                }
                return false;
            }
        } catch (SQLException e) {
            // Si la colonne user_id n'existe pas, essayer sans
            System.out.println("Erreur lors de l'ajout du commentaire avec user_id : " + e.getMessage());
            System.out.println("Tentative d'ajout sans la colonne user_id...");

            try {
                // Essayer avec is_admin mais sans user_id
                String sql = "INSERT INTO commentaire (titre, contenu, date_actuelle, evenement_id, is_admin) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, commentaire.getTitre());
                    pstmt.setString(2, commentaire.getContenu());
                    pstmt.setTimestamp(3, Timestamp.valueOf(commentaire.getDateActuelle()));
                    pstmt.setInt(4, commentaire.getEvenementId());
                    pstmt.setBoolean(5, commentaire.isAdmin());

                    int rowsAffected = pstmt.executeUpdate();
                    if (rowsAffected > 0) {
                        try (ResultSet rs = pstmt.getGeneratedKeys()) {
                            if (rs.next()) {
                                commentaire.setId(rs.getInt(1));
                            }
                        }
                        return true;
                    }
                    return false;
                }
            } catch (SQLException e2) {
                // Si la colonne is_admin n'existe pas non plus, essayer sans les deux
                System.out.println("Erreur lors de l'ajout du commentaire avec is_admin : " + e2.getMessage());
                System.out.println("Tentative d'ajout sans les colonnes is_admin et user_id...");

                String sql = "INSERT INTO commentaire (titre, contenu, date_actuelle, evenement_id) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, commentaire.getTitre());
                    pstmt.setString(2, commentaire.getContenu());
                    pstmt.setTimestamp(3, Timestamp.valueOf(commentaire.getDateActuelle()));
                    pstmt.setInt(4, commentaire.getEvenementId());

                    int rowsAffected = pstmt.executeUpdate();
                    if (rowsAffected > 0) {
                        try (ResultSet rs = pstmt.getGeneratedKeys()) {
                            if (rs.next()) {
                                commentaire.setId(rs.getInt(1));
                            }
                        }
                        return true;
                    }
                    return false;
                } catch (SQLException e3) {
                    System.out.println("Erreur lors de l'ajout du commentaire sans is_admin et user_id : " + e3.getMessage());
                    return false;
                }
            }
        }
    }

    /**
     * Affiche les informations de débogage sur les utilisateurs
     */
    public void debugUserInfo() {
        // Vérifier la structure de la table user
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("DESCRIBE user")) {
            System.out.println("Structure de la table user:");
            while (rs.next()) {
                System.out.println("- Colonne: " + rs.getString("Field") + ", Type: " + rs.getString("Type"));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de la structure de la table user : " + e.getMessage());
        }

        // Afficher les 10 premiers utilisateurs
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM user LIMIT 10")) {
            System.out.println("\nListe des 10 premiers utilisateurs:");
            while (rs.next()) {
                System.out.print("ID: " + rs.getInt("id") + ", ");

                // Essayer de récupérer différentes colonnes
                try { System.out.print("Username: " + rs.getString("username") + ", "); } catch (SQLException e) {}
                try { System.out.print("Email: " + rs.getString("email") + ", "); } catch (SQLException e) {}
                try { System.out.print("Nom: " + rs.getString("nom") + ", "); } catch (SQLException e) {}
                try { System.out.print("Prénom: " + rs.getString("prenom") + ", "); } catch (SQLException e) {}
                try { System.out.print("Rôles: " + rs.getString("roles")); } catch (SQLException e) {}

                System.out.println();
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des utilisateurs : " + e.getMessage());
        }
    }

    public List<Commentaire> getCommentairesByEventId(int eventId) {
        // Afficher les informations de débogage sur les utilisateurs
        debugUserInfo();

        List<Commentaire> commentaires = new ArrayList<>();
        String sql = "SELECT c.*, u.username, u.roles FROM commentaire c LEFT JOIN user u ON c.user_id = u.id WHERE c.evenement_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Commentaire commentaire = new Commentaire();
                commentaire.setId(rs.getInt("id"));

                // Récupérer et décoder le titre et le contenu
                String titre = rs.getString("titre");
                String contenu = rs.getString("contenu");

                // Décoder les émojis si nécessaire
                if (titre != null && titre.contains("\\u")) {
                    titre = decodeUnicodeEscapes(titre);
                    System.out.println("Emoji décodé dans le titre: " + titre);
                }
                if (contenu != null && contenu.contains("\\u")) {
                    contenu = decodeUnicodeEscapes(contenu);
                    System.out.println("Emoji décodé dans le contenu: " + contenu);
                }

                commentaire.setTitre(titre);
                commentaire.setContenu(contenu);
                commentaire.setDateActuelle(rs.getTimestamp("date_actuelle").toLocalDateTime());
                commentaire.setEvenementId(rs.getInt("evenement_id"));

                // Récupérer l'indicateur d'administrateur (avec gestion des valeurs NULL)
                try {
                    commentaire.setAdmin(rs.getBoolean("is_admin"));
                } catch (SQLException e) {
                    // Si la colonne n'existe pas ou est NULL, on considère que ce n'est pas un commentaire d'admin
                    commentaire.setAdmin(false);
                }

                // Récupérer l'ID de l'utilisateur (avec gestion des valeurs NULL)
                try {
                    commentaire.setUserId(rs.getInt("user_id"));
                } catch (SQLException e) {
                    // Si la colonne n'existe pas ou est NULL, on ne définit pas d'utilisateur
                    System.out.println("Pas d'utilisateur associé au commentaire ID: " + commentaire.getId());
                }

                // Récupérer les informations de l'utilisateur
                try {
                    // Essayer de récupérer le nom d'utilisateur
                    String username = rs.getString("username");
                    if (username != null && !username.isEmpty()) {
                        commentaire.setUserName(username);

                        // Récupérer le rôle de l'utilisateur
                        String roles = rs.getString("roles");
                        commentaire.setUserRole(roles);

                        System.out.println("Commentaire ID: " + commentaire.getId() + " posté par: " + username + " (" + roles + ")");
                    } else {
                        // Si username est null ou vide, essayer de récupérer d'autres informations
                        getUserInfoFromDatabase(commentaire);
                    }
                } catch (SQLException e) {
                    // En cas d'erreur, essayer de récupérer les informations de l'utilisateur directement
                    System.out.println("Erreur lors de la récupération des informations utilisateur : " + e.getMessage());
                    getUserInfoFromDatabase(commentaire);
                }

                commentaires.add(commentaire);
            }
            System.out.println("Loaded " + commentaires.size() + " comments for event ID: " + eventId);
        } catch (SQLException e) {
            System.out.println("Erreur lors du chargement des commentaires pour l'événement : " + e.getMessage());
        }
        return commentaires;
    }

    // Other methods (unchanged)
    /**
     * Récupère les informations de l'utilisateur directement depuis la base de données
     * @param commentaire Le commentaire pour lequel récupérer les informations de l'utilisateur
     */
    private void getUserInfoFromDatabase(Commentaire commentaire) {
        if (commentaire.getUserId() <= 0) {
            // Si l'ID de l'utilisateur n'est pas défini, on ne peut pas récupérer ses informations
            if (commentaire.isAdmin()) {
                commentaire.setUserName("Administrateur");
                commentaire.setUserRole("ROLE_ADMIN");
            } else {
                commentaire.setUserName("Utilisateur inconnu");
                commentaire.setUserRole("ROLE_UNKNOWN");
            }
            return;
        }

        // Essayer différentes requêtes pour récupérer les informations de l'utilisateur
        String[] queries = {
            "SELECT username, roles FROM user WHERE id = ?",
            "SELECT nom, prenom, roles FROM user WHERE id = ?",
            "SELECT email, roles FROM user WHERE id = ?"
        };

        for (String query : queries) {
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, commentaire.getUserId());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        // Essayer de récupérer le nom d'utilisateur
                        try {
                            String username = rs.getString("username");
                            if (username != null && !username.isEmpty()) {
                                commentaire.setUserName(username);
                                String roles = rs.getString("roles");
                                commentaire.setUserRole(roles);
                                System.out.println("Informations utilisateur récupérées via username: " + username);
                                return;
                            }
                        } catch (SQLException e) {
                            // La colonne username n'existe pas, essayer nom et prénom
                        }

                        // Essayer de récupérer nom et prénom
                        try {
                            String nom = rs.getString("nom");
                            String prenom = rs.getString("prenom");
                            if (nom != null && prenom != null) {
                                commentaire.setUserName(prenom + " " + nom);
                                String roles = rs.getString("roles");
                                commentaire.setUserRole(roles);
                                System.out.println("Informations utilisateur récupérées via nom/prénom: " + prenom + " " + nom);
                                return;
                            }
                        } catch (SQLException e) {
                            // Les colonnes nom et prénom n'existent pas, essayer email
                        }

                        // Essayer de récupérer l'email
                        try {
                            String email = rs.getString("email");
                            if (email != null && !email.isEmpty()) {
                                commentaire.setUserName(email);
                                String roles = rs.getString("roles");
                                commentaire.setUserRole(roles);
                                System.out.println("Informations utilisateur récupérées via email: " + email);
                                return;
                            }
                        } catch (SQLException e) {
                            // La colonne email n'existe pas
                        }
                    }
                }
            } catch (SQLException e) {
                // Erreur lors de l'exécution de la requête, essayer la suivante
                System.out.println("Erreur lors de l'exécution de la requête: " + query + " - " + e.getMessage());
            }
        }

        // Si aucune information n'a pu être récupérée, utiliser des valeurs par défaut
        if (commentaire.isAdmin()) {
            commentaire.setUserName("Administrateur");
            commentaire.setUserRole("ROLE_ADMIN");
        } else {
            commentaire.setUserName("Apprenant " + commentaire.getUserId());
            commentaire.setUserRole("ROLE_APPRENANT");
        }
    }

    public List<Commentaire> getAllCommentaires() {
        List<Commentaire> commentaires = new ArrayList<>();
        String sql = "SELECT c.*, u.username, u.roles FROM commentaire c LEFT JOIN user u ON c.user_id = u.id";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Commentaire commentaire = new Commentaire();
                commentaire.setId(rs.getInt("id"));

                // Récupérer et décoder le titre et le contenu
                String titre = rs.getString("titre");
                String contenu = rs.getString("contenu");

                // Décoder les émojis si nécessaire
                if (titre != null && titre.contains("\\u")) {
                    titre = decodeUnicodeEscapes(titre);
                    System.out.println("Emoji décodé dans le titre: " + titre);
                }
                if (contenu != null && contenu.contains("\\u")) {
                    contenu = decodeUnicodeEscapes(contenu);
                    System.out.println("Emoji décodé dans le contenu: " + contenu);
                }

                commentaire.setTitre(titre);
                commentaire.setContenu(contenu);
                commentaire.setDateActuelle(rs.getTimestamp("date_actuelle").toLocalDateTime());
                commentaire.setEvenementId(rs.getInt("evenement_id"));

                // Récupérer l'indicateur d'administrateur (avec gestion des valeurs NULL)
                try {
                    commentaire.setAdmin(rs.getBoolean("is_admin"));
                } catch (SQLException e) {
                    // Si la colonne n'existe pas ou est NULL, on considère que ce n'est pas un commentaire d'admin
                    commentaire.setAdmin(false);
                }

                // Récupérer l'ID de l'utilisateur (avec gestion des valeurs NULL)
                try {
                    commentaire.setUserId(rs.getInt("user_id"));
                } catch (SQLException e) {
                    // Si la colonne n'existe pas ou est NULL, on ne définit pas d'utilisateur
                }

                // Récupérer les informations de l'utilisateur
                try {
                    // Essayer de récupérer le nom d'utilisateur
                    String username = rs.getString("username");
                    if (username != null && !username.isEmpty()) {
                        commentaire.setUserName(username);

                        // Récupérer le rôle de l'utilisateur
                        String roles = rs.getString("roles");
                        commentaire.setUserRole(roles);
                    } else {
                        // Si username est null ou vide, essayer de récupérer d'autres informations
                        getUserInfoFromDatabase(commentaire);
                    }
                } catch (SQLException e) {
                    // En cas d'erreur, essayer de récupérer les informations de l'utilisateur directement
                    System.out.println("Erreur lors de la récupération des informations utilisateur : " + e.getMessage());
                    getUserInfoFromDatabase(commentaire);
                }

                commentaires.add(commentaire);
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors du chargement des commentaires : " + e.getMessage());
        }
        return commentaires;
    }

    public Commentaire getCommentaireById(int id) {
        String sql = "SELECT * FROM commentaire WHERE id = ?";
        Commentaire commentaire = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                commentaire = new Commentaire();
                commentaire.setId(rs.getInt("id"));
                commentaire.setTitre(rs.getString("titre"));
                commentaire.setContenu(rs.getString("contenu"));
                commentaire.setDateActuelle(rs.getTimestamp("date_actuelle").toLocalDateTime());
                commentaire.setEvenementId(rs.getInt("evenement_id"));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération du commentaire : " + e.getMessage());
        }
        return commentaire;
    }

    public void updateCommentaire(Commentaire commentaire) {
        String sql = "UPDATE commentaire SET titre = ?, contenu = ?, date_actuelle = ?, evenement_id = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, commentaire.getTitre());
            pstmt.setString(2, commentaire.getContenu());
            pstmt.setTimestamp(3, Timestamp.valueOf(commentaire.getDateActuelle()));
            pstmt.setInt(4, commentaire.getEvenementId());
            pstmt.setInt(5, commentaire.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour du commentaire : " + e.getMessage());
        }
    }

    public boolean deleteCommentaire(int id) {
        String sql = "DELETE FROM commentaire WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression du commentaire : " + e.getMessage());
            return false;
        }
    }
}