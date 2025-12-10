package test;

import models.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.awt.*;

class AccountTest {

    @Test
    void addTemplate() {
        Assertions.assertDoesNotThrow(() -> {
            Cell[][] cells = new Cell[5][5];
            Template template = new Template(TemplateDifficulty.EASY, cells);

            Account account = new Account("jg");
            account.addTemplate(1, (TemplateI) template);
            account.addTemplate(1, (TemplateI) template);
        });
    }

    @Test
    void setSettings() {
        Assertions.assertDoesNotThrow(() -> {
            Settings settings = new Settings(true);
            Assertions.assertTrue(settings.getStopwatchIsEnabled());

            settings = new Settings(false);
            Assertions.assertFalse(settings.getStopwatchIsEnabled());
        });
    }

    @Test
    void updateTemplateProgress() {
        Account account = new Account("jg");
        Cell[][] cells = new Cell[5][5];
        Template template = new Template(TemplateDifficulty.EASY, cells);
        UserTemplateProgress progress = new UserTemplateProgress(template);
        account.updateTemplateProgress(1, progress);

        Assertions.assertFalse(progress.getStatus());
        cells = new Cell[999][999];
        for(int i = 0; i < 999; i++) {
            for(int j = 0; j < 999; j++) {
                Color color = new Color(0, 0, 0);
                cells[i][j] = new Cell(0, color);
            }
        }

        int count = 0;
        for(int i = 0; i < 999; i++) {
            for(int j = 0; j < 999; j++) {
                if (cells[i][j] != null) {
                    count++;
                }
            }
        }

        if(count == 999*999) {
            progress.setStatus(true);
        }
        account.updateTemplateProgress(1, progress);
        Assertions.assertTrue(progress.getStatus());
        cells[6][7] = null;
        progress = new UserTemplateProgress(template);
        account.updateTemplateProgress(1, progress);
        Assertions.assertFalse(progress.getStatus());
    }

    @Test
    void setScore() {
        Account account = new Account("jg");
        Assertions.assertDoesNotThrow(() -> {
            account.setScore(0);
        });
        Assertions.assertDoesNotThrow(() -> {
            account.setScore(1000);
        });
    }

    @Test
    void getScore() {
        Account account = new Account("jg");

        account.setScore(0);
        Assertions.assertEquals(0, account.getScore());

        account.setScore(1000);
        Assertions.assertEquals(1000, account.getScore());

        account.setScore(1000);
        Assertions.assertEquals(1000, account.getScore());
    }

    @Test
    void getUsername() {
        Account account = new Account("jg");
        Assertions.assertEquals("jg", account.getUsername());

        account = new Account("foo");
        Assertions.assertEquals("foo", account.getUsername());
    }

    @Test
    void compareTo() {
        Account a = new Account("jg");
        Account b = new Account("ma");

        a.setScore(3000);
        b.setScore(1000);
        Assertions.assertEquals(1, a.compareTo(b));

        a.setScore(0);
        b.setScore(6767);
        Assertions.assertEquals(-1, a.compareTo(b));

        a.setScore(6767);
        Assertions.assertEquals(0, a.compareTo(b));
    }
}