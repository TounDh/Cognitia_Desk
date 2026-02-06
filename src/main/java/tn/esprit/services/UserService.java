package tn.esprit.services;



import tn.esprit.models.User;
import tn.esprit.exceptions.UserAlreadyExistsException;
import tn.esprit.exceptions.UserNotFoundException;
import tn.esprit.interfaces.IUser;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserService implements IUser {
    private final Connection connection;

    public UserService() {
        this.connection = MyDataBase.getInstance().getCnx();
    }

    // CREATE METHODS
    @Override
    public User registerApprenant(User user) throws UserAlreadyExistsException, SQLException {
        checkEmailUniqueness(user.getEmail());

        String sql = "INSERT INTO user (username, email, password, first_name, last_name, phone_number, roles, level, interests, is_verified, created_at, is_phone_verified) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), 0)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashPassword(user.getPassword()));
            ps.setString(4, user.getFirstName());
            ps.setString(5, user.getLastName());
            ps.setString(6, user.getPhoneNumber());
            ps.setString(7, "[\"ROLE_APPRENANT\"]"); // Format JSON pour le champ roles
            ps.setInt(8, user.getLevel());
            // Convertir la liste d'intérêts en format JSON
            List<String> interests = user.getInterests();
            String interestsJson = interests != null && !interests.isEmpty() ?
                    "[\"" + String.join("\",\"", interests) + "\"]" : "[]"; // Format JSON
            ps.setString(9, interestsJson);
            ps.setBoolean(10, false); // Les apprenants doivent être vérifiés après l'inscription

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
            return user;
        }
    }

    @Override
    public User addInstructeur(User user) throws UserAlreadyExistsException, SQLException {
        checkEmailUniqueness(user.getEmail());

        String sql = "INSERT INTO user (username, email, password, first_name, last_name, phone_number, roles, biographie, photo, is_verified, created_at, is_phone_verified) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), 0)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashPassword(user.getPassword()));
            ps.setString(4, user.getFirstName());
            ps.setString(5, user.getLastName());
            ps.setString(6, user.getPhoneNumber());
            ps.setString(7, "[\"ROLE_INSTRUCTEUR\"]"); // Format JSON pour le champ roles
            ps.setString(8, user.getBiographie());
            ps.setString(9, user.getPhoto());
            ps.setBoolean(10, true); // Définir is_verified à true par défaut pour les instructeurs ajoutés par l'admin

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
            return user;
        }
    }

    // READ METHODS
    @Override
    public User getUserById(int id) throws UserNotFoundException, SQLException {
        String sql = "SELECT * FROM user WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try {
                        return User.fromResultSet(rs);
                    } catch (Exception e) {
                        System.out.println("Erreur lors de la lecture de l'utilisateur: " + e.getMessage());
                        throw new UserNotFoundException("Erreur lors de la lecture de l'utilisateur: " + e.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur SQL lors de la récupération de l'utilisateur: " + e.getMessage());
            throw e;
        }
        throw new UserNotFoundException("User with id " + id + " not found");
    }

    @Override
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM user";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                try {
                    users.add(User.fromResultSet(rs));
                } catch (Exception e) {
                    System.out.println("Erreur lors de la lecture d'un utilisateur: " + e.getMessage());
                    // Continuer avec l'utilisateur suivant
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur SQL lors de la récupération des utilisateurs: " + e.getMessage());
            throw e;
        }
        return users;
    }

    /**
     * Met à jour les informations du profil d'un utilisateur
     * @param user L'utilisateur avec les nouvelles informations
     * @return true si la mise à jour a réussi, false sinon
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean updateUserProfile(User user) throws SQLException {
        // Vérifier si l'utilisateur existe
        try {
            getUserById(user.getId());
        } catch (UserNotFoundException e) {
            return false;
        }

        // Construire la requête SQL en fonction du rôle de l'utilisateur
        StringBuilder sqlBuilder = new StringBuilder("UPDATE user SET username = ?, email = ?, first_name = ?, last_name = ?, phone_number = ?");

        // Ajouter le mot de passe s'il est fourni (non vide et non null)
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            sqlBuilder.append(", password = ?");
        }

        // Ajouter les champs spécifiques selon le rôle
        String role = user.getRoles();
        boolean isApprenant = role != null && role.contains("ROLE_APPRENANT");
        boolean isInstructeur = role != null && role.contains("ROLE_INSTRUCTEUR");

        if (isApprenant) {
            sqlBuilder.append(", level = ?, interests = ?");
        } else if (isInstructeur) {
            sqlBuilder.append(", biographie = ?, photo = ?");
        }

        sqlBuilder.append(" WHERE id = ?");

        try (PreparedStatement ps = connection.prepareStatement(sqlBuilder.toString())) {
            int paramIndex = 1;

            // Paramètres communs à tous les utilisateurs
            ps.setString(paramIndex++, user.getUsername());
            ps.setString(paramIndex++, user.getEmail());
            ps.setString(paramIndex++, user.getFirstName());
            ps.setString(paramIndex++, user.getLastName());
            ps.setString(paramIndex++, user.getPhoneNumber());

            // Mot de passe si fourni
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                ps.setString(paramIndex++, user.getPassword());
            }

            // Paramètres spécifiques selon le rôle
            if (isApprenant) {
                ps.setInt(paramIndex++, user.getLevel());

                // Convertir la liste d'intérêts en chaîne de caractères séparée par des virgules
                List<String> interests = user.getInterests();
                String interestsStr = interests != null ? String.join(",", interests) : "";
                ps.setString(paramIndex++, interestsStr);
            } else if (isInstructeur) {
                ps.setString(paramIndex++, user.getBiographie());
                ps.setString(paramIndex++, user.getPhoto());
            }

            // ID de l'utilisateur
            ps.setInt(paramIndex, user.getId());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Vérifie si le mot de passe fourni correspond au mot de passe de l'utilisateur
     * @param email L'email de l'utilisateur
     * @param password Le mot de passe à vérifier
     * @return true si le mot de passe est correct, false sinon
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean verifyPassword(String email, String password) throws SQLException {
        String sql = "SELECT password FROM user WHERE email = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    return storedPassword.equals(password);
                }
            }
        }

        return false;
    }

    // UPDATE METHODS
    @Override
    public User updateUser(User user) throws UserNotFoundException, SQLException {
        getUserById(user.getId()); // Vérifie que l'utilisateur existe

        String sql = "UPDATE user SET username = ?, first_name = ?, last_name = ?, phone_number = ?, " +
                "level = ?, interests = ?, biographie = ?, photo = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            ps.setString(4, user.getPhoneNumber());

            if ("ROLE_APPRENANT".equals(user.getRoles()) || (user.getRoles() != null && user.getRoles().contains("ROLE_APPRENANT"))) {
                ps.setInt(5, user.getLevel());

                // Convertir la liste d'intérêts en format JSON
                List<String> interests = user.getInterests();
                String interestsJson = interests != null && !interests.isEmpty() ?
                        "[\"" + String.join("\",\"", interests) + "\"]" : "[]"; // Format JSON
                ps.setString(6, interestsJson);

                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, user.getBiographie());
                ps.setString(8, user.getPhoto());
            }

            ps.setInt(9, user.getId());
            ps.executeUpdate();
        }
        return user;
    }

    // DELETE METHOD
    @Override
    public void deleteUser(int id) throws UserNotFoundException, SQLException {
        getUserById(id); // Vérifie que l'utilisateur existe

        String sql = "DELETE FROM user WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public User login(String email, String password) throws UserNotFoundException, SQLException {
        // 1. Trouver l'utilisateur par email
        User user = getUserByEmail(email);

        try {
            // 2. Vérifier si le compte est verrouillé
            if (user.isLocked()) {
                // Vérifier si la période de verrouillage est terminée
                if (user.getLockedUntil() != null && user.getLockedUntil().isBefore(LocalDateTime.now())) {
                    try {
                        // Déverrouiller le compte
                        unlockAccount(user.getId());
                        user.setLocked(false);
                        user.setLockedUntil(null);
                        user.setLoginAttempts(0);
                    } catch (SQLException e) {
                        System.err.println("Erreur lors du déverrouillage du compte: " + e.getMessage());
                        // Continuer malgré l'erreur
                    }
                } else {
                    // Le compte est toujours verrouillé
                    throw new UserNotFoundException("Compte verrouillé. Veuillez réessayer plus tard ou contacter l'administrateur.");
                }
            }

            // 3. Vérifier le mot de passe
            if (!hashPassword(password).equals(user.getPassword())) {
                try {
                    // Incrémenter le compteur d'échecs de connexion
                    incrementLoginAttempts(user.getId());

                    // Vérifier si le compte doit être verrouillé
                    if (user.getLoginAttempts() + 1 >= 3) { // 3 tentatives max
                        try {
                            // Verrouiller le compte pour 30 minutes
                            lockAccount(user.getId(), 30);
                        } catch (SQLException e) {
                            System.err.println("Erreur lors du verrouillage du compte: " + e.getMessage());
                            // Continuer malgré l'erreur
                        }
                        throw new UserNotFoundException("Compte verrouillé après 3 tentatives échouées. Veuillez réessayer dans 30 minutes.");
                    }
                } catch (SQLException e) {
                    System.err.println("Erreur lors de l'incrémentation des tentatives de connexion: " + e.getMessage());
                    // Ignorer l'erreur et continuer
                }

                throw new UserNotFoundException("Mot de passe incorrect");
            }

            try {
                // 4. Réinitialiser le compteur d'échecs de connexion
                resetLoginAttempts(user.getId());
            } catch (SQLException e) {
                System.err.println("Erreur lors de la réinitialisation des tentatives de connexion: " + e.getMessage());
                // Ignorer l'erreur et continuer
            }
        } catch (Exception e) {
            if (!(e instanceof UserNotFoundException)) {
                System.err.println("Erreur lors de la vérification du verrouillage de compte: " + e.getMessage());
                // Ignorer l'erreur et continuer avec la vérification du mot de passe
                if (!hashPassword(password).equals(user.getPassword())) {
                    throw new UserNotFoundException("Mot de passe incorrect");
                }
            } else {
                throw e; // Relancer l'exception UserNotFoundException
            }
        }

        // 5. Mettre à jour la dernière connexion
        String updateSql = "UPDATE user SET last_connexion = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
            ps.setInt(1, user.getId());
            ps.executeUpdate();
        }

        return user;
    }

    /**
     * Incrémente le compteur d'échecs de connexion
     * @param userId ID de l'utilisateur
     * @throws SQLException En cas d'erreur SQL
     */
    private void incrementLoginAttempts(int userId) throws SQLException {
        String sql = "UPDATE user SET login_attempts = login_attempts + 1 WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Réinitialise le compteur d'échecs de connexion
     * @param userId ID de l'utilisateur
     * @throws SQLException En cas d'erreur SQL
     */
    private void resetLoginAttempts(int userId) throws SQLException {
        String sql = "UPDATE user SET login_attempts = 0 WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Verrouille un compte utilisateur
     * @param userId ID de l'utilisateur
     * @param minutes Durée du verrouillage en minutes
     * @throws SQLException En cas d'erreur SQL
     */
    public void lockAccount(int userId, int minutes) throws SQLException {
        String sql = "UPDATE user SET is_locked = true, locked_until = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now().plusMinutes(minutes)));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Déverrouille un compte utilisateur
     * @param userId ID de l'utilisateur
     * @throws SQLException En cas d'erreur SQL
     */
    public void unlockAccount(int userId) throws SQLException {
        String sql = "UPDATE user SET is_locked = false, locked_until = NULL, login_attempts = 0 WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }
    // HELPER METHODS
    private void checkEmailUniqueness(String email) throws SQLException, UserAlreadyExistsException {
        String sql = "SELECT 1 FROM user WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new UserAlreadyExistsException("Email " + email + " already exists");
                }
            }
        }
    }
    @Override
    public User getUserByEmail(String email) throws UserNotFoundException, SQLException {
        String sql = "SELECT * FROM user WHERE email = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try {
                        return User.fromResultSet(rs);
                    } catch (Exception e) {
                        System.out.println("Erreur lors de la lecture de l'utilisateur: " + e.getMessage());
                        throw new UserNotFoundException("Erreur lors de la lecture de l'utilisateur: " + e.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur SQL lors de la récupération de l'utilisateur: " + e.getMessage());
            throw e;
        }
        throw new UserNotFoundException("User with email " + email + " not found");
    }

    @Override
    public List<User> getUsersByRole(String role) throws SQLException {
        List<User> users = new ArrayList<>();
        // Sélectionner tous les utilisateurs et filtrer par rôle
        String sql = "SELECT * FROM user";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                try {
                    User user = User.fromResultSet(rs);
                    String userRole = user.getRoles();

                    // Vérifier si le rôle de l'utilisateur contient le rôle recherché
                    if (userRole != null && userRole.contains(role)) {
                        users.add(user);
                    }
                } catch (Exception e) {
                    System.out.println("Erreur lors de la lecture d'un utilisateur: " + e.getMessage());
                    // Continuer avec l'utilisateur suivant
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur SQL lors de la récupération des utilisateurs: " + e.getMessage());
            throw e;
        }
        return users;
    }

    @Override
    public void updatePassword(int userId, String newPassword) throws UserNotFoundException, SQLException {
        getUserById(userId); // Vérifie que l'utilisateur existe

        String sql = "UPDATE user SET password = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, hashPassword(newPassword));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }



    private String hashPassword(String password) {
        // Implémentez votre logique de hashage (BCrypt, Argon2, etc.)
        return password; // À remplacer par un vrai hash en production
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur
     * @param email Email de l'utilisateur
     * @param newPassword Nouveau mot de passe
     * @return true si la réinitialisation a réussi, false sinon
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean resetPassword(String email, String newPassword) throws SQLException {
        String query = "UPDATE user SET password = ? WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            // Hasher le mot de passe avant de le stocker
            stmt.setString(1, hashPassword(newPassword));
            stmt.setString(2, email);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Met à jour le statut de vérification du téléphone d'un utilisateur
     * @param userId ID de l'utilisateur
     * @param isVerified true si le téléphone est vérifié, false sinon
     * @return true si la mise à jour a réussi, false sinon
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean updatePhoneVerificationStatus(int userId, boolean isVerified) throws SQLException {
        String query = "UPDATE user SET is_phone_verified = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setBoolean(1, isVerified);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

}