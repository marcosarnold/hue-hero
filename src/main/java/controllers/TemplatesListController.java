package controllers;

import models.CellI;
import models.TemplateDifficulty;
import models.TemplateI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class TemplatesListController implements TemplatesListControllerI {
    private PreparedStatement getAllTemplateIDsAndDifficulties;
    private PreparedStatement getCells;

    public TemplatesListController(Connection connection) throws SQLException {
        this.getAllTemplateIDsAndDifficulties = connection.prepareStatement(
                "SELECT * " +
                        "FROM template;"
        );

        this.getCells = connection.prepareStatement(
                "SELECT colorr,colorb,colorg,number,x,y " +
                        "FROM cell " +
                        "WHERE tid=?;"
        );
    }

    private CellI[][] getCells(int templateID, int templateWidth, int templateHeight) throws SQLException {
        CellI[][] cells = new CellI[templateWidth][templateHeight];
        this.getCells.setInt(1, templateID);
        ResultSet result = getCells.executeQuery();

        while (result.next()) {
            // TODO instantiation
            cells[result.getInt("x")][result.getInt("y")] = null;
        }

        return cells;
    }

    /**
     * Gets all of the templates available.
     *
     * @return A list of all available templates.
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

            int id = templatesSQL.getInt("id");

            CellI[][] cells = getCells(id, templatesSQL.getInt("width"), templatesSQL.getInt("height"));

            // TODO actual instantiation
            templates.add(
                    null
            );
        }

        TemplateI[] ret = new TemplateI[0];
        return templates.toArray(ret);
    }
}
