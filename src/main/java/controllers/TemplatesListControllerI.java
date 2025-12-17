package controllers;

import models.TemplateI;

import java.sql.SQLException;

/**
 * The template list controller. Acts as an interface between the template list menu on the frontend and the template
 * data on the backend.
 */
public interface TemplatesListControllerI {
    /**
     * Gets all of the templates available.
     * @return A list of all available templates.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    TemplateI[] getTemplates() throws SQLException;
}
