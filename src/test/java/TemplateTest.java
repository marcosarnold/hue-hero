package test;

import models.Cell;
import models.Template;
import models.TemplateDifficulty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.awt.*;

class TemplateTest {

    @Test
    void getDifficulty() {
        Cell[][] cells = new Cell[5][5];
        Template template = new Template("0", TemplateDifficulty.EASY, cells);
        Template template2 = new Template("0", TemplateDifficulty.MEDIUM, cells);
        Template template3 = new Template("0", TemplateDifficulty.HARD, cells);

        Assertions.assertEquals(TemplateDifficulty.EASY, template.getDifficulty());
        Assertions.assertEquals(TemplateDifficulty.MEDIUM, template2.getDifficulty());
        Assertions.assertEquals(TemplateDifficulty.HARD, template3.getDifficulty());
        Assertions.assertNotEquals(TemplateDifficulty.HARD, template.getDifficulty());
    }

    @Test
    void getCell() {
        Color red = new Color(255, 0, 0);
        Color cyan = new Color(0, 255, 255);
        Color purple = new Color(255, 0, 255);

        Cell redCell = new Cell(1, red);
        Cell cyanCell = new Cell(2, cyan);
        Cell purpleCell = new Cell(3, purple);

        Cell[][] cells = {
                {redCell, cyanCell, purpleCell},
                {cyanCell, redCell, redCell},
                {purpleCell, redCell, cyanCell},
                {cyanCell, purpleCell, purpleCell}
        };

        Template template = new Template("0", TemplateDifficulty.EASY, cells);
        Cell[][] cells2 = new Cell[500][500];
        cells2[67][69] = redCell;
        cells2[69][67] = cyanCell;

        Template template2 = new Template("0", TemplateDifficulty.EASY, cells2);
        Assertions.assertEquals(template.getCell(3, 2), purpleCell);
        Assertions.assertEquals(template.getCell(0, 0), redCell);
        Assertions.assertEquals(template.getCell(2, 0), purpleCell);
        Assertions.assertEquals(template2.getCell(67, 69), redCell);
        Assertions.assertEquals(template2.getCell(69, 67), cyanCell);
    }

    @Test
    void getHeight() {
        Cell[][] cells = new Cell[12][5];
        Template template = new Template("0", TemplateDifficulty.EASY, cells);
        Color red = new Color(255, 0, 0);

        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 5; j++) {
                cells[i][j] = new Cell(j, red);
            }
        }

        Cell[][] cells2 = new Cell[500][500];
        Template template2 = new Template("0", TemplateDifficulty.EASY, cells2);
        for (int i = 0; i < 500; i++) {
            for (int j = 0; j < 500; j++) {
                cells2[i][j] = new Cell(j, red);
            }
        }

        Cell[][] cells3 = new Cell[0][0];
        Template template3 = new Template("0", TemplateDifficulty.EASY, cells3);
        for (int i = 0; i < 0; i++) {
            for (int j = 0; j < 0; j++) {
                cells3[i][j] = new Cell(j, red);
            }
        }

        Assertions.assertEquals(12, template.getHeight());
        Assertions.assertEquals(500, template2.getHeight());
        Assertions.assertEquals(0, template3.getHeight());
    }

    @Test
    void getWidth() {
        Cell[][] cells = new Cell[5][123];
        Template template = new Template("0", TemplateDifficulty.EASY, cells);
        Color red = new Color(255, 0, 0);

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 123; j++) {
                cells[i][j] = new Cell(j, red);
            }
        }

        Cell[][] cells2 = new Cell[0][123];
        Template template2 = new Template("0", TemplateDifficulty.EASY, cells2);
        for (int i = 0; i < 0; i++) {
            for (int j = 5; j < 5; j++) {
                cells2[i][j] = new Cell(j, red);
            }
        }

        Cell[][] cells3 = new Cell[0][0];
        Template template3 = new Template("0", TemplateDifficulty.EASY, cells3);
        for (int i = 0; i < 0; i++) {
            for (int j = 0; j < 0; j++) {
                cells3[i][j] = new Cell(j, red);
            }
        }

        Assertions.assertEquals(123, template.getWidth());
        Assertions.assertEquals(0, template2.getWidth());
        Assertions.assertEquals(0, template3.getWidth());
    }
}