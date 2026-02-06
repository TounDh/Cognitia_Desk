package tn.esprit.interfaces;



import tn.esprit.exceptions.UserAlreadyExistsException;
import tn.esprit.exceptions.UserNotFoundException;
import tn.esprit.models.User;

import java.sql.SQLException;
import java.util.List;

public interface IUser {
    // CREATE
    User registerApprenant(User user) throws UserAlreadyExistsException, SQLException;
    User addInstructeur(User user) throws UserAlreadyExistsException, SQLException;

    // READ
    User getUserById(int id) throws UserNotFoundException, SQLException;
    User getUserByEmail(String email) throws UserNotFoundException, SQLException;
    List<User> getAllUsers() throws SQLException;
    List<User> getUsersByRole(String role) throws SQLException;

    // UPDATE
    User updateUser(User user) throws UserNotFoundException, SQLException;
    void updatePassword(int userId, String newPassword) throws UserNotFoundException, SQLException;

    // DELETE
    void deleteUser(int id) throws UserNotFoundException, SQLException;

    // AUTHENTIFICATION
    User login(String email, String password) throws UserNotFoundException, SQLException;
}