import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

/**
 * ==============================================================================
 * NEO-BRUTALIST NUMBER GUESSING GAME - JAVA SWING FRONTEND
 * Features:
 *  - Bold black outlines & hard drop shadows
 *  - Vibrant pastel Neo-Brutalist palette
 *  - Pop-up alert dialogs for TOO HIGH, TOO LOW, and WINNER
 *  - Turn history ledger and dynamic narrowing range tracker
 *  - Built on top of the original logic in Main.java
 * ==============================================================================
 */
public class GameGUI extends JFrame {

    // Neo-Brutalist Color Palette
    private static final Color BG_MINT = new Color(187, 247, 208);      // #BBF7D0
    private static final Color COLOR_YELLOW = new Color(253, 224, 71);  // #FDE047
    private static final Color COLOR_PINK = new Color(244, 114, 182);   // #F472B6
    private static final Color COLOR_CYAN = new Color(56, 189, 248);    // #38BDF8
    private static final Color COLOR_LIME = new Color(163, 230, 53);    // #A3E635
    private static final Color COLOR_CORAL = new Color(251, 113, 133);  // #FB7185
    private static final Color COLOR_PURPLE = new Color(192, 132, 252); // #C084FC
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = Color.BLACK;

    // Game State Variables (Logic matching Main.java)
    private int mynumber;
    private int attempts;
    private int minRange;
    private int maxRange;
    private boolean gameOver;
    private ArrayList<String> historyList;

    // UI Components
    private JTextField guessField;
    private JButton submitBtn;
    private JButton resetBtn;
    private JLabel rangeLabel;
    private JLabel attemptsLabel;
    private JLabel secretBox;
    private JPanel popupFeedbackPanel;
    private JLabel popupIconLabel;
    private JLabel popupTextLabel;
    private DefaultListModel<String> historyModel;
    private JList<String> historyJList;

    public GameGUI() {
        super("Number Guesser // Neo-Brutalist Edition");
        initGameData();
        buildUI();
    }

    private void initGameData() {
        // Logic from Main.java:
        // Generating a random number between 1 and 100
        mynumber = (int)(Math.random() * 100) + 1;
        attempts = 0;
        minRange = 1;
        maxRange = 100;
        gameOver = false;
        historyList = new ArrayList<>();
    }

    private void resetGame() {
        initGameData();
        secretBox.setText("?");
        secretBox.setBackground(COLOR_YELLOW);
        attemptsLabel.setText("Attempts: 0");
        rangeLabel.setText("Range: 1 - 100");
        guessField.setText("");
        guessField.setEnabled(true);
        submitBtn.setEnabled(true);
        historyModel.clear();
        setPopupFeedback("🎲", "Game started! Guess a number between 1 and 100.", CARD_BG, BORDER_COLOR);
        guessField.requestFocus();
    }

