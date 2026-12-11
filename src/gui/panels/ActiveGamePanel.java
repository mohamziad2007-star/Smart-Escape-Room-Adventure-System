package gui.panels;

import enums.PuzzleStatus;
import enums.SessionStatus;
import exceptions.InvalidUserDataException;
import gui.components.BadgeLabel;
import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import gui.components.RoundedTextField;
import gui.components.StatCard;
import gui.state.EscapeRoomContext;
import gui.state.EscapeRoomContext.SessionRecord;
import gui.theme.AppTheme;
import model.Clue;
import model.GameSession;
import model.Puzzle;
import model.PuzzleProgress;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Immersive Active Escape Room Gameplay interface with live backend countdown timer,
 * puzzle progression, clue requests, answer submission, and cinematic results screen.
 */
public class ActiveGamePanel extends JPanel {
    private static final String VIEW_LAUNCHER = "LAUNCHER";
    private static final String VIEW_CHAMBER = "CHAMBER";
    private static final String VIEW_RESULTS = "RESULTS";

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final EscapeRoomContext context;
    private final Runnable onReturnToDashboard;
    private final Runnable onOpenLeaderboard;

    private final CardLayout innerLayout = new CardLayout();
    private final JPanel innerCards = new JPanel(innerLayout);

    // Launcher components
    private final JPanel launcherListPanel = new JPanel();

