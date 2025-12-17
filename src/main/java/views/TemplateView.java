package views;
import controllers.*;
import models.*;
import java.sql.Connection;
import java.util.*;
import java.util.prefs.Preferences;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/*
 * This class represents the "Template" game
 * Extends the Menu class and provides a display of the selected template for the user to fill.
 */
public class TemplateView extends Menu {
    private TemplateI template;
    private Color selectedColor;
    private JLabel stopwatchLabel;
    private Timer stopwatchTimer;
    private boolean userActive = false;
    private StopwatchController stopwatchController;
    private Cell[][] cells;
    private HashSet<Color> colors;
    private JPanel panel;
    private Cell[][] zoom;
    private int rowOffset = 0;    // viewport top-left
    private int colOffset = 0;
    private int viewRows;     // zoomed height
    private int viewCols;     // zoomed width
    private boolean autofilled;
    /**
     * This method is a constructor for the Template View class
     * @param frame- the GUI frame to render the template on
     * @param connection - the connection to the SQL database
     * @param account - the current account the user is logged in with
     * @throws SQLException
     */
    public TemplateView(JFrame frame, Connection connection, AccountI account, TemplateI template) throws SQLException {
        super(frame, connection, account);
        this.template = template;

        initializeUserTemplate();
        setupUI(account);
    }

