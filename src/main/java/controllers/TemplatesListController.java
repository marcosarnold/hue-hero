package controllers;

import models.*;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * The template list controller. Acts as an interface between the template list menu on the frontend and the template
 * data on the backend.
 */
public class TemplatesListController implements TemplatesListControllerI {
    private final PreparedStatement getAllTemplateIDsAndDifficulties;
    private final PreparedStatement getCells;

    /**
     * Creates a new TemplatesListController.
     * @param connection The connection to the database.
     * @throws SQLException If something goes wrong with the connection to the database. This method creates some
     *                      prepared statements that other methods will use later, so that's why it uses the database.
     */
    public TemplatesListController(Connection connection) throws SQLException {
        this.getAllTemplateIDsAndDifficulties = connection.prepareStatement(
                "SELECT * " +
                        "FROM template;"
        );

        this.getCells = connection.prepareStatement(
                "SELECT colorr,colorb,colorg,number,x,y " +
                        "FROM cell " +
                        "WHERE tname=?;"
        );
    }

    private Cell[][] getCells(String templateName, int templateWidth, int templateHeight) throws SQLException {
        Cell[][] cells = new Cell[templateWidth][templateHeight];
        this.getCells.setString(1, templateName);
        ResultSet result = getCells.executeQuery();

        while (result.next()) {
            Color color = new Color(
                    result.getInt("colorr"),
                    result.getInt("colorg"),
                    result.getInt("colorb")
            );
            cells[result.getInt("y")][result.getInt("x")] = new Cell(result.getInt("number"), color);
        }

        return cells;
    }

    /**
     * Gets all of the templates available.
     *
     * @return A list of all available templates.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    @Override
    public TemplateI[] getTemplates() throws SQLException {
        ArrayList<TemplateI> templates = new ArrayList<>();

        ResultSet templatesSQL = getAllTemplateIDsAndDifficulties.executeQuery();

        while (templatesSQL.next()) {
            TemplateDifficulty difficulty;
            switch (templatesSQL.getInt("difficulty")) {
                case 1: difficulty = TemplateDifficulty.EASY; break;
                case 2: difficulty = TemplateDifficulty.MEDIUM; break;
                case 3: difficulty = TemplateDifficulty.HARD; break;
                default: {
                    throw new SQLException(
                            "Table template column difficulty has a value out of range. There is bad data in your database."
                    );
                }
            }

            String name = templatesSQL.getString("name");

            Cell[][] cells = getCells(name, templatesSQL.getInt("width"), templatesSQL.getInt("height"));

            templates.add(new Template(name, difficulty, cells));
        }

        TemplateI[] ret = new TemplateI[0];
        return templates.toArray(ret);
    }
}
