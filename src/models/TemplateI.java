public interface TemplateI {
    /**
     * @param none
     * @return the difficulty of the template
     */
    public static TemplateDifficulty getDifficulty();

    /**
     * @param x value of coordinate
     * @param y value of coordinate
     * @return the instance of the cell
     */
    public static Cell getCell(int x, int y);

    /**
     * @param none
     * @return the height length of a template
     */
    public static int getHeight();

    /**
     * @param none
     * @return the width length of a template
     */
    public static int getWidth();
}