    // Chamber HUD & gameplay components
    private final JLabel timerLabel = AppTheme.label("00:00", AppTheme.FONT_TIMER, AppTheme.ACCENT_CYAN);
    private final JLabel roomTitleLabel = AppTheme.label("Room Name", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
    private final BadgeLabel difficultyBadge = new BadgeLabel("MEDIUM", AppTheme.ACCENT_PURPLE);
    private final JLabel teamMetaLabel = AppTheme.label("Team: -", AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY);
    private final JLabel solvedCounterLabel = AppTheme.label("0 / 0", AppTheme.FONT_SUBTITLE, AppTheme.COLOR_SUCCESS);
    private final JLabel hintsCounterLabel = AppTheme.label("0", AppTheme.FONT_SUBTITLE, AppTheme.ACCENT_CYAN);

    private final JPanel stepperPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    private final JLabel puzzleTitleLabel = AppTheme.label("Puzzle Title", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
    private final BadgeLabel puzzleOrderBadge = new BadgeLabel("PUZZLE #1", AppTheme.ACCENT_PURPLE);
    private final JTextArea puzzlePromptArea = new JTextArea(5, 40);
    private final JTextArea cluesArea = new JTextArea(4, 30);
    private final RoundedTextField answerField = new RoundedTextField("Type your answer and press Enter or Submit...");
    private final JLabel feedbackBanner = AppTheme.label(" ", AppTheme.FONT_BODY_BOLD, AppTheme.TEXT_SECONDARY);

    // Results screen components
    private final JLabel resultsHeadlineLabel = AppTheme.label("ESCAPED!", AppTheme.FONT_HERO, AppTheme.COLOR_SUCCESS);
    private final JLabel resultsSubLabel = AppTheme.label("Session complete", AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY);
    private final StatCard resScoreCard = new StatCard("FINAL SCORE", "0", "Points awarded", "SC", AppTheme.ACCENT_PURPLE);
    private final StatCard resTimeCard = new StatCard("COMPLETION TIME", "00:00", "Elapsed duration", "TM", AppTheme.ACCENT_CYAN);
    private final StatCard resSolvedCard = new StatCard("PUZZLES SOLVED", "0 / 0", "Room progress", "PZ", AppTheme.COLOR_SUCCESS);
    private final StatCard resHintsCard = new StatCard("HINTS USED", "0", "Clues revealed", "HN", AppTheme.COLOR_WARNING);
    private final DefaultTableModel resultsBreakdownModel;

    private final Timer countdownTimer;
    private SessionRecord currentRecord;

    public ActiveGamePanel(EscapeRoomContext context, Runnable onReturnToDashboard, Runnable onOpenLeaderboard) {
        this.context = context;
        this.onReturnToDashboard = onReturnToDashboard;
        this.onOpenLeaderboard = onOpenLeaderboard;

        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_PRIMARY);

        resultsBreakdownModel = new DefaultTableModel(
                new Object[]{"#", "Puzzle Title", "Status", "Attempts", "Hints Used", "Solved At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        innerCards.setOpaque(false);
        innerCards.add(buildLauncherView(), VIEW_LAUNCHER);
        innerCards.add(buildChamberView(), VIEW_CHAMBER);
        innerCards.add(buildResultsView(), VIEW_RESULTS);
        add(innerCards, BorderLayout.CENTER);

        countdownTimer = new Timer(1000, e -> onTimerTick());
        context.addChangeListener(this::refreshView);
        refreshView();
    }

    private JPanel buildLauncherView() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(AppTheme.BG_PRIMARY);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        RoundedPanel hero = new RoundedPanel(16, AppTheme.BG_CARD, AppTheme.ACCENT_PURPLE);
        hero.setTopAccentColor(AppTheme.ACCENT_PURPLE);
        hero.setLayout(new BorderLayout(16, 6));
        hero.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        hero.add(AppTheme.label("ACTIVE GAME CHAMBER", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        hero.add(AppTheme.label(
                "Select a BOOKED or ACTIVE escape room session below to enter the chamber and start the countdown.",
                AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY), BorderLayout.CENTER);

        launcherListPanel.setLayout(new BoxLayout(launcherListPanel, BoxLayout.Y_AXIS));
        launcherListPanel.setOpaque(false);

        root.add(hero, BorderLayout.NORTH);
        root.add(AppTheme.wrapTransparentScroll(launcherListPanel), BorderLayout.CENTER);
        return root;
    }

    private JPanel buildChamberView() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(AppTheme.BG_PRIMARY);
        root.setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));

        // Top HUD
        RoundedPanel hud = new RoundedPanel(16, AppTheme.BG_CARD, AppTheme.ACCENT_PURPLE);
        hud.setTopAccentColor(AppTheme.ACCENT_CYAN);
        hud.setLayout(new BorderLayout(20, 0));
        hud.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JPanel roomInfo = new JPanel();
        roomInfo.setLayout(new BoxLayout(roomInfo, BoxLayout.Y_AXIS));
        roomInfo.setOpaque(false);

        JPanel titleLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleLine.setOpaque(false);
        titleLine.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLine.add(roomTitleLabel);
        titleLine.add(difficultyBadge);

        teamMetaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roomInfo.add(titleLine);
        roomInfo.add(Box.createVerticalStrut(4));
        roomInfo.add(teamMetaLabel);

        // Center Timer Block
        RoundedPanel timerBox = new RoundedPanel(12, AppTheme.BG_INPUT, AppTheme.ACCENT_CYAN);
        timerBox.setLayout(new BoxLayout(timerBox, BoxLayout.Y_AXIS));
        timerBox.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
        JLabel timerCaption = AppTheme.label("TIME REMAINING", AppTheme.FONT_BADGE, AppTheme.TEXT_MUTED);
        timerCaption.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerBox.add(timerCaption);
        timerBox.add(timerLabel);

        // Right counters + Abandon
        JPanel hudRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 4));
        hudRight.setOpaque(false);

        JPanel solvedBox = createHudCounter("SOLVED", solvedCounterLabel);
        JPanel hintsBox = createHudCounter("HINTS", hintsCounterLabel);

        RoundedButton abandonBtn = new RoundedButton("Exit / Abandon", RoundedButton.Style.DANGER);
        abandonBtn.addActionListener(e -> handleAbandon());

        hudRight.add(solvedBox);
        hudRight.add(hintsBox);
        hudRight.add(abandonBtn);

