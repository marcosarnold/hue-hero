package views;
import controllers.AutoFill;
import controllers.MusicPlayer;
import controllers.PlayerToFrom;
import javazoom.jl.player.Player;
import models.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;

public class TemplateView extends Menu {
    private Template template;
    private Color selectedColor = null;
    private Cell[][] cells;
    private JPanel panel = new JPanel();
    private HashSet<Color> colors;
    private AutoFill autofill;
    /**
     * This method is a constructor for the TemplateView
     */
    public TemplateView(JFrame existingFrame){
        this.frame = existingFrame;
        //hard code of a heart template
        //will eventually be replaced once controllers are complete
        cells = new Cell[][]{
                {new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(1, Color.PINK), new Cell(1, Color.PINK)},
                {new Cell(1, Color.PINK), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(1, Color.PINK)},
                {new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED)},
                {new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED)},
                {new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED)},
                {new Cell(1, Color.PINK), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(1, Color.PINK)},
                {new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(1, Color.PINK), new Cell(1, Color.PINK)},
                {new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK)},
                {new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(2, Color.RED), new Cell(2, Color.RED), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK)},
                {new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK), new Cell(1, Color.PINK)},
        };
        template = new Template(1, TemplateDifficulty.EASY, cells);
        createButtons();
        panel = new JPanel();
        panel.setLayout(new GridLayout(cells.length, cells[0].length));
        panel.setBounds(100, 75, 300, 300);
        colors = new HashSet<>();
        //displaying the cells on a panel
        displayCells(cells, colors, panel);
        frame.add(panel);
        //creating color selection buttons
        makeColorButtons(colors, cells);
        MusicPlayer player = new MusicPlayer("music");
    }

    public void displayFilledCells(Cell[][] cells) {
        for(int i = 0; i < cells.length; i++){
            for(int j = 0; j < cells[i].length; j++){
                colors.add(cells[i][j].getColor());
                JPanel cellPanel = new JPanel();
                JLabel number = new JLabel(String.valueOf(cells[i][j].getNumber()));
                cellPanel.add(number);
                cellPanel.setBackground(Color.WHITE);
                final int x = i;
                final int y = j;

                    Color correctColor = cells[x][y].getColor();
                    cellPanel.setBackground(correctColor);
                    number.setVisible(false);

                panel.add(cellPanel);
            }
        }
    }

    /**
     * Creates the panel of cells to show to the user
     * @param cells the array of cells to display
     * @param colors a hashset of all the colors the template needs
     * @param panel the panel to add all the cells to
     */
    public void displayCells(Cell[][] cells, HashSet<Color> colors, JPanel panel){
        for(int i = 0; i < cells.length; i++){
            for(int j = 0; j < cells[i].length; j++){
                colors.add(cells[i][j].getColor());
                JPanel cellPanel = new JPanel();
                JLabel number = new JLabel(String.valueOf(cells[i][j].getNumber()));
                cellPanel.add(number);
                cellPanel.setBackground(Color.WHITE);
                final int x = i;
                final int y = j;
                //changing the color of the cell when clicked
                //if the selected color matches the correct color of the cell
                cellPanel.addMouseListener(new MouseAdapter() {
                    public void mouseReleased(MouseEvent e) {
                        Color correctColor = cells[x][y].getColor();
                        if (selectedColor == null) return;
                        if (selectedColor.equals(correctColor)) {
                            cellPanel.setBackground(correctColor);
                            number.setVisible(false);
                        }
                    }
                });
                panel.add(cellPanel);
            }
        }
    }

    /**
     * this method creates radiobuttons for the user to select a color to work with
     * @param colors a hashset of colors to make buttons for
     * @param cells the array of cells the template needs
     */
    public void makeColorButtons(HashSet<Color> colors, Cell[][] cells){
        HashMap<Color, Integer> colorToNumber = new HashMap<>();
        for (int i = 0; i < cells.length; i++){
            for (int j = 0; j < cells[i].length; j++){
                Color cellColor = cells[i][j].getColor();
                int cellNumber = cells[i][j].getNumber();
                colorToNumber.putIfAbsent(cellColor, cellNumber);
            }
        }
        JPanel colorButtons = new JPanel(new FlowLayout());
        colorButtons.setBounds(0, 400, 500, 150);
        ButtonGroup colorButtonGroup = new ButtonGroup();
        for(Color c:colors){
            JRadioButton colorSelector = new JRadioButton(getColorName(c) + " (" + colorToNumber.get(c) + ")");
            colorButtonGroup.add(colorSelector);
            colorButtons.add(colorSelector);
            colorSelector.addActionListener(e -> selectedColor = c);
        }
        frame.add(colorButtons, BorderLayout.SOUTH);
    }
    /**
     * This method takes in a java.awt.Color object and returns a string that
     * corresponds to that color
     * @param c the java.awt.Color object the method takes in
     * @return a String that describes the color
     */
    private String getColorName(Color c){
        if(c.equals(Color.YELLOW)) return "Yellow";
        if(c.equals(Color.BLUE)) return "Blue";
        if(c.equals(Color.RED)) return "Red";
        if(c.equals(Color.GREEN)) return "Green";
        if(c.equals(Color.BLACK)) return "Black";
        if(c.equals(Color.MAGENTA)) return "Magenta";
        if(c.equals(Color.ORANGE)) return "Orange";
        if(c.equals(Color.PINK)) return "Pink";
        if(c.equals(Color.CYAN)) return "Cyan";
        if(c.equals(Color.LIGHT_GRAY)) return "LightGray";
        if(c.equals(Color.DARK_GRAY)) return "DarkGray";
        if(c.equals(Color.GRAY)) return "Gray";
        if(c.equals(Color.WHITE)) return "White";
        return "Custom (" + c.getRed() + "," + c.getGreen() + "," + c.getBlue() + ")";
    }

    /**
     * This method creates the changing menu buttons for the Template View,
     * including navigation to the Settings, Leaderboard, and TemplateSelect
     * pages
     */
    public void createButtons(){
        //navigation to template selection
        JButton backToSelectButton = new JButton("Back");
        backToSelectButton.setBounds(10, 10, 100, 25);
        backToSelectButton.addActionListener(e -> backToSelectListener());
        frame.add(backToSelectButton);
        //navigation to settings menu
        JButton settingsButton = new JButton("Settings");
        settingsButton.setBounds(390, 10, 100, 25);
        settingsButton.addActionListener(e -> toSettings());
        frame.add(settingsButton);
        //navigation to leaderboard
        JButton leaderBoardButton = new JButton("LeaderBoard");
        leaderBoardButton.setBounds(10, 45, 100, 25);
        leaderBoardButton.addActionListener(e -> toLB());
        frame.add(leaderBoardButton);

        JButton autofill = new JButton("autofill");
        autofill.setBounds(10, 85, 100, 25);

        frame.add(autofill);
    }

    /**
     * This method directs the user back to the Template Select Menu
     */
    private void backToSelectListener(){
        frame.getContentPane().removeAll();
        TemplateSelectMenuView select = new TemplateSelectMenuView(frame);
        select.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * This method directs the user to the settings menu
     */
    private void toSettings(){
        frame.getContentPane().removeAll();
        SettingsView settingsView = new SettingsView(frame);
        settingsView.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * This method directs the user to the leaderboard view
     */
    private void toLB(){
        frame.getContentPane().removeAll();
        LeaderBoardView lb = new LeaderBoardView(frame);
        lb.display();
        frame.revalidate();
        frame.repaint();
    }

    private void toAF(){
        System.out.println("autofill clicked");
//        template.getCell(0, 0).fill();
//        cells[0][0].fill();
        //displayCells(cells, colors, panel, true);
        displayFilledCells(cells);
//        AutoFill filler = new AutoFill(template);
//        filler.fillDiagonally(template);

    }
}