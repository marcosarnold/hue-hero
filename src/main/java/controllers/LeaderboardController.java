package controllers;

import models.Account;
import models.AccountI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class LeaderboardController implements LeaderboardControllerI {
    private final PreparedStatement getTemplateProgresses;
    private final PreparedStatement getNumUsersWithProgress;

    public LeaderboardController(Connection connection) throws SQLException {
        getTemplateProgresses = connection.prepareStatement(
                "SELECT username, height, width, inprogress, stopwatch " +
                        "FROM usertemplate JOIN template " +
                        "ON tname = name;"
        );
        getNumUsersWithProgress = connection.prepareStatement(
                "SELECT COUNT(DISTINCT username) " +
                        "FROM usertemplate JOIN template " +
                        "ON name = tname AND inprogress = 0;"
        );
    }

    /**
     * Gets the leaderboard of players as of now.
     *
     * @return The current leaderboard as a list of accounts. The first element in the list is the #1 player on the
     * leaderboard, the second element is the #2 player, and so on.
     */
    @Override
    public AccountI[] getCurrentLeaderboard() throws SQLException {
        ResultSet numResult = getNumUsersWithProgress.executeQuery();
        numResult.next();
        int numUsers = numResult.getInt(1);

        ResultSet result = getTemplateProgresses.executeQuery();
        AccountI[] leaderboard = new AccountI[numUsers];
        int currentLeaderboardEntries = 0;

        while (result.next()) {
            if (!result.getBoolean("inprogress")) {
                int scoreForthisTemplate = (result.getInt("height") * 100) + (result.getInt("width") * 100);
                boolean isAlreadyInLeaderboard = false;

                for (int i = 0; i < currentLeaderboardEntries; i++) {
                    if (leaderboard[i].getUsername().equals(result.getString("username"))) {
                        leaderboard[i].setScore(leaderboard[i].getScore() + scoreForthisTemplate);
                        isAlreadyInLeaderboard = true;
                        break;
                    }
                }

                if (!isAlreadyInLeaderboard) {
                    leaderboard[currentLeaderboardEntries] = new Account(result.getString("username"));
                    leaderboard[currentLeaderboardEntries].setScore(scoreForthisTemplate);  // FIX: Set score BEFORE incrementing
                    currentLeaderboardEntries++;  // FIX: Increment AFTER setting score
                }
            }
        }
        Arrays.sort(leaderboard);
        return leaderboard;
    }
}