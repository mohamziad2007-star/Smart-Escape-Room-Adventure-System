package gui;

import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Stack;

/** Story Mode: the branching-scenario game from ScenarioGUI, as an embeddable page. */
public class ScenarioPanel extends JPanel {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel screens = new JPanel(cardLayout);
    private final Stack<String> history = new Stack<>();
    private final Runnable onExit;
    private String currentCard = "start";

    public ScenarioPanel(Runnable onExit) {
        this.onExit = onExit;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_PRIMARY);
        screens.setOpaque(false);
        createScenarios();
        add(screens, BorderLayout.CENTER);
        cardLayout.show(screens, "start");
    }

    private void createScenarios() {
        addScenario("start", "THE MYSTERIOUS ROOM",
                "You wake up inside a mysterious room.\n\nThe door is locked and you need to escape.\n\nWhat will you do?",
                "Explore the desk", "desk", "Check the locked door", "door");
        addScenario("desk", "THE OLD DESK",
                "You find an old desk.\n\nThere is a strange paper and a small box.",
                "Read the paper", "paper", "Open the small box", "box");
        addScenario("door", "THE LOCKED DOOR",
                "The door has a digital keypad.\n\nYou need a secret code to open it.",
                "Search for the code", "paper", "Go back to the desk", "desk");
        addScenario("paper", "THE SECRET MESSAGE",
                "You found a mysterious message:\n\n'The answer is hidden in the numbers.'\n\nYou now have an important clue.",
                "Go to the box", "box", "Try the door", "puzzle");
        addScenario("box", "THE SMALL BOX",
                "The box contains a mysterious key.\n\nIt might help you escape!",
                "Use the key on the door", "win", "Go back", "desk");
        addScenario("puzzle", "THE FINAL PUZZLE",
                "You reached the digital keypad.\n\nEnter the correct code to escape.",
                "Try code 1234", "win", "Try another way", "fail");
        addScenario("win", "YOU ESCAPED!",
                "Congratulations!\n\nYou solved the mystery and escaped the room.",
                "Play Again", "start", "Back to Dashboard", "exit");
        addScenario("fail", "GAME OVER",
                "Unfortunately, you couldn't escape.\n\nThe room remains locked!",
                "Try Again", "start", "Back to Dashboard", "exit");
    }

    private void addScenario(String id, String title, String description,
                             String choice1, String next1, String choice2, String next2) {
        JPanel screen = new JPanel(new BorderLayout(20, 20));
        screen.setBackground(AppTheme.BG_PRIMARY);
        screen.setBorder(BorderFactory.createEmptyBorder(35, 45, 30, 45));

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(AppTheme.FONT_HERO);
        heading.setForeground(AppTheme.ACCENT_CYAN);
        heading.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        screen.add(heading, BorderLayout.NORTH);

        JPanel storyCard = new JPanel(new BorderLayout());
        storyCard.setBackground(AppTheme.BG_CARD);
        storyCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.ACCENT_PURPLE, 2),
                BorderFactory.createEmptyBorder(35, 30, 35, 30)));

        JTextArea story = new JTextArea(description);
        story.setFont(new Font(AppTheme.FONT_BODY.getName(), Font.PLAIN, 20));
        story.setForeground(AppTheme.TEXT_PRIMARY);
        story.setBackground(AppTheme.BG_CARD);
        story.setEditable(false);
        story.setFocusable(false);
        story.setLineWrap(true);
        story.setWrapStyleWord(true);
        story.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        storyCard.add(story, BorderLayout.CENTER);
        screen.add(storyCard, BorderLayout.CENTER);

        JPanel choices = new JPanel(new GridLayout(1, 2, 20, 0));
        choices.setOpaque(false);
        JButton b1 = createButton(choice1, AppTheme.ACCENT_PURPLE);
        JButton b2 = createButton(choice2, AppTheme.ACCENT_PURPLE);
        b1.addActionListener(e -> navigate(next1));
        b2.addActionListener(e -> navigate(next2));
        choices.add(b1);
        choices.add(b2);

        JButton back = createButton("Back", AppTheme.BORDER_STRONG);
        back.addActionListener(e -> goBack());
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        backPanel.setOpaque(false);
        backPanel.add(back);

        JPanel bottom = new JPanel(new BorderLayout(15, 15));
        bottom.setOpaque(false);
        bottom.add(choices, BorderLayout.CENTER);
        bottom.add(backPanel, BorderLayout.SOUTH);
        screen.add(bottom, BorderLayout.SOUTH);

        screens.add(screen, id);
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(AppTheme.FONT_SUBTITLE);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Color hover = color.equals(AppTheme.ACCENT_PURPLE) ? AppTheme.ACCENT_PURPLE_HOVER : AppTheme.BG_CARD_ALT;
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        return button;
    }

    private void navigate(String next) {
        if ("exit".equals(next)) {
            history.clear();
            currentCard = "start";
            cardLayout.show(screens, currentCard);
            if (onExit != null) {
                onExit.run();
            }
            return;
        }
        if ("start".equals(next)) {
            history.clear();
        } else {
            history.push(currentCard);
        }
        currentCard = next;
        cardLayout.show(screens, currentCard);
    }

    private void goBack() {
        if (!history.isEmpty()) {
            currentCard = history.pop();
            cardLayout.show(screens, currentCard);
        }
    }
}
