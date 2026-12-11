package gui;

import enums.Difficulty;
import gui.state.EscapeRoomContext;
import gui.theme.AppTheme;
import model.Room;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class DifficultyPanel extends JPanel {
    private final EscapeRoomContext context;
    private final Consumer<Difficulty> onStart;
    private final JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));


    public DifficultyPanel(EscapeRoomContext context, Consumer<Difficulty> onStart) {
        this.context = context;
        this.onStart = onStart;

        setLayout(new BorderLayout(0, 20));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = AppTheme.label("Select a Difficulty Card", AppTheme.FONT_HERO, AppTheme.TEXT_PRIMARY);
        JLabel sub = AppTheme.label("Pick a challenge level and we'll take you straight to booking a room.",
                AppTheme.FONT_BODY, AppTheme.TEXT_MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);

        cardsPanel.setOpaque(false);
        add(header, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);

        context.addChangeListener(this::refresh);
        refresh();
    }

    public void refresh() {
        cardsPanel.removeAll();
        cardsPanel.add(createCard("Easy", Difficulty.EASY, 20));
        cardsPanel.add(createCard("Medium", Difficulty.MEDIUM, 45));
        cardsPanel.add(createCard("Hard", Difficulty.HARD, 100));
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createCard(String level, Difficulty difficulty, int points) {
        Color color = AppTheme.difficultyColor(difficulty);

        int available = 0;
        for (Room r : context.getRooms()) {
            if (r.getDifficulty() == difficulty && context.isRoomAvailable(r)) {
                available++;
            }
        }

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));

        JLabel levelLabel = new JLabel(level, SwingConstants.CENTER);
        levelLabel.setFont(AppTheme.FONT_HERO);
        levelLabel.setForeground(color);
        JLabel pointsLabel = new JLabel(points + " points", SwingConstants.CENTER);
        pointsLabel.setFont(AppTheme.FONT_SUBTITLE);
        pointsLabel.setForeground(AppTheme.TEXT_PRIMARY);
        JLabel roomsLabel = new JLabel(available + (available == 1 ? " room available" : " rooms available"),
                SwingConstants.CENTER);
        roomsLabel.setFont(AppTheme.FONT_BODY);
        roomsLabel.setForeground(AppTheme.TEXT_MUTED);

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 6));
        text.setOpaque(false);
        text.add(levelLabel);
        text.add(pointsLabel);
        text.add(roomsLabel);

        JButton start = new JButton("Start Playing");
        start.setFont(AppTheme.FONT_SECTION);
        start.setBackground(AppTheme.ACCENT_PURPLE);
        start.setForeground(Color.WHITE);
        start.setOpaque(true);
        start.setBorderPainted(false);
        start.setFocusPainted(false);
        start.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        start.setPreferredSize(new Dimension(100, 44));
        start.setEnabled(available > 0);
        start.addActionListener(e -> {
            if (onStart != null) {
                onStart.accept(difficulty);
            }
        });

        card.add(text, BorderLayout.CENTER);
        card.add(start, BorderLayout.SOUTH);
        return card;
    }
}
