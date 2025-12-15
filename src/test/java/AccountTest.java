package test;

import models.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.awt.*;

class AccountTest { @Test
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

    @Test
    void getTemplateName() {
        Cell[][] cells = new Cell[5][5];
        Template template = new Template("test template", TemplateDifficulty.EASY, cells);
        Assertions.assertEquals("test template", template.getName());
        template = new Template("6767", TemplateDifficulty.EASY, cells);
        Assertions.assertEquals("6767", template.getName());
    }
}