    /**
     * This method sets up the user interface for the Template View
     * @param account - the current account the user has signed in with
     * @throws SQLException
     */
    public void setupUI(AccountI account) throws SQLException {
        createButtons();
        addSettingsButton();
        panel = new JPanel();
        Preferences prefs = Preferences.userRoot().node(SettingsDialog.class.getName() + account.getUsername());
        boolean competitiveMode = prefs.getBoolean("competitiveMode", false);
        if (competitiveMode) {
            createStopwatch(new StopwatchController(bigConnection, account, template));
        }
        panel.setLayout(new GridLayout(template.getWidth(), template.getHeight()));
        panel.setBounds(100, 75, 300, 300);
        colors = new HashSet<>();
        //displaying the cells on a panel
        cells = new Cell[template.getHeight()][template.getWidth()];
        for (int i = 0; i < template.getHeight(); i++) {
            for (int j = 0; j < template.getWidth(); j++) {
                cells[i][j] = (Cell) template.getCell(i, j);
            }
        }
        zoom = cells;
        viewRows = cells.length;
        viewCols = cells[0].length;
        displayCells(cells, colors, panel);
        frame.add(panel);
        //creating color selection buttons
        makeColorButtons(colors);
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (stopwatchController != null) {
                    try {
                        stopwatchController.closeStopwatch();
                    } catch (SQLException e1) {
                        e1.printStackTrace();
                    }
                }
            }
        });
        addKeyBindings(panel);
    };

    /**
     * Initializes the user's progress for this template in the database
     */
    private void initializeUserTemplate() throws SQLException {
        PreparedStatement insertUserTemplate = bigConnection.prepareStatement(
                "INSERT INTO usertemplate (username, tname, inprogress, stopwatch) " +
                        "VALUES (?, ?, 1, 0) " +
                        "ON DUPLICATE KEY UPDATE inprogress = 1, stopwatch = 0;"
        );
        insertUserTemplate.setString(1, currentAccount.getUsername());
        insertUserTemplate.setString(2, template.getName());
        insertUserTemplate.executeUpdate();
    }

    private void addKeyBindings(JComponent comp) {
        InputMap inputMap = comp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = comp.getActionMap();

        // UP
        inputMap.put(KeyStroke.getKeyStroke("pressed UP"), "UP");
        actionMap.put("UP", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("UP pressed");
                rowOffset--;
                offset();
                for (int i = 0; i < viewRows; i++) {
                    for (int j = 0; j < viewCols; j++) {
                        zoom[i][j] = cells[i + rowOffset][j + colOffset];
                    }
                    System.out.println(Arrays.toString(zoom[i]));
                }
                panel.removeAll();
                panel.setLayout(new GridLayout(viewRows, viewCols));
                displayCells(zoom, colors, panel);
                panel.revalidate();
                panel.repaint();
            }
        });

        // DOWN
        inputMap.put(KeyStroke.getKeyStroke("pressed DOWN"), "DOWN");
        actionMap.put("DOWN", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rowOffset++;
                offset();
                System.out.println("DOWN pressed");
                for (int i = 0; i < viewRows; i++) {
                    for (int j = 0; j < viewCols; j++) {
                        zoom[i][j] = cells[i + rowOffset][j + colOffset];
                    }
                    System.out.println(Arrays.toString(zoom[i]));
                }
                panel.removeAll();
                panel.setLayout(new GridLayout(viewRows, viewCols));
                displayCells(zoom, colors, panel);
                panel.revalidate();
                panel.repaint();
            }
        });

        // LEFT
        inputMap.put(KeyStroke.getKeyStroke("pressed LEFT"), "LEFT");
        actionMap.put("LEFT", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("LEFT pressed");
                colOffset--;
                offset();
                for (int i = 0; i < viewRows; i++) {
                    for (int j = 0; j < viewCols; j++) {
                        zoom[i][j] = cells[i + rowOffset][j + colOffset];
                    }
                    System.out.println(Arrays.toString(zoom[i]));
                }
                panel.removeAll();
                panel.setLayout(new GridLayout(viewRows, viewCols));
                displayCells(zoom, colors, panel);
                panel.revalidate();
                panel.repaint();
            }
        });

        // RIGHT
        inputMap.put(KeyStroke.getKeyStroke("pressed RIGHT"), "RIGHT");
        actionMap.put("RIGHT", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("RIGHT pressed");
                colOffset++;
                offset();
                for (int i = 0; i < viewRows; i++) {
                    for (int j = 0; j < viewCols; j++) {
                        zoom[i][j] = cells[i + rowOffset][j + colOffset];
                    }
                    System.out.println(Arrays.toString(zoom[i]));
                }
                panel.removeAll();
                panel.setLayout(new GridLayout(viewRows, viewCols));
                displayCells(zoom, colors, panel);
                panel.revalidate();
                panel.repaint();
            }
        });
    }

    /**
     * This method creates a stopwatch and displays it to the user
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
    };

    /**
     * This method updates the time shown on the stopwatch to the user, stopping
     * the time when the template is complete and creating a popup window for the
     * user to navigate to another menu
     */
    private void updateStopwatch(){
        int seconds = stopwatchController.getCurrentTime(userActive);
        userActive = false;
        stopwatchLabel.setText(formatTime(seconds));
        if (isDone()) {
            stopwatchTimer.stop();
        }
    }
    private void popUpWindow() {
        String[] options = {"Template Selection", "Leaderboard"};
        String message = "";
        if (isDone() && !autofilled) {
            message = "Great job! Where would you like to go next?";

            if (stopwatchController != null) {
                try {
                    stopwatchController.markTemplateComplete();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

        } else if (isDone() && autofilled) {
            message = "You cheated and your score will not be counted.\nWhere would you like to go next?";
        }
        int choice = JOptionPane.showOptionDialog(frame, message, "DONE", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            try {
                backToSelectListener();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        if (choice == 1) {
            toLB();
        }
    };

    /**
     * This method formats the time for the user to see on the window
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

        for(int i = 0; i < template.getWidth(); i++) {
            for(int j = 0; j < template.getHeight(); j++) {
                if(template.getCell(i, j) != null && template.getCell(i, j).isFilled()) {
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
     * @param colors a hashset of all the colors the template needs
     * @param panel the panel to add all the cells to
     */
    public void displayCells(Cell[][] theseCells, HashSet<Color> colors, JPanel panel){
        int sz = template.getHeight() * template.getWidth();
        for(int i = 0; i < viewCols; i++){
            for(int j = 0; j < viewRows; j++){

                colors.add(theseCells[i][j].getColor());
                JPanel cellPanel = new JPanel();
                JLabel number = new JLabel(String.valueOf(template.getCell(i,j).getNumber()));
                if (template.getDifficulty().equals(TemplateDifficulty.HARD)) {
                    Font font = new Font("Arial", Font.PLAIN, 10);
                    number.setFont(font);
                }
                cellPanel.add(number);
                cellPanel.setBackground(Color.WHITE);
                final int x = i;
                final int y = j;
                if (theseCells[i][j].isFilled() && theseCells.length * theseCells[0].length == zoom.length * zoom[0].length) {
                    cellPanel.setBackground(theseCells[i][j].getColor());
                    number.setVisible(false);
                    theseCells[x][y].fill();
                    cells[x][y].fill();
                }
                //changing the color of the cell when clicked
                //if the selected color matches the correct color of the cell
                cellPanel.addMouseListener(new MouseAdapter() {
                    public void mouseReleased(MouseEvent e) {
                        userActive = true;
                        Color correctColor = template.getCell(x,y).getColor();
                        if (selectedColor == null) return;
                        if (selectedColor.equals(correctColor)) {
                            cellPanel.setBackground(correctColor);
                            number.setVisible(false);
                            template.getCell(x,y).fill();
                            if (getTemplateProgress() == (double) (sz - 1) / sz) {
                                autofilled = false;
                            }
                        }
                        if (isDone()) {
                            popUpWindow();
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
     */
    public void makeColorButtons(HashSet<Color> colors){
        HashMap<Color, Integer> colorToNumber = new HashMap<>();
        for (int i = 0; i < template.getWidth(); i++){
            for (int j = 0; j < template.getHeight(); j++){
                Color cellColor = template.getCell(i, j).getColor();
                int cellNumber = template.getCell(i, j).getNumber();
                colorToNumber.putIfAbsent(cellColor, cellNumber);
            }
        }
        JPanel colorButtons = new JPanel(new FlowLayout());
        JScrollPane scrollPane = new JScrollPane(colorButtons);
        scrollPane.setBounds(0, 390, 500, 150);
        colorButtons.setBackground(new Color(180, 142, 174));
        ArrayList<Color> orderedColors = new ArrayList<>(colors);
        Collections.sort(orderedColors, (c1, c2) -> Integer.compare(colorToNumber.get(c1), colorToNumber.get(c2)));
        ButtonGroup colorButtonGroup = new ButtonGroup();
        for(Color c:orderedColors){
            int num = colorToNumber.get(c);
            JRadioButton colorSelector = new CircleRadioButton(c, num);
            colorSelector.setOpaque(false);
            colorSelector.setFocusPainted(false);
            colorSelector.setPreferredSize(new Dimension(60,60));
            colorButtonGroup.add(colorSelector);
            colorButtons.add(colorSelector);
            colorSelector.addActionListener(e -> selectedColor = c);
        }
        frame.add(scrollPane, BorderLayout.SOUTH);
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
         * @param color: the color the button will appear corresponding
         *             to the color that will be selected when the button is clicked
         * @param number: the number that will be displayed on the button that
         *              corresponds to the numbers on the cells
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
            if (Color.WHITE.equals(color)) {
                g2.setColor(Color.BLACK);
            } else {
                g2.setColor(Color.WHITE);
            }
            g2.setFont(new Font("Arial", Font.BOLD, diameter/2));
            FontMetrics fm = g2.getFontMetrics();
            String text = String.valueOf(number);
            int tx = getWidth()/2 - fm.stringWidth(text)/2;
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
    public void createButtons(){
        //navigation to template selection
        JButton backToSelectButton = new JButton("Back");
        backToSelectButton.setBounds(10, 10, 100, 25);
        backToSelectButton.addActionListener(e -> {
            try {
                backToSelectListener();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        frame.add(backToSelectButton);

        //settingsButton.setBounds(440, 10, 40, 40);
        JButton zoomIn = new JButton("+");
        JButton zoomOut = new JButton("-");
        zoomIn.setBounds(440, 190, 40, 40);
        zoomOut.setBounds(440, 230, 40, 40);
        zoomIn.addActionListener(e -> zoomIn());
        zoomOut.addActionListener(e -> zoomOut());
        frame.add(zoomIn);
        frame.add(zoomOut);

        JButton autofill = new JButton("autofill");
        autofill.setBounds(10, 45, 100, 25);
        autofill.addActionListener(e -> af(colors));
        frame.add(autofill);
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
    private void backToSelectListener() throws SQLException {
        if (stopwatchController != null) {
            try {
                stopwatchController.closeStopwatch();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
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
            SettingsDialog dialog = null;
            try {
                dialog = new SettingsDialog(frame, currentAccount, bigConnection);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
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


    private void zoomOut() {
        System.out.println("o");
        if (viewRows >= cells.length && viewCols >= cells[0].length) {
            return;
        }
        viewRows = Math.min(cells.length, viewRows * 2);
        viewCols = Math.min(cells[0].length, viewCols * 2);
        offset();
        zoom = new Cell[viewRows][viewCols];
        for (int i = 0; i < viewRows; i++) {
            for (int j = 0; j < viewCols; j++) {
                zoom[i][j] = cells[i + rowOffset][j + colOffset];
            }
            System.out.println(Arrays.toString(zoom[i]));
        }
        panel.removeAll();
        panel.setLayout(new GridLayout(viewRows, viewCols));
        displayCells(zoom, colors, panel);
        panel.revalidate();
    }


    private void zoomIn() {
        System.out.println("i");
        if (viewRows <= 1 || viewCols <= 1) {
            return;
        }
        viewRows = Math.max(1, viewRows / 2);
        viewCols = Math.max(1, viewCols / 2);
        offset();
        zoom = new Cell[viewRows][viewCols];
        for (int i = 0; i < viewRows; i++) {
            for (int j = 0; j < viewCols; j++) {
                zoom[i][j] = cells[i + rowOffset][j + colOffset];
            }
            System.out.println(Arrays.toString(zoom[i]));
        }
        panel.removeAll();
        panel.setLayout(new GridLayout(viewRows, viewCols));
        System.out.println(viewRows + " " + viewCols);
        displayCells(zoom, colors, panel);
        panel.revalidate();
        panel.repaint();
    }

    private void offset() {
        rowOffset = Math.max(0, Math.min(rowOffset, cells.length - viewRows));
        colOffset = Math.max(0, Math.min(colOffset, cells[0].length - viewCols));
    }
    // this is a comment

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
        popUpWindow();
    }
}