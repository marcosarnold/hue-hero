package controllers;

import models.AccountI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

// TODO javadoc & tests

public class LeaderboardController implements LeaderboardControllerI {
    private final Connection connection;
    private final PreparedStatement getTemplateProgresses;
    private final PreparedStatement getNumUsersWithProgress;

    public LeaderboardController(Connection connection) throws SQLException {
        this.connection = connection;

        getTemplateProgresses = connection.prepareStatement(
                "SELECT username,height,width,inprogress,stopwatch " +
                        "FROM usertemplate JOIN template " +
                        "ON tid = id;"
        );
        getNumUsersWithProgress = connection.prepareStatement(
                "SELECT COUNT(DISTINCT username) " +
                        "FROM usertemplate JOIN template " +
                        "ON id = tid AND inprogress = 1;"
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
        ResultSet result = getTemplateProgresses.executeQuery();
        AccountI[] leaderboard = new AccountI[getNumUsersWithProgress.executeQuery().getInt(1)];
        int currentLeaderboardEntries = 0;

        while (result.next()) {
            if (!result.getBoolean("inprogress")) {
                int scoreForthisTemplate = (result.getInt("height") * 100) + (result.getInt("width") * 100);
                boolean isAlreadyInLeaderboard = false;

                for (int i = 0; i < currentLeaderboardEntries; i++) {
                    if (leaderboard[i].getUsername().equals(result.getString("username"))) {
                        leaderboard[i].setScore(leaderboard[i].getScore() + scoreForthisTemplate);
                        isAlreadyInLeaderboard = true;
                    }
                }

                if (!isAlreadyInLeaderboard) {
                    currentLeaderboardEntries++;
                    // TODO create actual Account here
                    leaderboard[currentLeaderboardEntries] = null;
                }
            }
        }

        Arrays.sort(leaderboard);

        return leaderboard;
    }
}
