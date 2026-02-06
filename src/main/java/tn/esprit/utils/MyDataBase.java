package tn.esprit.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyDataBase {

    private static MyDataBase instance;
    private final String URL = "jdbc:mysql://127.0.0.1:3306/piapp?useUnicode=true&characterEncoding=UTF-8";
    private final String USERNAME = "root";
    private final String PASSWORD = "";
    private Connection cnx;

    private MyDataBase() {
        try {
            cnx = DriverManager.getConnection(URL,USERNAME,PASSWORD);
            System.out.println("Connected with UTF-8 encoding .....");

            // Vérifier l'encodage de la connexion
            try (java.sql.Statement stmt = cnx.createStatement();
                 java.sql.ResultSet rs = stmt.executeQuery("SHOW VARIABLES LIKE 'character_set%'")) {
                System.out.println("Encodage de la base de données :");
                while (rs.next()) {
                    System.out.println(rs.getString(1) + " = " + rs.getString(2));
                }
            } catch (SQLException e) {
                System.out.println("Erreur lors de la vérification de l'encodage : " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static MyDataBase getInstance() {
        if (instance == null)
            instance = new MyDataBase();

        return instance;

    }

    public Connection getCnx() {
        try {
            if (cnx == null || cnx.isClosed()) {
                cnx = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            }
        } catch (SQLException e) {
            System.err.println("Erreur de reconnexion: " + e.getMessage());
        }
        return cnx;
    }

    public void closeConnection() {
        try {
            if (this.cnx != null && !this.cnx.isClosed()) {
                this.cnx.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