    private void buildUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(580, 720);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MINT);
        setLayout(new BorderLayout(16, 16));

        // Outer margin
        JPanel rootPanel = new JPanel(new BorderLayout(0, 16));
        rootPanel.setBackground(BG_MINT);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // 1. TOP HEADER BAR
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_MINT);

        JLabel brandBadge = createPillLabel("⚡ NEO-BRUTALIST GUESSER", COLOR_YELLOW);
        topBar.add(brandBadge, BorderLayout.WEST);

        resetBtn = createNeoButton("🔄 RESET", COLOR_PURPLE, 13);
        resetBtn.addActionListener(e -> resetGame());
        topBar.add(resetBtn, BorderLayout.EAST);

        rootPanel.add(topBar, BorderLayout.NORTH);

        // 2. MAIN RETRO WINDOW CARD (with black border and drop shadow)
        NeoShadowPanel mainCard = new NeoShadowPanel(CARD_BG, 6);
        mainCard.setLayout(new BorderLayout());

        // Window Title Bar
        JPanel windowTitleBar = new JPanel(new BorderLayout());
        windowTitleBar.setBackground(COLOR_PURPLE);
        windowTitleBar.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, BORDER_COLOR));
        windowTitleBar.setPreferredSize(new Dimension(500, 38));

        JPanel dotsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 10));
        dotsPanel.setOpaque(false);
        dotsPanel.add(createCircleDot(new Color(255, 95, 86)));
        dotsPanel.add(createCircleDot(new Color(255, 189, 46)));
        dotsPanel.add(createCircleDot(new Color(39, 201, 63)));
        windowTitleBar.add(dotsPanel, BorderLayout.WEST);

        JLabel winTitle = new JLabel("NUMBER_GAME.EXE", SwingConstants.CENTER);
        winTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        windowTitleBar.add(winTitle, BorderLayout.CENTER);

        JLabel javaBadge = new JLabel(" MAIN.JAVA LOGIC ");
        javaBadge.setFont(new Font("SansSerif", Font.BOLD, 10));
        javaBadge.setOpaque(true);
        javaBadge.setBackground(COLOR_YELLOW);
        javaBadge.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        JPanel rightTagPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        rightTagPanel.setOpaque(false);
        rightTagPanel.add(javaBadge);
        windowTitleBar.add(rightTagPanel, BorderLayout.EAST);

        mainCard.add(windowTitleBar, BorderLayout.NORTH);

        // Window Content Panel
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(CARD_BG);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Big Title
        JLabel titleLabel = new JLabel("GUESS THE SECRET NUMBER");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(titleLabel);

        contentPanel.add(Box.createVerticalStrut(14));

        // Mystery Vault Banner
        JPanel vaultPanel = new JPanel(new BorderLayout(14, 0));
        vaultPanel.setBackground(new Color(253, 244, 255));
        vaultPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        vaultPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        // Mystery Box
        secretBox = new JLabel("?", SwingConstants.CENTER);
        secretBox.setPreferredSize(new Dimension(54, 54));
        secretBox.setFont(new Font("SansSerif", Font.BOLD, 30));
        secretBox.setOpaque(true);
        secretBox.setBackground(COLOR_YELLOW);
        secretBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 3));
        vaultPanel.add(secretBox, BorderLayout.WEST);

        // Range & Attempts
        JPanel infoSubPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        infoSubPanel.setOpaque(false);
        rangeLabel = new JLabel("Range: 1 - 100");
        rangeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        attemptsLabel = new JLabel("Attempts: 0");
        attemptsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        attemptsLabel.setForeground(new Color(75, 85, 99));
        infoSubPanel.add(rangeLabel);
        infoSubPanel.add(attemptsLabel);
        vaultPanel.add(infoSubPanel, BorderLayout.CENTER);

        contentPanel.add(vaultPanel);
        contentPanel.add(Box.createVerticalStrut(14));

        // POP-UP FEEDBACK BANNER (Dynamic visual alert)
        popupFeedbackPanel = new JPanel(new BorderLayout(12, 0));
        popupFeedbackPanel.setBackground(CARD_BG);
        popupFeedbackPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 3),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        popupFeedbackPanel.setMaximumSize(new Dimension(800, 60));

        popupIconLabel = new JLabel("🎲", SwingConstants.CENTER);
        popupIconLabel.setFont(new Font("SansSerif", Font.PLAIN, 24));
        popupFeedbackPanel.add(popupIconLabel, BorderLayout.WEST);

        popupTextLabel = new JLabel("A secret number between 1 and 100 is generated. Take a guess!");
        popupTextLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        popupFeedbackPanel.add(popupTextLabel, BorderLayout.CENTER);

        contentPanel.add(popupFeedbackPanel);
        contentPanel.add(Box.createVerticalStrut(14));

        // INPUT & SUBMIT SECTION
        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);
        inputRow.setMaximumSize(new Dimension(800, 52));

        guessField = new JTextField();
        guessField.setFont(new Font("SansSerif", Font.BOLD, 22));
        guessField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 3),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        guessField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    processGuess();
                }
            }
        });
        inputRow.add(guessField, BorderLayout.CENTER);

        submitBtn = createNeoButton("GUESS 🚀", COLOR_LIME, 16);
        submitBtn.setPreferredSize(new Dimension(140, 52));
        submitBtn.addActionListener(e -> processGuess());
        inputRow.add(submitBtn, BorderLayout.EAST);

        contentPanel.add(inputRow);
        contentPanel.add(Box.createVerticalStrut(16));

        // TURN HISTORY LEDGER
        JLabel historyTitle = new JLabel("📋 GUESS HISTORY LEDGER:");
        historyTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        historyTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(historyTitle);
        contentPanel.add(Box.createVerticalStrut(6));

        historyModel = new DefaultListModel<>();
        historyJList = new JList<>(historyModel);
        historyJList.setFont(new Font("SansSerif", Font.BOLD, 13));
        historyJList.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane scrollPane = new JScrollPane(historyJList);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        scrollPane.setPreferredSize(new Dimension(460, 110));
        contentPanel.add(scrollPane);

        mainCard.add(contentPanel, BorderLayout.CENTER);
        rootPanel.add(mainCard, BorderLayout.CENTER);

        add(rootPanel);
    }

    private void processGuess() {
        if (gameOver) return;

        String text = guessField.getText().trim();
        if (text.isEmpty()) return;

        int usernumber;
        try {
            usernumber = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            showNeoPopup("INVALID INPUT!", "Please enter a valid whole number between 1 and 100.", JOptionPane.WARNING_MESSAGE, COLOR_YELLOW);
            return;
        }

        if (usernumber < 1 || usernumber > 100) {
            showNeoPopup("OUT OF BOUNDS!", "Please enter a number between 1 and 100.", JOptionPane.WARNING_MESSAGE, COLOR_YELLOW);
            return;
        }

        attempts++;
        attemptsLabel.setText("Attempts: " + attempts);

        // Core logic from Main.java:
        if (usernumber < mynumber) {
            // TOO LOW!
            minRange = Math.max(minRange, usernumber + 1);
            rangeLabel.setText("Range: " + minRange + " - " + maxRange);
            setPopupFeedback("📈", "TOO LOW! Guess higher than " + usernumber + ".", COLOR_CYAN, Color.WHITE);
            historyModel.add(0, "Turn #" + attempts + ": " + usernumber + " ➔ TOO LOW! Try again.");
            
            // Interactive Pop-up Effect
            showNeoPopup("TOO LOW! 📈", "Your guess " + usernumber + " is too low! Try again.\nNew Range: [" + minRange + " - " + maxRange + "]", JOptionPane.INFORMATION_MESSAGE, COLOR_CYAN);

        } else if (usernumber > mynumber) {
            // TOO HIGH!
            maxRange = Math.min(maxRange, usernumber - 1);
            rangeLabel.setText("Range: " + minRange + " - " + maxRange);
            setPopupFeedback("📉", "TOO HIGH! Guess lower than " + usernumber + ".", COLOR_CORAL, Color.WHITE);
            historyModel.add(0, "Turn #" + attempts + ": " + usernumber + " ➔ TOO HIGH! Try again.");
            
            // Interactive Pop-up Effect
            showNeoPopup("TOO HIGH! 📉", "Your guess " + usernumber + " is too high! Try again.\nNew Range: [" + minRange + " - " + maxRange + "]", JOptionPane.INFORMATION_MESSAGE, COLOR_CORAL);

        } else {
            // CONGRATULATIONS!
            gameOver = true;
            secretBox.setText(String.valueOf(mynumber));
            secretBox.setBackground(COLOR_LIME);
            guessField.setEnabled(false);
            submitBtn.setEnabled(false);

            setPopupFeedback("🎉", "CONGRATULATIONS! You found " + mynumber + " in " + attempts + " turns!", COLOR_LIME, Color.BLACK);
            historyModel.add(0, "Turn #" + attempts + ": " + usernumber + " ➔ CONGRATULATIONS! CORRECT! 🎉");

            // Grand Victory Pop-up
            String victoryMsg = "Congratulations! You've guessed the correct number: " + mynumber +
                    "\n\nTotal Attempts: " + attempts +
                    "\n\nThank you for playing the Number Guessing Game!";
            showNeoPopup("🎉 YOU CRACKED IT! 🎉", victoryMsg, JOptionPane.PLAIN_MESSAGE, COLOR_LIME);
        }

        guessField.setText("");
        guessField.requestFocus();
    }

    private void setPopupFeedback(String icon, String text, Color bg, Color textCol) {
        popupIconLabel.setText(icon);
        popupTextLabel.setText(text);
        popupFeedbackPanel.setBackground(bg);
        popupTextLabel.setForeground(textCol.equals(Color.WHITE) ? Color.BLACK : textCol);
        popupFeedbackPanel.revalidate();
        popupFeedbackPanel.repaint();
    }

    // Neo-Brutalist Styled Pop-Up Dialog
    private void showNeoPopup(String title, String message, int msgType, Color headerBg) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 3),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLbl.setOpaque(true);
        titleLbl.setBackground(headerBg);
        titleLbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 2),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        panel.add(titleLbl, BorderLayout.NORTH);

        JTextArea msgArea = new JTextArea(message);
        msgArea.setFont(new Font("SansSerif", Font.BOLD, 14));
        msgArea.setEditable(false);
        msgArea.setOpaque(false);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        panel.add(msgArea, BorderLayout.CENTER);

        UIManager.put("OptionPane.background", BG_MINT);
        UIManager.put("Panel.background", BG_MINT);

        JOptionPane.showMessageDialog(this, panel, title, JOptionPane.PLAIN_MESSAGE);
    }

    // Helper: Neo-Brutalist Button Builder
    private JButton createNeoButton(String text, Color bg, int fontSize) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 3),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    // Helper: Pill Badge
    private JLabel createPillLabel(String text, Color bg) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setOpaque(true);
        label.setBackground(bg);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        return label;
    }

    // Helper: Circular Dot for Retro Window
    private JPanel createCircleDot(Color c) {
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c);
                g2.fillOval(1, 1, 10, 10);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(1, 1, 10, 10);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(13, 13));
        dot.setOpaque(false);
        return dot;
    }

    // Custom Panel with Solid Neo-Brutalist Hard Drop Shadow
    static class NeoShadowPanel extends JPanel {
        private final Color bgColor;
        private final int shadowOffset;

        public NeoShadowPanel(Color bgColor, int shadowOffset) {
            this.bgColor = bgColor;
            this.shadowOffset = shadowOffset;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 0, shadowOffset, shadowOffset));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth() - shadowOffset;
            int h = getHeight() - shadowOffset;

            // Draw Hard Black Shadow
            g2.setColor(Color.BLACK);
            g2.fillRect(shadowOffset, shadowOffset, w, h);

            // Draw Foreground Card
            g2.setColor(bgColor);
            g2.fillRect(0, 0, w, h);

            // Draw Black Border
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawRect(1, 1, w - 2, h - 2);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameGUI gui = new GameGUI();
            gui.setVisible(true);
        });
    }
}
