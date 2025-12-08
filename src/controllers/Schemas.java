package controllers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// TODO see if this actually works
import com.mysql.cj.jdbc.Driver;

public class Schemas {
    // Make sure this class can't be instantiated on accident
    private Schemas() throws InstantiationException {
        throw new InstantiationException("This class is a static class. Do not instantiate it.");
    }

    /**
     * Get a connection to the database, based off the URL defined in the .env file or environment variables.
     * @return A connection to the database.
     * @throws SQLException If there's an error connecting to the database.
     */
    public static Connection getConnection() throws SQLException {
        // TODO dotenv stuff here
        Connection connection = DriverManager.getConnection("");
        if (connection == null) {
            throw new SQLException(
                    "Something strange has happened and we didn't get a connection back, but the call to get the connection didn't throw an exception");
        }
        return connection;
    }
}
