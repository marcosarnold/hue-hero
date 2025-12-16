package controllers;

import models.Account;
import models.AccountI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * The user management controller. Acts as an interface between the account registration and sign-in menu on the
 * frontend and the user data on the backend.
 */
public class UserManagementController implements UserManagementControllerI {
    private final PreparedStatement getAccount;
    private final PreparedStatement insertAccount;

    /**
     * Creates a new UserManagementController
     * @param connection The connection to the database.
     * @throws SQLException If something goes wrong with the connection to the database. This method prepares some
     *                      statements that other methods use, so that's why it interacts with the database.
     */
    public UserManagementController(Connection connection) throws SQLException {
        this.getAccount = connection.prepareStatement(
                "SELECT username " +
                        "FROM account " +
                        "WHERE username=?"
        );
        this.insertAccount = connection.prepareStatement(
                "INSERT INTO account(username) " +
                        "VALUES(?);"
        );
    }

    /**
     * Gets an account from the database. If the account does not exist, it will be created.
     *
     * @param name The username of the account to get.
     * @return The retrieved account.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    @Override
    public AccountI getAccount(String name) throws SQLException {
        // we honestly don't really need the account table in the DB, but it seems like good futureproofing - if we ever
        // did want to store information associated one-to-one or one-to-many (as opposed to many-to-one) with the
        // account, we could without modifying the entire database schema.
        this.getAccount.setString(1, name);
        ResultSet getAccountResult = getAccount.executeQuery();
        getAccountResult.next();
        try {
            getAccountResult.getString("username");
        } catch (SQLException e) {
            if (e.getMessage().equals("Illegal operation on empty result set.")) {
                this.insertAccount.setString(1, name);
                this.insertAccount.executeUpdate();
            } else {
                throw e;
            }
        }

        return new Account(name);
    }
}
