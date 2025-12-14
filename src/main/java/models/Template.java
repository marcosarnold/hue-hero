package models;

public class Template implements TemplateI {
    private final Cell[][] cells;
    private final TemplateDifficulty difficulty;
    private String name;

    /**
     * @param name The name of this template
     * @param difficulty - the difficulty assigned to a certain template
     * @param cells - the 2d array of cells representing the template
     */
    public Template(String name, TemplateDifficulty difficulty, Cell[][] cells) {
        this.name = name;
        this.difficulty = difficulty;
        this.cells = cells;
    }

    /**
     * @return the difficulty assigned to a certain template
     */
    public TemplateDifficulty getDifficulty() {
        return difficulty;
    }

    /**
     * @param row the y position of the cell based off standard 2d array ordering
     * @param col the x position of the cell based off standard 2d array ordering
     * @return the cell's instance
     */
    public CellI getCell(int row, int col) {
        return cells[row][col];
    }

    /**
     * @return the height of the cells array
     */
    public int getHeight() {
        return cells.length;
    }

    /**
     * @return the width of the cells array
     */
    public int getWidth() {
        return cells.length > 0 ? cells[0].length : 0;
    }

    public String getName() {
        return this.name;
    }
}