import models.Cell;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.awt.*;

class CellTest {

    @Test
    void fill() {
        Assertions.assertDoesNotThrow(() -> {
            Color red = new Color(255, 0, 0);
            Cell cell = new Cell(0, red);
            cell.fill();
        });
    }

    @Test
    void getColor() {
        Color red = new Color(255, 0, 0);
        Cell redCell = new Cell(1, red);

        Color cyan = new Color(0, 255, 255);
        Cell cyanCell = new Cell(2, cyan);

        Color purple = new Color(255, 0, 255);
        Cell purpleCell = new Cell(3, purple);

        Assertions.assertEquals(redCell.getColor(), red);
        Assertions.assertEquals(cyanCell.getColor(), cyan);
        Assertions.assertNotEquals(purpleCell.getColor(), red);
    }

    @Test
    void getNumber() {
        Color red = new Color(255, 0, 0);
        Cell redCell = new Cell(1, red);

        Color cyan = new Color(0, 255, 255);
        Cell cyanCell = new Cell(2, cyan);

        Color purple = new Color(255, 0, 255);
        Cell purpleCell = new Cell(3, purple);

        Assertions.assertEquals(1, redCell.getNumber());
        Assertions.assertEquals(2, cyanCell.getNumber());
        Assertions.assertNotEquals(4, purpleCell.getNumber());
    }

    @Test
    void isFilled() {
        Color red = new Color(255, 0, 0);
        Cell redCell = new Cell(1, red);
        redCell.fill();

        Color cyan = new Color(0, 255, 255);
        Cell cyanCell = new Cell(2, cyan);
        cyanCell.fill();

        Color purple = new Color(255, 0, 255);
        Cell purpleCell = new Cell(3, purple);

        Assertions.assertTrue(redCell.isFilled());
        Assertions.assertTrue(redCell.isFilled());
        Assertions.assertFalse(purpleCell.isFilled());
    }
}