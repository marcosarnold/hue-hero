package controllers;

import models.AccountI;

import java.sql.SQLException;

/**
 * The leaderboard controller. Acts as the interface between the leaderboard view on the frontend and the relevant user
 * data on the backend.
 */
public interface LeaderboardControllerI {
    /**
     * Gets the leaderboard of players as of now.
     * @return The current leaderboard as a list of accounts. The first element in the list is the #1 player on the
     * leaderboard, the second element is the #2 player, and so on.
     * @throws SQLException If there's an error in the database connection.
     */
    AccountI[] getCurrentLeaderboard() throws SQLException;
}
