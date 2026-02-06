package tn.esprit.test;

import tn.esprit.utils.MyDataBase;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main entry point for the application.
 * This class is designed to work around the JavaFX module system limitations.
 */
public class Main {
    public static void main(String[] args) {
        // First, test the database connection
        try (Connection conn = MyDataBase.getInstance().getCnx()) {
            System.out.println("Database connection successful!");

            // Now launch the JavaFX application
            System.out.println("Launching JavaFX application...");
            QuizTest.main(args);

        } catch (SQLException e) {
            System.err.println("Failed to connect to the database: " + e.getMessage());
            // Even if database connection fails, try to launch the application
            System.out.println("Attempting to launch JavaFX application despite database error...");
            QuizTest.main(args);
        }
    }
}