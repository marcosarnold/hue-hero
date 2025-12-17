package controllers;

import models.AccountI;

import java.sql.SQLException;

/**
 * The user management controller. Acts as an interface between the account registration and sign-in menu on the
 * frontend and the user data on the backend.
 */
public interface UserManagementControllerI {
    /**
     * Gets an account from the database. If the account does not exist, it will be created.
     * @param name The username of the account to get.
     * @return The retrieved account.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    AccountI getAccount(String name) throws SQLException;
}
