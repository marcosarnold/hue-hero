package views;

import controllers.StopwatchController;
import models.AccountI;
import models.Cell;
import models.Template;
import models.TemplateDifficulty;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;

/**
 * This class creates a template view using java swing.
 */
public class TemplateView extends Menu {
    private final TemplateView templateView;
    private Template template;
    private Color selectedColor;
    private JLabel stopwatchLabel;
    private Timer stopwatchTimer;
    private boolean userActive = false;
    private StopwatchController stopwatchController;
    private JPanel panel;
    private boolean autofilled;

    /**
     * Constructor for the TemplateView class
     */
    public TemplateView(JFrame frame, Connection connection, AccountI account) throws SQLException {
        super(frame, connection, account);
        templateView = this;
        //hard code of a heart template
        //will eventually be replaced once controllers are complete
        Cell[][] cells = new Cell[][]{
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
        template = new Template("Heart", TemplateDifficulty.EASY, cells);
        HashSet<Color> colors = new HashSet<>();
        createButtons(colors);
        templateView.addSettingsButton();
        panel = new JPanel();
        createStopwatch(new StopwatchController(bigConnection, account, template));
        panel.setLayout(new GridLayout(cells.length, cells[0].length));
        panel.setBounds(100, 75, 300, 300);

        //displaying the cells on a panel
        displayCells(cells, colors, panel);
        frame.add(panel);
        //creating color selection buttons
        makeColorButtons(colors, cells);
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                try {
                    stopwatchController.closeStopwatch();
                } catch (SQLException e1) {
                    e1.printStackTrace();
                }
            }
        });
    }

    /**
     * This method creates a stopwatch and displays it to the user
     *
     * @param stopwatchController the controller for the stopwatch
     *                            so it can be saved to the user's score
     */
    public void createStopwatch(StopwatchController stopwatchController) {
        this.stopwatchController = stopwatchController;
        stopwatchLabel = new JLabel("00:00", SwingConstants.CENTER);
        stopwatchLabel.setFont(new Font("Arial", Font.BOLD, 20));
        stopwatchLabel.setBounds(175, 10, 150, 25);
        frame.add(stopwatchLabel);
        stopwatchTimer = new Timer(1000, e -> updateStopwatch());
        stopwatchTimer.start();
        frame.addWindowFocusListener(new WindowAdapter() {
            public void windowLostFocus(WindowEvent e) {
                stopwatchController.setUserIsInactive(true);
            }

            public void windowGainedFocus(WindowEvent e) {
                userActive = true;
            }
        });
    }

    ;

    /**
     * This method updates the time shown on the stopwatch to the user, stopping
     * the time when the template is complete and creating a popup window for the
     * user to navigate to another menu
     */
    private void updateStopwatch() {
        String[] options = {"Template Selection", "Leaderboard"};
        int seconds = stopwatchController.getCurrentTime(userActive);
        userActive = false;
        stopwatchLabel.setText(formatTime(seconds));
        if (isDone() && !autofilled) {
            stopwatchTimer.stop();
            int choice = JOptionPane.showOptionDialog(frame, "Great job! Where would you like to go next?", "DONE", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice == 0) {
                templateView.backToSelectListener();
            }
            if (choice == 1) {
                templateView.toLB();
            }
        } else if (isDone() && autofilled) {
            stopwatchTimer.stop();
            int choice = JOptionPane.showOptionDialog(frame, "You cheated and your score will not be counted.\nWhere would you like to go next?", "DONE", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice == 0) {
                templateView.backToSelectListener();
            }
            if (choice == 1) {
                templateView.toLB();
            }
        }
    }

    /**
     * This method formats the time for the user to see on the window
     *
     * @param seconds: the number of seconds that have elapsed
     * @return a string displaying the elapsed time
     */
    private String formatTime(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    /**
     * @return the progress completed on the template as a number 0-1
     */
    public double getTemplateProgress() {
        int filled = 0;
        int templateSize = template.getHeight() * template.getWidth();

        for (int i = 0; i < template.getHeight(); i++) {
            for (int j = 0; j < template.getWidth(); j++) {
                if (template.getCell(i, j) != null && template.getCell(i, j).isFilled()) {
                    filled++;
                }
            }
        }

        return (double) filled / templateSize;
    }

    /**
     * @return 0 for in progress and 1 for done
     */
    public boolean isDone() {
        return getTemplateProgress() == 1;
    }

    /**
     * Creates the panel of cells to show to the user
     *
     * @param cells  the array of cells to display
     * @param colors a hashset of all the colors the template needs
     * @param panel  the panel to add all the cells to
     */
    public void displayCells(Cell[][] cells, HashSet<Color> colors, JPanel panel) {
        int sz = template.getHeight() * template.getWidth();
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {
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
                        userActive = true;
                        Color correctColor = cells[x][y].getColor();
                        if (selectedColor == null) return;
                        if (selectedColor.equals(correctColor)) {
                            cellPanel.setBackground(correctColor);
                            number.setVisible(false);
                            cells[x][y].fill();
                            if (getTemplateProgress() == (double) (sz - 1) / sz) {
                                autofilled = false;
                            }
                        }
                    }
                });
                panel.add(cellPanel);
            }
        }
    }

    /**
     * this method creates radiobuttons for the user to select a color to work with
     *
     * @param colors a hashset of colors to make buttons for
     * @param cells  the array of cells the template needs
     */
    public void makeColorButtons(HashSet<Color> colors, Cell[][] cells) {
        HashMap<Color, Integer> colorToNumber = new HashMap<>();
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {
                Color cellColor = cells[i][j].getColor();
                int cellNumber = cells[i][j].getNumber();
                colorToNumber.putIfAbsent(cellColor, cellNumber);
            }
        }
        JPanel colorButtons = new JPanel(new FlowLayout());
        colorButtons.setBounds(0, 390, 500, 150);
        colorButtons.setBackground(new Color(181, 223, 202));
        ButtonGroup colorButtonGroup = new ButtonGroup();
        for (Color c : colors) {
            int num = colorToNumber.get(c);
            JRadioButton colorSelector = new CircleRadioButton(c, num);
            colorSelector.setOpaque(false);
            colorSelector.setFocusPainted(false);
            colorSelector.setPreferredSize(new Dimension(60, 60));
            colorButtonGroup.add(colorSelector);
            colorButtons.add(colorSelector);
            colorSelector.addActionListener(e -> selectedColor = c);
        }
        frame.add(colorButtons, BorderLayout.SOUTH);
    }

    /**
     * This class inherits JRadioButton and allows the GUI to display the
     * radio buttons as circles with the corresponding number and color inside
     */
    class CircleRadioButton extends JRadioButton {
        private final Color color;
        private final int number;

        /**
         * This method is a constructor for the CircleRadioButton
         *
         * @param color:  the color the button will appear corresponding
         *                to the color that will be selected when the button is clicked
         * @param number: the number that will be displayed on the button that
         *                corresponds to the numbers on the cells
         */
        public CircleRadioButton(Color color, int number) {
            this.color = color;
            this.number = number;
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
        }

        /**
         * This method overrides JRadioButton's paintComponent method to paint the
         * JRadioButton
         *
         * @param g the <code>Graphics</code> object to protect
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int diameter = Math.min(getWidth(), getHeight()) - 10;
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            g2.setColor(color);
            g2.fillOval(x, y, diameter, diameter);
            g2.setColor(isSelected() ? Color.YELLOW : Color.BLACK);
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(x, y, diameter, diameter);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, diameter / 2));
            FontMetrics fm = g2.getFontMetrics();
            String text = String.valueOf(number);
            int tx = getWidth() / 2 - fm.stringWidth(text) / 2;
            int ty = 37;
            g2.drawString(text, tx, ty);
            g2.dispose();
        }
    }

    /**
     * This method creates the changing menu buttons for the Template View,
     * including navigation to the Settings, Leaderboard, and TemplateSelect
     * pages
     */
    public void createButtons(HashSet<Color> colors) {
        //navigation to template selection
        JButton backToSelectButton = new JButton("Back");
        backToSelectButton.setBounds(10, 10, 100, 25);
        backToSelectButton.addActionListener(e -> templateView.backToSelectListener());
        frame.add(backToSelectButton);

        JButton autofill = new JButton("autofill");
        autofill.setBounds(10, 45, 100, 25);
        autofill.addActionListener(e -> af(colors));
        frame.add(autofill);
    }

    private void af(HashSet<Color> colors) {
        System.out.println("af");
        //AutoFill autofill = new AutoFill(template);
        //autofill.fillDiagonally();
        //template.getCell(0, 0).fill();
        Cell[][] cells = new Cell[template.getHeight()][template.getWidth()];
        for (int i = 0; i < template.getHeight(); i++) {
            for (int j = 0; j < template.getWidth(); j++) {
                cells[i][j] = (Cell) template.getCell(i, j);
                template.getCell(j, i).fill();
            }

        }
        autofilled = true;
        displayCells(cells, colors);
    }

    private void displayCells(Cell[][] cells, HashSet<Color> colors) {
        panel.removeAll();
        for (int i = 0; i < template.getHeight(); i++) {
            for (int j = 0; j < template.getWidth(); j++) {
                colors.add(cells[i][j].getColor());
                JPanel cellPanel = new JPanel();
                JLabel number = new JLabel(String.valueOf(cells[i][j].getNumber()));
                cellPanel.add(number);
                cellPanel.setBackground(Color.WHITE);
                userActive = true;
                Color correctColor = cells[i][j].getColor();
                cellPanel.setBackground(correctColor);
                number.setVisible(false);
                panel.add(cellPanel);
                panel.updateUI();
            }
        }
    }

    /**
     * This method directs the user back to the Template Select Menu
     */
    private void backToSelectListener(){
        try { stopwatchController.closeStopwatch(); } catch(SQLException e) { e.printStackTrace(); }
        frame.getContentPane().removeAll();
        TemplateSelectMenuView select = new TemplateSelectMenuView(frame, bigConnection, currentAccount);
        select.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * Adds a small settings button to the top right corner
     */
    private void addSettingsButton() {
        JButton settingsButton = new JButton("⚙");
        settingsButton.setFont(new Font("Arial", Font.PLAIN, 18));
        settingsButton.setBounds(440, 10, 40, 40);
        settingsButton.setFocusPainted(false);

        settingsButton.addActionListener(e -> {
            SettingsDialog dialog = new SettingsDialog(frame);
            dialog.setVisible(true);
        });

        frame.add(settingsButton);
    }

    /**
     * This method directs the user to the leaderboard view
     */
    private void toLB(){
        frame.getContentPane().removeAll();
        LeaderBoardView lb = new LeaderBoardView(frame, bigConnection, currentAccount, SourceView.TEMPLATE_MENU);
        lb.display();
        frame.revalidate();
        frame.repaint();
    }
}
