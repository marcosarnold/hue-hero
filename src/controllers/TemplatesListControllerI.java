package controllers;

import models.TemplateI;

/**
 * The template list controller. Acts as an interface between the template list menu on the frontend and the template
 * data on the backend.
 */
public interface TemplatesListControllerI {
    /**
     * Gets all of the templates available.
     * @return A list of all available templates.
     */
    TemplateI[] getTemplates();
}
