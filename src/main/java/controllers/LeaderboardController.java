package controllers;

import models.Account;
import models.AccountI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

// TODO javadoc & tests

/**
 * The leaderboard controller. Acts as the interface between the leaderboard view on the frontend and the relevant user
 * data on the backend.
 */
public class LeaderboardController implements LeaderboardControllerI {
    private final PreparedStatement getTemplateProgresses;
    private final PreparedStatement getNumUsersWithFinishedTemplates;

    /**
     * Creates a new LeaderboardController.
     * @param connection The connection to the database.
     * @throws SQLException If something goes wrong with the connection to the database. This method prepares some
     *                      statements eventually used by other methods, so that's why it interacts with the database.
     */
    public LeaderboardController(Connection connection) throws SQLException {

        getTemplateProgresses = connection.prepareStatement(
                "SELECT username,height,width,inprogress,stopwatch,usedautofill " +
                        "FROM usertemplate JOIN template " +
                        "ON tname = name;"
        );
        getNumUsersWithFinishedTemplates = connection.prepareStatement(
                "SELECT COUNT(DISTINCT username) " +
                        "FROM usertemplate JOIN template " +
                        "ON name = tname AND inprogress = 0;"
        );
    }

    private int getScoreForTemplate(ResultSet result) throws SQLException {
        if (result.getBoolean("usedautofill")) {
            return 0;
        }
        int scoreForThisTemplate = (result.getInt("height") * result.getInt("width")) * 679;
        if (result.getInt("stopwatch") != 0) {
            scoreForThisTemplate /= (result.getInt("stopwatch") / 10);
        }
        return scoreForThisTemplate;
    }

    /**
     * Gets the leaderboard of players as of now.
     *
     * @return The current leaderboard as a list of accounts. The first element in the list is the #1 player on the
     * leaderboard, the second element is the #2 player, and so on.
     * @throws SQLException If there's an error in the database connection.
     */
    @Override
    public AccountI[] getCurrentLeaderboard() throws SQLException {
        ResultSet result = getTemplateProgresses.executeQuery();
        ResultSet numUsersWithFinishedTemplates = getNumUsersWithFinishedTemplates.executeQuery();
        numUsersWithFinishedTemplates.next();
        AccountI[] leaderboard = new AccountI[numUsersWithFinishedTemplates.getInt(1)];
        int currentLeaderboardEntries = 0;

        while (result.next()) {
            if (!result.getBoolean("inprogress")) {
                int scoreForThisTemplate = getScoreForTemplate(result);
                boolean isAlreadyInLeaderboard = false;

                for (int i = 0; i < currentLeaderboardEntries; i++) {
                    if (leaderboard[i].getUsername().equals(result.getString("username"))) {
                        leaderboard[i].setScore(leaderboard[i].getScore() + scoreForThisTemplate);
                        isAlreadyInLeaderboard = true;
                    }
                }

                if (!isAlreadyInLeaderboard) {
                    leaderboard[currentLeaderboardEntries] = new Account(result.getString("username"));
                    leaderboard[currentLeaderboardEntries].setScore(scoreForThisTemplate);
                    currentLeaderboardEntries++;
                }
            }
        }

        Arrays.sort(leaderboard);
        return leaderboard;
    }
}
