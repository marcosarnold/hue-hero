package models;

public interface TemplateI {
    /**
     * @return the difficulty of the template
     */
    TemplateDifficulty getDifficulty();

    /**
     * @param x value of coordinate
     * @param y value of coordinate
     * @return the instance of the cell
     */
    models.CellI getCell(int x, int y);

    /**
     * @return the height length of a template
     */
    int getHeight();

    /**
     * @return the width length of a template
     */
    int getWidth();

    /**
     * @return the template id for a template
     */
    int getTemplateID();
}