        hud.add(roomInfo, BorderLayout.WEST);
        hud.add(timerBox, BorderLayout.CENTER);
        hud.add(hudRight, BorderLayout.EAST);

        // Stepper + Puzzle Chamber
        JPanel centerStack = new JPanel();
        centerStack.setLayout(new BoxLayout(centerStack, BoxLayout.Y_AXIS));
        centerStack.setOpaque(false);

        RoundedPanel stepperCard = new RoundedPanel(12, AppTheme.BG_SECONDARY, AppTheme.BORDER_SUBTLE);
        stepperCard.setLayout(new BorderLayout());
        stepperCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        stepperCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        stepperCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepperPanel.setOpaque(false);
        stepperCard.add(stepperPanel, BorderLayout.CENTER);

        RoundedPanel puzzleChamber = new RoundedPanel(16, AppTheme.BG_CARD, AppTheme.BORDER_STRONG);
        puzzleChamber.setTopAccentColor(AppTheme.ACCENT_PURPLE);
        puzzleChamber.setLayout(new BorderLayout(0, 14));
        puzzleChamber.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        puzzleChamber.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel puzzleHeader = new JPanel(new BorderLayout(10, 0));
        puzzleHeader.setOpaque(false);
        puzzleHeader.add(puzzleTitleLabel, BorderLayout.WEST);
        puzzleHeader.add(puzzleOrderBadge, BorderLayout.EAST);

        JPanel puzzleBody = new JPanel();
        puzzleBody.setLayout(new BoxLayout(puzzleBody, BoxLayout.Y_AXIS));
        puzzleBody.setOpaque(false);

