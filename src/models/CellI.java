public interface CellI {
    /**
     * @param none
     * @return none
     */
    public static void fill();

    /**
     * @param none
     * @return the color currently set
     */
    public static Color getColor();

    /**
     * @param none
     * @return number of a square to be colored
     */
    public static int getNumber();

    /**
     * @param number of the cell
     * @param color of the cell
     * @return whether the square has been filled or not
     */
    public static bool getFill(int number, Color color);
}