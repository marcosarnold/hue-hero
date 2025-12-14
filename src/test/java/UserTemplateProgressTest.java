import models.Cell;
import models.Template;
import models.TemplateDifficulty;
import models.UserTemplateProgress;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.awt.*;

class UserTemplateProgressTest {

    @Test
    void getStatus() {
        Cell[][] cells = new Cell[5][5];
        Color red = new Color(255, 0, 0);
        Color cyan = new Color(0, 255, 255);
        Color purple = new Color(255, 0, 255);
        Cell redCell = new Cell(1, red);
        Cell cyanCell = new Cell(2, cyan);
        Cell purpleCell = new Cell(3, purple);
        Cell[][] cells2 = {
                {redCell, cyanCell, purpleCell},
                {cyanCell, redCell, redCell},
                {purpleCell, redCell, cyanCell},
                {cyanCell, purpleCell, purpleCell}
        };
        for(int i = 0; i < 4; i++) {
            for(int j = 0; j < 3; j++) {
                cells2[i][j].fill();
            }
        }

        int count = 0;
        for(int i = 0; i < 4; i++) {
            for(int j = 0; j < 3; j++) {
                if (cells2[i][j].isFilled() && cells2[i][j] != null) {
                    count++;
                }
            }
        }
        Template template = new Template("0", TemplateDifficulty.EASY, cells2);
        UserTemplateProgress progress = new UserTemplateProgress(template);
        if (count == 12) {
            progress.setStatus(true);
        }

        Assertions.assertTrue(progress.getStatus());

        cells2 = new Cell[][]{
                {redCell, cyanCell, null},
                {null, redCell, redCell},
                {purpleCell, redCell, cyanCell},
                {cyanCell, null, purpleCell}
        };
        template = new Template("0", TemplateDifficulty.EASY, cells2);
        progress = new UserTemplateProgress(template);
        Assertions.assertFalse(progress.getStatus());
        cells2[1][1] = null;
        template = new Template("0", TemplateDifficulty.EASY, cells2);
        progress = new UserTemplateProgress(template);
        Assertions.assertFalse(progress.getStatus());
    }

    @Test
    void setStatus() {
        Cell[][] cells = new Cell[5][5];
        Template template = new Template("0", TemplateDifficulty.EASY, cells);
        UserTemplateProgress progress = new UserTemplateProgress(template);
        Assertions.assertDoesNotThrow(() -> {
            progress.setStatus(true);
        });
        Assertions.assertDoesNotThrow(() -> {
            progress.setStatus(false);
        });
        Assertions.assertDoesNotThrow(() -> {
            progress.setStatus(false);
        });
    }
}