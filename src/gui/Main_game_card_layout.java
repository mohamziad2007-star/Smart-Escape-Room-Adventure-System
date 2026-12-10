package gui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main_game_card_layout extends JFrame {

//.
        private static final Color BG_DARK = new Color(15, 23, 42);
        private static final Color CARD_BG = new Color(30, 41, 59);
        private static final Color INPUT_BG = new Color(15, 23, 42);
        private static final Color BORDER_COLOR = new Color(71, 85, 105);
        private static final Color ACCENT_AMBER = new Color(245, 158, 11);
        private static final Color ACCENT_AMBER_TEXT = new Color(15, 23, 42);
        private static final Color SECONDARY_BTN_BG = new Color(51, 65, 85);
        private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
        private static final Color TEXT_MUTED = new Color(148, 163, 184);
        private static final Color COLOR_ERROR = new Color(248, 113, 113);
        private static final Color COLOR_SUCCESS = new Color(52, 211, 153);

        public Main_game_card_layout() {
            setTitle("Main game card layout");
            setSize(900, 380);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
            mainPanel.setBackground(BG_DARK);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            JLabel title = new JLabel("Select a Difficulty Card");
            title.setFont(new Font("Arial", Font.BOLD, 24));
            title.setForeground(TEXT_PRIMARY);
            mainPanel.add(title, BorderLayout.NORTH);
            JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
            cardsPanel.setBackground(BG_DARK);
            cardsPanel.add(createCard("Easy", 20, COLOR_SUCCESS));
            cardsPanel.add(createCard("Medium", 45, ACCENT_AMBER));
            cardsPanel.add(createCard("Hard", 100, COLOR_ERROR));
            mainPanel.add(cardsPanel, BorderLayout.CENTER);
            add(mainPanel);
        }
        public JPanel createCard(final String level, int points, Color color) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(CARD_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)));
            JLabel levelLabel = new JLabel(level, SwingConstants.CENTER);
            levelLabel.setFont(new Font("Arial", Font.BOLD, 28));
            levelLabel.setForeground(color);
            JLabel pointsLabel = new JLabel(points + " points", SwingConstants.CENTER);
            pointsLabel.setFont(new Font("Arial", Font.BOLD, 18));
            pointsLabel.setForeground(TEXT_PRIMARY);
            JPanel textPanel = new JPanel(new GridLayout(2, 1));
            textPanel.setOpaque(false);
            textPanel.add(levelLabel);
            textPanel.add(pointsLabel);
            JButton startButton = new JButton("Start Playing");
            startButton.setBackground(ACCENT_AMBER);
            startButton.setForeground(ACCENT_AMBER_TEXT);
            startButton.setFont(new Font("Arial", Font.BOLD, 14));
            startButton.setOpaque(true);
            startButton.setBorderPainted(false);
            startButton.setFocusPainted(false);
            startButton.setPreferredSize(new Dimension(100, 42));
            startButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    JOptionPane.showMessageDialog(null, "Starting " + level + " game");
                }
            });
            card.add(textPanel, BorderLayout.CENTER);
            card.add(startButton, BorderLayout.SOUTH);
            return card;
        }
        public static void main(String[] args) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Main_game_card_layout().setVisible(true);
        }
    }


