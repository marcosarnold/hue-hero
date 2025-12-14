package controllers;

import io.github.cdimascio.dotenv.Dotenv;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.util.ArrayList;

// TODO see if this actually works
import models.*;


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

    /**
     * Quick-and-dirty method to create DB tables according to our schema. Used mostly for testing.
     * @param connection A connection to the database to create the tables on.
     * @throws SQLException If something goofy happens with the DB connection.
     */
    public static void createTables(Connection connection) throws SQLException {
        PreparedStatement statement;

        // account table
        statement = connection.prepareStatement("CREATE TABLE account(username varchar(32), primary key(username));");
        statement.executeUpdate();

        // availablecolors table
        statement = connection.prepareStatement("CREATE TABLE availablecolors(tid int(5), colorr int(3), colorg int(3), colorb int(3))");
        statement.executeUpdate();

        // cell table
        statement = connection.prepareStatement("CREATE TABLE cell(tid int(5), colorr int(3), colorg int(3), colorb int(3), number int(3), x int(3), y int(3), primary key(x, y));");
        statement.executeUpdate();

        // settings table
        statement = connection.prepareStatement("CREATE TABLE settings(showstopwatch bool, username varchar(32));");
        statement.executeUpdate();

        // template table
        statement = connection.prepareStatement("CREATE TABLE template(id int(5), height int(3), width int(3), difficulty int(1), primary key(id));");
        statement.executeUpdate();

        // usertemplate table
        statement = connection.prepareStatement(" CREATE TABLE usertemplate(username varchar(32), tid int(5), inprogress bool, stopwatch int(5));");
        statement.executeUpdate();

        // usertemplatecell table
        statement = connection.prepareStatement("CREATE TABLE usertemplatecell(x int(3), y int(3), username varchar(32), tid int(5), isfilled bool);");
        statement.executeUpdate();
    }

    private static class GetCellsReturn {
        public final Cell[][] cells;
        public final ArrayList<Color> colors;

        public GetCellsReturn(Cell[][] cells, ArrayList<Color> colors) {
            this.cells = cells;
            this.colors = colors;
        }
    }

    private static GetCellsReturn getCells(BufferedImage image) {
        ArrayList<Color> colors = new ArrayList<>();
        Cell[][] cells = new Cell[image.getWidth()][image.getHeight()];

        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                int pixelRGB = image.getRGB(x, y);
                int r = (pixelRGB >> 16) & 0xff;
                int g = (pixelRGB >> 8) & 0xff;
                int b = pixelRGB & 0xff;

                Color pixelColor = new Color(r, g, b);

                if (!colors.contains(pixelColor)) {
                    colors.add(pixelColor);
                }

                cells[x][y] = new Cell(colors.indexOf(pixelColor), pixelColor);
            }
        }

        return new GetCellsReturn(cells, colors);
    }

    private static TemplateDifficulty getDifficulty(int totalCells) {
        TemplateDifficulty difficulty;
        if (totalCells <= 100) {
            difficulty = TemplateDifficulty.EASY;
        } else if (totalCells <= 225) {
            difficulty = TemplateDifficulty.MEDIUM;
        } else {
            difficulty = TemplateDifficulty.HARD;
        }

        return difficulty;
    }

    public static TemplateI createTemplate(Connection connection, BufferedImage inputImage) throws SQLException {
        ResultSet ids = connection.prepareStatement(
                "SELECT id " +
                        "FROM template " +
                        "ORDER BY id;"
        ).executeQuery();

        // instanceOf(ResultSet).last() requires that the ResultSet not be ResultSet.TYPE_FORWARD_ONLY for some reason
        while (ids.next()) {
            continue;
        }
        int id = ids.getInt("id") + 1;

        GetCellsReturn getCellsReturn = getCells(inputImage);
        Cell[][] cells = getCellsReturn.cells;
        ArrayList<Color> colors = getCellsReturn.colors;

        int totalCells = inputImage.getWidth() * inputImage.getHeight();
        TemplateDifficulty difficulty = getDifficulty(totalCells);

        TemplateI template = new Template(id, difficulty, cells);

        addTemplateToDatabase(connection, template);

        return template;
    }

    public static void addTemplateToDatabase(Connection connection, TemplateI template) throws SQLException {
        PreparedStatement addTemplate = connection.prepareStatement(
                "INSERT INTO template(id, width, height, difficulty) " +
                        "VALUES(?, ?, ?, ?);"
        );
        addTemplate.setInt(1, template.getTemplateID());
        addTemplate.setInt(2, template.getHeight());
        addTemplate.setInt(3, template.getWidth());
        addTemplate.setInt(4, template.getDifficulty().getDBValue());
        addTemplate.executeUpdate();

        PreparedStatement addCell = connection.prepareStatement(
                "INSERT INTO cell(tid, colorr, colorg, colorb, number, x, y) " +
                        "VALUES(?, ?, ?, ?, ?, ?, ?)"
        );

        for (int x = 0; x < template.getWidth(); x++) {
            for (int y = 0; y < template.getHeight(); y++) {
                CellI cell = template.getCell(x, y);
                addCell.setInt(1, template.getTemplateID());
                addCell.setInt(2, cell.getColor().getRed());
                addCell.setInt(3, cell.getColor().getGreen());
                addCell.setInt(4, cell.getColor().getBlue());
                addCell.setInt(5, cell.getNumber());
                addCell.setInt(6, x);
                addCell.setInt(7, y);

                addCell.executeUpdate();
            }
        }
    }
}
