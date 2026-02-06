package tn.esprit.models;


import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class User {
    private int id;
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String photo;
    private String phoneNumber;
    private int level;
    private String roles;
    private boolean isVerified;
    private LocalDateTime createdAt;
    private LocalDateTime lastConnexion;
    private boolean isPhoneVerified;
    private List<String> interests;
    private String biographie;
    private List<Evaluation> evaluations;
    private List<Panier> paniers;
    private List<Quiz> quizzes;
    private List<Certificat> certificats;
    private List<UserLog> logs;

    // Champs pour la gestion des échecs de connexion
    private int loginAttempts;
    private boolean isLocked;
    private LocalDateTime lockedUntil;

    // Champ pour la 2FA avec Google Authenticator
    private String googleAuthenticatorSecret;

    // 1. Constructeur protégé pour usage interne
    public User() {
        this.roles = "[\"ROLE_USER\"]"; // Format JSON pour le champ roles
        this.isVerified = false;
        this.isPhoneVerified = false;
        this.createdAt = LocalDateTime.now();
        this.level = 0;

        this.interests = new ArrayList<>();
        this.evaluations = new ArrayList<>();
        this.paniers = new ArrayList<>();
        this.quizzes = new ArrayList<>();
        this.certificats = new ArrayList<>();
        this.logs = new ArrayList<>();
    }

    // 2. Méthodes statiques de création (remplacent les constructeurs)
    public static User createApprenant(ApprenantRegistrationDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRoles("[\"ROLE_APPRENANT\"]"); // Format JSON pour le champ roles
        user.setLevel(dto.getLevel());
        // S'assurer que les intérêts ne sont pas null
        user.setInterests(dto.getInterests() != null ? dto.getInterests() : new ArrayList<>());
        return user;
    }


    public static User createInstructeur(InstructeurRegistrationDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRoles("[\"ROLE_INSTRUCTEUR\"]"); // Format JSON pour le champ roles
        user.setBiographie(dto.getBiographie());
        user.setPhoto(dto.getPhoto());
        return user;
    }




    // 3. Méthode pour charger depuis la DB
    public static User fromResultSet(ResultSet rs) throws SQLException {
        User user = new User();

        // Champs de base
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setPhoneNumber(rs.getString("phone_number"));
        // Conserver le format exact des rôles tel qu'il est dans la base de données
        user.setRoles(rs.getString("roles"));
        user.setVerified(rs.getBoolean("is_verified"));

        // Gestion des dates
        Timestamp ts = rs.getTimestamp("created_at");
        user.setCreatedAt(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());

        ts = rs.getTimestamp("last_connexion");
        if (ts != null) {
            user.setLastConnexion(ts.toLocalDateTime());
        }

        user.setPhoneVerified(rs.getBoolean("is_phone_verified"));

        // Récupérer la clé secrète pour Google Authenticator
        try {
            user.setGoogleAuthenticatorSecret(rs.getString("google_authenticator_secret"));
        } catch (SQLException e) {
            System.out.println("Champ google_authenticator_secret non disponible: " + e.getMessage());
            // Ne pas définir la clé, ce qui désactive la 2FA
        }

        // Récupérer les champs de verrouillage de compte
        try {
            user.setLoginAttempts(rs.getInt("login_attempts"));
            user.setLocked(rs.getBoolean("is_locked"));

            Timestamp lockedUntil = rs.getTimestamp("locked_until");
            if (lockedUntil != null) {
                user.setLockedUntil(lockedUntil.toLocalDateTime());
            }
        } catch (SQLException e) {
            System.out.println("Champs de verrouillage de compte non disponibles: " + e.getMessage());
            // Initialiser les valeurs par défaut
            user.setLoginAttempts(0);
            user.setLocked(false);
            user.setLockedUntil(null);
        }

        // Champs spécifiques avec gestion des erreurs
        try {
            if (user.getRoles() != null && user.getRoles().contains("ROLE_APPRENANT")) {
                // Gérer le cas où level n'est pas un entier valide
                try {
                    // Essayer de lire level comme un entier
                    user.setLevel(rs.getInt("level"));
                } catch (SQLException e) {
                    // Si ça échoue, essayer de lire comme une chaîne et convertir
                    try {
                        String levelStr = rs.getString("level");
                        if (levelStr != null && !levelStr.isEmpty()) {
                            try {
                                // Essayer de convertir la chaîne en entier
                                user.setLevel(Integer.parseInt(levelStr));
                            } catch (NumberFormatException nfe) {
                                // Si la chaîne n'est pas un nombre (ex: 'A'), utiliser une valeur par défaut
                                System.out.println("Le niveau n'est pas un nombre valide: " + levelStr);
                                user.setLevel(0);
                            }
                        } else {
                            user.setLevel(0);
                        }
                    } catch (SQLException e2) {
                        System.out.println("Erreur lors de la lecture du niveau: " + e2.getMessage());
                        user.setLevel(0); // Valeur par défaut
                    }
                }

                // Gérer les intérêts (format JSON)
                try {
                    String interestsJson = rs.getString("interests");
                    if (interestsJson != null && !interestsJson.isEmpty()) {
                        // Supprimer les crochets et les guillemets
                        String cleanJson = interestsJson.replace("[", "").replace("]", "").replace("\"", "");
                        if (!cleanJson.isEmpty()) {
                            // Séparer par virgule
                            String[] interestsArray = cleanJson.split(",");
                            List<String> interestsList = new ArrayList<>();
                            for (String interest : interestsArray) {
                                interestsList.add(interest.trim());
                            }
                            user.setInterests(interestsList);
                        } else {
                            user.setInterests(new ArrayList<>());
                        }
                    } else {
                        user.setInterests(new ArrayList<>());
                    }
                } catch (SQLException e) {
                    System.out.println("Erreur lors de la lecture des intérêts: " + e.getMessage());
                    user.setInterests(new ArrayList<>());
                }
            } else {
                // Gérer la biographie et la photo
                try {
                    user.setBiographie(rs.getString("biographie"));
                } catch (SQLException e) {
                    System.out.println("Erreur lors de la lecture de la biographie: " + e.getMessage());
                    user.setBiographie("");
                }

                try {
                    user.setPhoto(rs.getString("photo"));
                } catch (SQLException e) {
                    System.out.println("Erreur lors de la lecture de la photo: " + e.getMessage());
                    user.setPhoto("");
                }
            }
        } catch (Exception e) {
            System.out.println("Erreur générale lors de la lecture des champs spécifiques: " + e.getMessage());
            // Initialiser avec des valeurs par défaut
            user.setLevel(0);
            user.setInterests(new ArrayList<>());
            user.setBiographie("");
            user.setPhoto("");
        }

        return user;
    }



    // 5. Constructeur complet pour chargement depuis DB
    public User(int id, String username, String email, String password,
                String firstName, String lastName, String phoneNumber,
                String roles, boolean isVerified, LocalDateTime createdAt,
                LocalDateTime lastConnexion, boolean isPhoneVerified,
                int level, List<String> interests,
                String biographie, String photo) {

        // Appel du constructeur de base au lieu de this(...)
        this(); // Appelle le constructeur protégé sans paramètres

        // Initialisation des champs
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.roles = roles;
        this.isVerified = isVerified;
        this.createdAt = createdAt;
        this.lastConnexion = lastConnexion;
        this.isPhoneVerified = isPhoneVerified;
        this.level = level;
        this.interests = interests != null ? interests : new ArrayList<>();
        this.biographie = biographie;
        this.photo = photo;
    }


    // Login Constructor (avec tous les champs)
    public User(int id, String username, String email, String password,
                String firstName, String lastName,
                String photo, String phoneNumber,
                int level, String roles, boolean isVerified,
                LocalDateTime createdAt, LocalDateTime lastConnexion,
                boolean isPhoneVerified, List<String> interests,
                String biographie) {
        this(); // Appel du constructeur de base

        // Initialisation des champs
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.photo = photo;
        this.phoneNumber = phoneNumber;
        this.level = level;
        this.roles = roles;
        this.isVerified = isVerified;
        this.createdAt = createdAt;
        this.lastConnexion = lastConnexion;
        this.isPhoneVerified = isPhoneVerified;
        this.interests = interests;
        this.biographie = biographie;
    }
    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }




    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getRoles() {
        return roles;
    }

    public void setRoles(String roles) {
        this.roles = roles;
    }

    /**
     * Retourne le rôle principal de l'utilisateur (pour compatibilité avec le code existant)
     * @return Le rôle principal de l'utilisateur ("admin", "apprenant", etc.)
     */
    public String getRole() {
        if (roles == null || roles.isEmpty()) {
            return null;
        }

        // Si le format est ROLE_XXX, extraire XXX
        if (roles.contains("ROLE_")) {
            if (roles.contains("ROLE_ADMIN")) {
                return "admin";
            } else if (roles.contains("ROLE_APPRENANT")) {
                return "apprenant";
            } else if (roles.contains("ROLE_INSTRUCTEUR")) {
                return "instructeur";
            }
        }

        // Sinon, retourner le rôle tel quel
        return roles.toLowerCase();
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastConnexion() {
        return lastConnexion;
    }

    public void setLastConnexion(LocalDateTime lastConnexion) {
        this.lastConnexion = lastConnexion;
    }

    public boolean isPhoneVerified() {
        return isPhoneVerified;
    }

    public void setPhoneVerified(boolean phoneVerified) {
        isPhoneVerified = phoneVerified;
    }

    public List<String> getInterests() {
        return interests;
    }

    public void setInterests(List<String> interests) {
        this.interests = interests;
    }

    public String getBiographie() {
        return biographie;
    }

    public void setBiographie(String biographie) {
        this.biographie = biographie;
    }

    public List<Evaluation> getEvaluations() {
        return evaluations;
    }

    public void setEvaluations(List<Evaluation> evaluations) {
        this.evaluations = evaluations;
    }

    public List<Panier> getPaniers() {
        return paniers;
    }

    public void setPaniers(List<Panier> paniers) {
        this.paniers = paniers;
    }

    public List<Quiz> getQuizzes() {
        return quizzes;
    }

    public void setQuizzes(List<Quiz> quizzes) {
        this.quizzes = quizzes;
    }

    public List<Certificat> getCertificats() {
        return certificats;
    }

    public void setCertificats(List<Certificat> certificats) {
        this.certificats = certificats;
    }

    public List<UserLog> getLogs() {
        return logs;
    }

    public void setLogs(List<UserLog> logs) {
        this.logs = logs;
    }

    /**
     * Obtient la clé secrète pour Google Authenticator
     * @return La clé secrète ou null si la 2FA n'est pas activée
     */
    public String getGoogleAuthenticatorSecret() {
        return googleAuthenticatorSecret;
    }

    /**
     * Définit la clé secrète pour Google Authenticatorx
     * @param googleAuthenticatorSecret La clé secrète
     */
    public void setGoogleAuthenticatorSecret(String googleAuthenticatorSecret) {
        this.googleAuthenticatorSecret = googleAuthenticatorSecret;
    }

    /**
     * Vérifie si Google Authenticator est activé pour cet utilisateur
     * @return true si la 2FA est activée, false sinon
     */
    public boolean isGoogleAuthenticatorEnabled() {
        return googleAuthenticatorSecret != null && !googleAuthenticatorSecret.isEmpty();
    }

    /**
     * Obtient le nom d'utilisateur pour Google Authenticator
     * @return Le nom d'utilisateur
     */
    public String getGoogleAuthenticatorUsername() {
        return username;
    }

    /**
     * Obtient le nombre de tentatives de connexion échouées
     * @return Le nombre de tentatives
     */
    public int getLoginAttempts() {
        return loginAttempts;
    }

    /**
     * Définit le nombre de tentatives de connexion échouées
     * @param loginAttempts Le nombre de tentatives
     */
    public void setLoginAttempts(int loginAttempts) {
        this.loginAttempts = loginAttempts;
    }

    /**
     * Vérifie si le compte est verrouillé
     * @return true si le compte est verrouillé, false sinon
     */
    public boolean isLocked() {
        // Si lockedUntil est défini et est dans le futur, le compte est verrouillé
        if (lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now())) {
            return true;
        }
        // Sinon, on retourne la valeur du champ isLocked
        return isLocked;
    }

    /**
     * Définit si le compte est verrouillé
     * @param locked true si le compte est verrouillé, false sinon
     */
    public void setLocked(boolean locked) {
        isLocked = locked;
        // Si le compte n'est plus verrouillé, réinitialiser lockedUntil
        if (!locked) {
            lockedUntil = null;
        }
    }

    /**
     * Obtient la date jusqu'à laquelle le compte est verrouillé
     * @return La date de fin de verrouillage
     */
    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    /**
     * Définit la date jusqu'à laquelle le compte est verrouillé
     * @param lockedUntil La date de fin de verrouillage
     */
    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
        // Si lockedUntil est défini, le compte est verrouillé
        if (lockedUntil != null) {
            isLocked = true;
        }
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", level=" + level +
                ", roles='" + roles + '\'' +
                ", isVerified=" + isVerified +
                ", isPhoneVerified=" + isPhoneVerified +
                ", 2FA enabled=" + isGoogleAuthenticatorEnabled() +
                '}';
    }


}