        puzzlePromptArea.setEditable(false);
        puzzlePromptArea.setFocusable(false);
        puzzlePromptArea.setBackground(AppTheme.BG_INPUT);
        puzzlePromptArea.setForeground(AppTheme.TEXT_PRIMARY);
        puzzlePromptArea.setFont(new Font(AppTheme.FONT_BODY.getFamily(), Font.PLAIN, 15));
        puzzlePromptArea.setLineWrap(true);
        puzzlePromptArea.setWrapStyleWord(true);
        puzzlePromptArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JScrollPane promptScroll = AppTheme.wrapScroll(puzzlePromptArea);
        promptScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        promptScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));

        cluesArea.setEditable(false);
        cluesArea.setFocusable(false);
        cluesArea.setBackground(AppTheme.BG_INPUT);
        cluesArea.setForeground(AppTheme.ACCENT_CYAN);
        cluesArea.setFont(AppTheme.FONT_BODY);
        cluesArea.setLineWrap(true);
        cluesArea.setWrapStyleWord(true);
        cluesArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.ACCENT_CYAN_DIM, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        JScrollPane clueScroll = AppTheme.wrapScroll(cluesArea);
        clueScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        clueScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        puzzleBody.add(AppTheme.label("CHAMBER SCENARIO & PUZZLE BRIEFING", AppTheme.FONT_BADGE, AppTheme.TEXT_MUTED));
        puzzleBody.add(Box.createVerticalStrut(6));
        puzzleBody.add(promptScroll);
        puzzleBody.add(Box.createVerticalStrut(14));
        puzzleBody.add(AppTheme.label("DECODED HINTS & CLUES", AppTheme.FONT_BADGE, AppTheme.ACCENT_CYAN));
        puzzleBody.add(Box.createVerticalStrut(6));
        puzzleBody.add(clueScroll);

        // Answer Bar
        JPanel answerSection = new JPanel();
        answerSection.setLayout(new BoxLayout(answerSection, BoxLayout.Y_AXIS));
        answerSection.setOpaque(false);

        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);
        inputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        answerField.setPreferredSize(new Dimension(360, 44));
        answerField.setFont(new Font(AppTheme.FONT_BODY.getFamily(), Font.BOLD, 14));
        answerField.addActionListener(e -> handleSubmitAnswer());

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setOpaque(false);
        RoundedButton submitBtn = new RoundedButton("Submit Answer", RoundedButton.Style.PRIMARY);
        submitBtn.setPreferredSize(new Dimension(150, 42));
        submitBtn.addActionListener(e -> handleSubmitAnswer());

        RoundedButton hintBtn = new RoundedButton("Request Hint", RoundedButton.Style.CYAN);
        hintBtn.setPreferredSize(new Dimension(140, 42));
        hintBtn.addActionListener(e -> handleRequestHint());

        actionButtons.add(hintBtn);
        actionButtons.add(submitBtn);

        inputRow.add(answerField, BorderLayout.CENTER);
        inputRow.add(actionButtons, BorderLayout.EAST);

        feedbackBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        answerSection.add(AppTheme.label("YOUR ANSWER", AppTheme.FONT_BADGE, AppTheme.TEXT_MUTED));
        answerSection.add(Box.createVerticalStrut(6));
        answerSection.add(inputRow);
        answerSection.add(Box.createVerticalStrut(8));
        answerSection.add(feedbackBanner);

        puzzleChamber.add(puzzleHeader, BorderLayout.NORTH);
        puzzleChamber.add(puzzleBody, BorderLayout.CENTER);
        puzzleChamber.add(answerSection, BorderLayout.SOUTH);

        centerStack.add(stepperCard);
        centerStack.add(Box.createVerticalStrut(14));
        centerStack.add(puzzleChamber);

        root.add(hud, BorderLayout.NORTH);
        root.add(centerStack, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildResultsView() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(AppTheme.BG_PRIMARY);
        root.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        RoundedPanel banner = new RoundedPanel(18, AppTheme.BG_CARD, AppTheme.ACCENT_PURPLE);
        banner.setTopAccentColor(AppTheme.ACCENT_CYAN);
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        resultsHeadlineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultsSubLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        banner.add(resultsHeadlineLabel);
        banner.add(Box.createVerticalStrut(6));
        banner.add(resultsSubLabel);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 120));
        statsGrid.add(resScoreCard);
        statsGrid.add(resTimeCard);
        statsGrid.add(resSolvedCard);
        statsGrid.add(resHintsCard);

        JTable breakdownTable = new JTable(resultsBreakdownModel);
        AppTheme.styleTable(breakdownTable);

        RoundedPanel tableCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        tableCard.add(AppTheme.label("Session Puzzle Breakdown", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        tableCard.add(AppTheme.wrapScroll(breakdownTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(statsGrid, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        footer.setOpaque(false);

        RoundedButton backDashBtn = new RoundedButton("Return to Dashboard", RoundedButton.Style.PRIMARY);
        backDashBtn.setPreferredSize(new Dimension(200, 42));
        backDashBtn.addActionListener(e -> {
            currentRecord = null;
            context.setActiveSessionRecord(null);
            if (onReturnToDashboard != null) {
                onReturnToDashboard.run();
            }
        });

        RoundedButton leaderboardBtn = new RoundedButton("View Leaderboard", RoundedButton.Style.CYAN);
        leaderboardBtn.setPreferredSize(new Dimension(180, 42));
        leaderboardBtn.addActionListener(e -> {
            currentRecord = null;
            context.setActiveSessionRecord(null);
            if (onOpenLeaderboard != null) {
                onOpenLeaderboard.run();
            }
        });

        footer.add(backDashBtn);
        footer.add(leaderboardBtn);

        root.add(banner, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JPanel createHudCounter(String label, JLabel valueLabel) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel lbl = AppTheme.label(label, AppTheme.FONT_BADGE, AppTheme.TEXT_MUTED);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(lbl);
        p.add(valueLabel);
        return p;
    }

    public void openSession(SessionRecord record) {
        if (record == null) {
            refreshView();
            return;
        }
        try {
            if (record.getSession().getStatus() == SessionStatus.BOOKED) {
                context.startSession(record);
            } else {
                context.setActiveSessionRecord(record);
            }
            this.currentRecord = record;
            feedbackBanner.setText(" ");
            answerField.setText("");
            refreshView();
            answerField.requestFocusInWindow();
        } catch (InvalidUserDataException ex) {
            AppTheme.showError(this, ex.getMessage());
        }
    }

    public void refreshView() {
        SessionRecord target = currentRecord != null ? currentRecord : context.getActiveSessionRecord();
        if (target == null) {
            countdownTimer.stop();
            rebuildLauncher();
            innerLayout.show(innerCards, VIEW_LAUNCHER);
            return;
        }

        this.currentRecord = target;
        SessionStatus status = target.getSession().getStatus();

        if (status == SessionStatus.ACTIVE) {
            updateChamberUi(target);
            if (!countdownTimer.isRunning()) {
                countdownTimer.start();
            }
            innerLayout.show(innerCards, VIEW_CHAMBER);
        } else if (status == SessionStatus.ESCAPED || status == SessionStatus.TIMED_OUT || status == SessionStatus.ABANDONED) {
            countdownTimer.stop();
            updateResultsUi(target);
            innerLayout.show(innerCards, VIEW_RESULTS);
        } else {
            countdownTimer.stop();
            rebuildLauncher();
            innerLayout.show(innerCards, VIEW_LAUNCHER);
        }
    }

    private void rebuildLauncher() {
        launcherListPanel.removeAll();
        int count = 0;
        for (SessionRecord sr : context.getSessions()) {
            SessionStatus st = sr.getSession().getStatus();
            if (st != SessionStatus.BOOKED && st != SessionStatus.ACTIVE) {
                continue;
            }
            count++;
            RoundedPanel card = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
            card.setTopAccentColor(st == SessionStatus.ACTIVE ? AppTheme.ACCENT_CYAN : AppTheme.ACCENT_PURPLE);
            card.setLayout(new BorderLayout(16, 6));
            card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            info.add(AppTheme.label(
                    sr.getRoom().getName() + "  [" + sr.getRoom().getDifficulty() + "]",
                    AppTheme.FONT_SUBTITLE, AppTheme.TEXT_PRIMARY));
            info.add(Box.createVerticalStrut(4));
            info.add(AppTheme.label(
                    "Session " + sr.getSession().getSession_id()
                            + "  |  Team: " + sr.getTeam().getTeamName()
                            + "  |  Puzzles: " + sr.getSession().getProgressList().size()
                            + "  |  Duration: " + sr.getSession().getMaxDurationMinutes() + " min",
                    AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY));

            RoundedButton launchBtn = new RoundedButton(
                    st == SessionStatus.ACTIVE ? "Resume Mission" : "Start Mission",
                    st == SessionStatus.ACTIVE ? RoundedButton.Style.CYAN : RoundedButton.Style.PRIMARY);
            launchBtn.setPreferredSize(new Dimension(160, 40));
            launchBtn.addActionListener(e -> openSession(sr));

            card.add(info, BorderLayout.CENTER);
            card.add(launchBtn, BorderLayout.EAST);

            launcherListPanel.add(card);
            launcherListPanel.add(Box.createVerticalStrut(12));
        }

        if (count == 0) {
            RoundedPanel empty = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
            empty.setLayout(new GridBagLayout());
            empty.setPreferredSize(new Dimension(500, 140));
            empty.add(AppTheme.label(
                    "No BOOKED or ACTIVE sessions available. Book a new session in Game Sessions or Escape Rooms.",
                    AppTheme.FONT_BODY, AppTheme.TEXT_MUTED));
            launcherListPanel.add(empty);
        }
        launcherListPanel.revalidate();
        launcherListPanel.repaint();
    }

    private void updateChamberUi(SessionRecord record) {
        GameSession gs = record.getSession();
        roomTitleLabel.setText(record.getRoom().getName());
        difficultyBadge.setBadge(record.getRoom().getDifficulty().name(),
                AppTheme.difficultyColor(record.getRoom().getDifficulty()));
        teamMetaLabel.setText("Session " + gs.getSession_id()
                + "  |  Team: " + record.getTeam().getTeamName()
                + " (" + record.getTeam().size() + " players)");

        List<PuzzleProgress> list = gs.getProgressList();
        solvedCounterLabel.setText(gs.getPuzzlesSolved() + " / " + list.size());
        hintsCounterLabel.setText(String.valueOf(gs.getHintsUsed()));
        updateTimerLabel(gs.getRemainingSeconds());

        // Stepper badges
        stepperPanel.removeAll();
        for (PuzzleProgress pp : list) {
            String text = "#" + pp.getPuzzle().getSequenceNumber() + " " + pp.getPuzzle().getTitle()
                    + " [" + pp.getStatus().name() + "]";
            BadgeLabel step = new BadgeLabel(text, AppTheme.puzzleStatusColor(pp.getStatus()));
            stepperPanel.add(step);
        }
        stepperPanel.revalidate();
        stepperPanel.repaint();

        PuzzleProgress current = context.getCurrentUnlockedPuzzle(record);
        if (current != null) {
            Puzzle p = current.getPuzzle();
            puzzleTitleLabel.setText(p.getTitle());
            puzzleOrderBadge.setBadge("PUZZLE #" + p.getSequenceNumber() + "  |  ATTEMPTS: " + current.getAttempts(),
                    AppTheme.ACCENT_PURPLE);
            puzzlePromptArea.setText(p.getPrompt());
            puzzlePromptArea.setCaretPosition(0);

            StringBuilder cluesText = new StringBuilder();
            int used = current.getHintsUsedHere();
            if (used == 0) {
                cluesText.append("No hints requested for this puzzle yet. Click 'Request Hint' if you get stuck.");
            } else {
                for (int i = 0; i < used; i++) {
                    Clue c = p.getClueAt(i);
                    if (c != null) {
                        cluesText.append(String.format("Clue #%d (-%ds penalty): %s%n",
                                c.getOrder(), c.getTimePenaltySeconds(), c.getText()));
                    }
                }
            }
            cluesArea.setText(cluesText.toString().trim());
        }
    }

    private void updateResultsUi(SessionRecord record) {
        GameSession gs = record.getSession();
        SessionStatus st = gs.getStatus();

        if (st == SessionStatus.ESCAPED) {
            resultsHeadlineLabel.setText("MISSION ACCOMPLISHED — ESCAPED!");
            resultsHeadlineLabel.setForeground(AppTheme.COLOR_SUCCESS);
            resultsSubLabel.setText("Team '" + record.getTeam().getTeamName()
                    + "' conquered " + record.getRoom().getName() + "!");
        } else if (st == SessionStatus.TIMED_OUT) {
            resultsHeadlineLabel.setText("TIME EXPIRED — CHAMBER SEALED");
            resultsHeadlineLabel.setForeground(AppTheme.COLOR_WARNING);
            resultsSubLabel.setText("The countdown reached 00:00 in " + record.getRoom().getName() + ".");
        } else {
            resultsHeadlineLabel.setText("SESSION ABANDONED");
            resultsHeadlineLabel.setForeground(AppTheme.COLOR_ERROR);
            resultsSubLabel.setText("Team '" + record.getTeam().getTeamName() + "' exited the chamber early.");
        }

        resScoreCard.setMetric(gs.getScore() + " pts", "Session score");
        resTimeCard.setMetric(formatSeconds(record.getCompletionSeconds()), "Elapsed time");
        resSolvedCard.setMetric(gs.getPuzzlesSolved() + " / " + gs.getProgressList().size(), "Puzzles solved");
        resHintsCard.setMetric(String.valueOf(gs.getHintsUsed()), "Total hints used");

        resultsBreakdownModel.setRowCount(0);
        for (PuzzleProgress pp : gs.getProgressList()) {
            resultsBreakdownModel.addRow(new Object[]{
                    "#" + pp.getPuzzle().getSequenceNumber(),
                    pp.getPuzzle().getTitle(),
                    pp.getStatus().name(),
                    pp.getAttempts(),
                    pp.getHintsUsedHere(),
                    pp.getSolvedAt() != null ? pp.getSolvedAt().format(TIME_FMT) : "-"
            });
        }
    }

    private void handleSubmitAnswer() {
        if (currentRecord == null || currentRecord.getSession().getStatus() != SessionStatus.ACTIVE) {
            return;
        }
        try {
            boolean solved = context.submitPuzzleAnswer(currentRecord, answerField.getText());
            if (solved) {
                answerField.setText("");
                if (currentRecord.getSession().getStatus() == SessionStatus.ESCAPED) {
                    feedbackBanner.setForeground(AppTheme.COLOR_SUCCESS);
                    feedbackBanner.setText("All puzzles solved! Chamber unlocked!");
                } else {
                    feedbackBanner.setForeground(AppTheme.COLOR_SUCCESS);
                    feedbackBanner.setText("Correct answer! Next puzzle unlocked.");
                }
            } else {
                feedbackBanner.setForeground(AppTheme.COLOR_ERROR);
                feedbackBanner.setText("Incorrect answer. Review the scenario or request a hint.");
            }
        } catch (InvalidUserDataException ex) {
            feedbackBanner.setForeground(AppTheme.COLOR_ERROR);
            feedbackBanner.setText(ex.getMessage());
        }
    }

    private void handleRequestHint() {
        if (currentRecord == null || currentRecord.getSession().getStatus() != SessionStatus.ACTIVE) {
            return;
        }
        try {
            Clue clue = context.requestHint(currentRecord);
            if (clue == null) {
                feedbackBanner.setForeground(AppTheme.COLOR_WARNING);
                feedbackBanner.setText("No more clues are available for this puzzle.");
            } else {
                feedbackBanner.setForeground(AppTheme.ACCENT_CYAN);
                feedbackBanner.setText("Hint #" + clue.getOrder() + " unlocked (-" + clue.getTimePenaltySeconds() + "s penalty).");
            }
        } catch (InvalidUserDataException ex) {
            feedbackBanner.setForeground(AppTheme.COLOR_ERROR);
            feedbackBanner.setText(ex.getMessage());
        }
    }

    private void handleAbandon() {
        if (currentRecord == null) {
            return;
        }
        if (AppTheme.confirm(this, "Abandon Active Session",
                "Are you sure you want to abandon session " + currentRecord.getSession().getSession_id() + "?")) {
            context.abandonActiveSession(currentRecord);
        }
    }

    private void onTimerTick() {
        if (currentRecord == null || currentRecord.getSession().getStatus() != SessionStatus.ACTIVE) {
            countdownTimer.stop();
            return;
        }
        long remaining = currentRecord.getSession().getRemainingSeconds();
        updateTimerLabel(remaining);
        if (remaining <= 0) {
            context.timeoutSession(currentRecord);
        }
    }

    private void updateTimerLabel(long seconds) {
        timerLabel.setText(formatSeconds(seconds));
        if (seconds <= 60) {
            timerLabel.setForeground(AppTheme.COLOR_ERROR);
        } else if (seconds <= 300) {
            timerLabel.setForeground(AppTheme.COLOR_WARNING);
        } else {
            timerLabel.setForeground(AppTheme.ACCENT_CYAN);
        }
    }

    private static String formatSeconds(long totalSeconds) {
        long mins = totalSeconds / 60;
        long secs = totalSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    public void stopTimer() {
        countdownTimer.stop();
    }
}
