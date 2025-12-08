package controllers;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// TODO see if this actually works
import com.mysql.cj.jdbc.Driver;


public class ConnectionFactory {
    // Make sure this class can't be instantiated on accident
    private ConnectionFactory() throws InstantiationException {
        throw new InstantiationException("This class is a static class. Do not instantiate it.");
    }

    /**
     * Get a connection to the database, based off the URL defined in the .env file or environment variables.
     * @return A connection to the database.
     * @throws SQLException If there's an error connecting to the database.
     * @throws IllegalStateException If a configuration option is missing from the environment.
     */
    public static Connection getConnection() throws SQLException, IllegalStateException {
        Dotenv dotenv = Dotenv.configure()
                              // This may seem spooky, but it prevents Dotenv from throwing an error if there is no .env
                              // file, which is desirable if we want to use environment vars instead of the .env file
                              .ignoreIfMissing()
                              .load();

        String dbName = dotenv.get("DATABASE_NAME");
        String dbHost = dotenv.get("DATABASE_HOST");
        String dbPort = dotenv.get("DATABASE_PORT");
        String dbUser = dotenv.get("DATABASE_USER");
        String dbPassword = dotenv.get("DATABASE_PASSWORD");

        if (dbName == null) {
            throw new IllegalStateException(
                    "Database name not configured. Please specify DATABASE_NAME in environment variables or .env file.");
        }
        if (dbHost == null) {
            throw new IllegalStateException(
                    "Database host not configured. Please specify DATABASE_HOST in environment variables or .env file.");
        }
        if (dbPort == null) {
            throw new IllegalStateException(
                    "Database port not configured. Please specify DATABASE_PORT in environment variables or .env file.");
        }
        if (dbUser == null) {
            throw new IllegalStateException(
                    "Database user not configured. Please specify DATABASE_USER in environment variables or .env file.");
        }
        if (dbPassword == null) {
            throw new IllegalStateException(
                    "Database password not configured. Please specify DATABASE_PASSWORD in environment variables or .env file.");
        }

        Connection connection = DriverManager.getConnection(
                "jdbc:mysql://" + dbHost
                        + ":" + dbPort
                        + "/" + dbName
                        + "?user=" + dbUser
                        + "&password=" + dbPassword);

        if (connection == null) {
            throw new SQLException(
                    "Something strange has happened and we didn't get a connection back, but the call to get the connection didn't throw an exception");
        }
        return connection;
    }
}
