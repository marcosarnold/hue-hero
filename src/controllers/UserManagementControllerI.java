package controllers;

import models.AccountI;

/**
 * The user management controller. Acts as an interface between the account registration and sign-in menu on the
 * frontend and the user data on the backend.
 */
public interface UserManagementControllerI {
    /**
     * Creates an account.
     * @param name The username for the account to be created.
     */
    void createAccount(String name);

    /**
     * Deletes an account.
     * @param name The username of the account to be deleted.
     */
    void deleteAccount(String name);

    /**
     * Gets an account from the database.
     * @param name The username of the account to get.
     * @return The retrieved account.
     */
    AccountI getAccount(String name);
}
