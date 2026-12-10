
package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Stack;

public class ScenarioGUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private Stack<String> history = new Stack<>();

    private String currentCard = "start";

    // Colors
    private final Color background = new Color(20, 20, 35);
    private final Color cardColor = new Color(38, 38, 60);
    private final Color buttonColor = new Color(110, 75, 180);
    private final Color buttonHover = new Color(135, 95, 210);
    private final Color accentColor = new Color(160, 120, 230);
    private final Color secondaryColor = new Color(65, 65, 90);

    public ScenarioGUI() {

        setTitle("Escape Room - Scenario");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(background);

        createScenarios();

        add(mainPanel);

        cardLayout.show(mainPanel, "start");

        setVisible(true);
    }

    private void createScenarios() {

        // Start Card
        addScenario(
                "start",
                "THE MYSTERIOUS ROOM",
                "You wake up inside a mysterious room.\n\n"
                        + "The door is locked and you need to escape.\n\n"
                        + "What will you do?",
                "Explore the desk",
                "desk",
                "Check the locked door",
                "door"
        );

        // Desk Card
        addScenario(
                "desk",
                "THE OLD DESK",
                "You find an old desk.\n\n"
                        + "There is a strange paper and a small box.",
                "Read the paper",
                "paper",
                "Open the small box",
                "box"
        );

        // Door Card
        addScenario(
                "door",
                "THE LOCKED DOOR",
                "The door has a digital keypad.\n\n"
                        + "You need a secret code to open it.",
                "Search for the code",
                "paper",
                "Go back to the desk",
                "desk"
        );

        // Paper Card
        addScenario(
                "paper",
                "THE SECRET MESSAGE",
                "You found a mysterious message:\n\n"
                        + "'The answer is hidden in the numbers.'\n\n"
                        + "You now have an important clue.",
                "Go to the box",
                "box",
                "Try the door",
                "puzzle"
        );

        // Box Card
        addScenario(
                "box",
                "THE SMALL BOX",
                "The box contains a mysterious key.\n\n"
                        + "It might help you escape!",
                "Use the key on the door",
                "win",
                "Go back",
                "desk"
        );

        // Puzzle Card
        addScenario(
                "puzzle",
                "THE FINAL PUZZLE",
                "You reached the digital keypad.\n\n"
                        + "Enter the correct code to escape.",
                "Try code 1234",
                "win",
                "Try another way",
                "fail"
        );

        // Winning Ending
        addScenario(
                "win",
                "YOU ESCAPED!",
                "Congratulations!\n\n"
                        + "You solved the mystery and escaped the room.",
                "Play Again",
                "start",
                "Exit Game",
                "exit"
        );

        // Losing Ending
        addScenario(
                "fail",
                "GAME OVER",
                "Unfortunately, you couldn't escape.\n\n"
                        + "The room remains locked!",
                "Try Again",
                "start",
                "Exit Game",
                "exit"
        );
    }

    private void addScenario(
            String id,
            String title,
            String description,
            String choice1,
            String next1,
            String choice2,
            String next2) {

        JPanel screen = new JPanel(new BorderLayout(20, 20));

        screen.setBackground(background);

        screen.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 45, 30, 45
                )
        );

        // Title
        JLabel heading = new JLabel(
                title,
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font("Arial", Font.BOLD, 27)
        );

        heading.setForeground(accentColor);

        heading.setBorder(
                BorderFactory.createEmptyBorder(
                        5, 0, 15, 0
                )
        );

        screen.add(heading, BorderLayout.NORTH);

        // Story Card
        JPanel storyCard = new JPanel(new BorderLayout());

        storyCard.setBackground(cardColor);

        storyCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                buttonColor, 2
                        ),
                        BorderFactory.createEmptyBorder(
                                35, 30, 35, 30
                        )
                )
        );

        JTextArea story = new JTextArea(description);

        story.setFont(
                new Font("Arial", Font.PLAIN, 19)
        );

        story.setForeground(Color.WHITE);
        story.setBackground(cardColor);

        story.setEditable(false);
        story.setFocusable(false);

        story.setLineWrap(true);
        story.setWrapStyleWord(true);

        story.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 10, 10, 10
                )
        );

        storyCard.add(story, BorderLayout.CENTER);

        screen.add(storyCard, BorderLayout.CENTER);

        // Choice Buttons
        JPanel choices = new JPanel(
                new GridLayout(1, 2, 20, 0)
        );

        choices.setBackground(background);

        JButton button1 = createButton(
                choice1, buttonColor
        );

        JButton button2 = createButton(
                choice2, buttonColor
        );

        button1.addActionListener(
                e -> navigate(next1)
        );

        button2.addActionListener(
                e -> navigate(next2)
        );

        choices.add(button1);
        choices.add(button2);

        // Back Button
        JButton backButton = createButton(
                "Back", secondaryColor
        );

        backButton.addActionListener(
                e -> goBack()
        );

        JPanel backPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        backPanel.setBackground(background);
        backPanel.add(backButton);

        JPanel bottom = new JPanel(
                new BorderLayout(15, 15)
        );

        bottom.setBackground(background);

        bottom.add(choices, BorderLayout.CENTER);
        bottom.add(backPanel, BorderLayout.SOUTH);

        screen.add(bottom, BorderLayout.SOUTH);

        mainPanel.add(screen, id);
    }

    // Create Button
    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(color);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20
                )
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(buttonHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    // Navigate Between Cards
    private void navigate(String nextCard) {

        if (nextCard.equals("exit")) {
            System.exit(0);
        }

        if (nextCard.equals("start")) {
            history.clear();
        } else {
            history.push(currentCard);
        }

        currentCard = nextCard;

        cardLayout.show(mainPanel, currentCard);
    }

    // Back Function
    private void goBack() {

        if (!history.isEmpty()) {

            currentCard = history.pop();

            cardLayout.show(mainPanel, currentCard);
        }
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ScenarioGUI();
        });
    }
}



