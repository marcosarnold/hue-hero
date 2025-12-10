package main.java.models;
import models.TemplateDifficulty;

import java.time.Duration;
import java.time.Instant;

public class Template {
    private final Cell[][] cells;
    private final TemplateDifficulty difficulty;
    private Instant startTime;
    private long millisSpent;

    /**
     * @param difficulty - the difficulty assigned to a certain template
     * @param cells - the 2d array of cells representing the template
     */
    public Template(TemplateDifficulty difficulty, Cell[][] cells) {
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
    public Cell getCell(int row, int col) {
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

    /**
     * starts the stopwatch, use this as a start/resume
     */
    public void startStopwatch() {
        startTime = Instant.now();
    }

    /**
     * pauses the stopwatch, must be called before getSecondsSpent()
     */
    public void stopStopwatch() {
        Instant endTime = Instant.now();
        millisSpent += Duration.between(startTime, endTime).toMillis();
    }

    /**
     * @return seconds elapsed since started and stopped
     */
    public double getSecondsSpent() {
        return (double) millisSpent / 1000;
    }
}