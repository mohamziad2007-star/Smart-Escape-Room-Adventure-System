package gui.theme;

import enums.BookingStatus;
import enums.Difficulty;
import enums.PuzzleStatus;
import enums.Role;
import enums.SessionStatus;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Centralized dark-gaming visual identity and Swing styling utilities.
 */
public final class AppTheme {
    public static final Color BG_PRIMARY = new Color(0x10, 0x11, 0x16); // #101116
    public static final Color BG_SECONDARY = new Color(0x19, 0x1B, 0x23); // #191B23
    public static final Color BG_CARD = new Color(0x22, 0x25, 0x30); // #222530
    public static final Color BG_CARD_ALT = new Color(0x28, 0x2C, 0x3A);
    public static final Color BG_INPUT = new Color(0x14, 0x16, 0x1E);
    public static final Color BORDER_SUBTLE = new Color(0x32, 0x36, 0x46);
    public static final Color BORDER_STRONG = new Color(0x45, 0x4B, 0x62);

    public static final Color ACCENT_PURPLE = new Color(0x8B, 0x5C, 0xF6); // #8B5CF6
    public static final Color ACCENT_PURPLE_HOVER = new Color(0x9F, 0x7A, 0xFA);
    public static final Color ACCENT_CYAN = new Color(0x22, 0xD3, 0xEE); // #22D3EE
    public static final Color ACCENT_CYAN_DIM = new Color(0x16, 0x4E, 0x63);

    public static final Color TEXT_PRIMARY = new Color(0xF8, 0xFA, 0xFC);
    public static final Color TEXT_SECONDARY = new Color(0xCB, 0xD5, 0xE1);
    public static final Color TEXT_MUTED = new Color(0x88, 0x92, 0xA6);

    public static final Color COLOR_SUCCESS = new Color(0x22, 0xC5, 0x5E);
    public static final Color COLOR_WARNING = new Color(0xF5, 0x9E, 0x0B);
    public static final Color COLOR_ERROR = new Color(0xEF, 0x44, 0x44);

    public static final Color GOLD = new Color(0xFA, 0xCC, 0x15);
    public static final Color SILVER = new Color(0xCB, 0xD5, 0xE1);
    public static final Color BRONZE = new Color(0xEA, 0x8C, 0x55);

    private static final String UI_FONT_NAME = resolveFont("Segoe UI", "SansSerif");
    private static final String MONO_FONT_NAME = resolveFont("Consolas", "Monospaced");

    public static final Font FONT_HERO = new Font(UI_FONT_NAME, Font.BOLD, 28);
    public static final Font FONT_TITLE = new Font(UI_FONT_NAME, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font(UI_FONT_NAME, Font.BOLD, 16);
    public static final Font FONT_SECTION = new Font(UI_FONT_NAME, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(UI_FONT_NAME, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(UI_FONT_NAME, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(UI_FONT_NAME, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(UI_FONT_NAME, Font.BOLD, 12);
    public static final Font FONT_BADGE = new Font(UI_FONT_NAME, Font.BOLD, 11);
    public static final Font FONT_MONO = new Font(MONO_FONT_NAME, Font.PLAIN, 12);
    public static final Font FONT_TIMER = new Font(MONO_FONT_NAME, Font.BOLD, 38);

    private AppTheme() {
    }

    private static String resolveFont(String preferred, String fallback) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String name : available) {
            if (name.equalsIgnoreCase(preferred)) {
                return name;
            }
        }
        return fallback;
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    public static Color difficultyColor(Difficulty difficulty) {
        if (difficulty == null) {
            return ACCENT_CYAN;
        }
        switch (difficulty) {
            case EASY:
                return COLOR_SUCCESS;
            case MEDIUM:
                return COLOR_WARNING;
            case HARD:
                return COLOR_ERROR;
            default:
                return ACCENT_CYAN;
        }
    }

    public static Color sessionStatusColor(SessionStatus status) {
        if (status == null) {
            return TEXT_MUTED;
        }
        switch (status) {
            case ACTIVE:
                return ACCENT_CYAN;
            case ESCAPED:
                return COLOR_SUCCESS;
            case BOOKED:
                return ACCENT_PURPLE;
            case TIMED_OUT:
                return COLOR_WARNING;
            case ABANDONED:
                return COLOR_ERROR;
            default:
                return TEXT_MUTED;
        }
    }

    public static Color puzzleStatusColor(PuzzleStatus status) {
        if (status == null) {
            return TEXT_MUTED;
        }
        switch (status) {
            case SOLVED:
                return COLOR_SUCCESS;
            case UNLOCKED:
                return ACCENT_CYAN;
            case LOCKED:
            default:
                return TEXT_MUTED;
        }
    }

    public static Color bookingStatusColor(BookingStatus status) {
        if (status == null) {
            return TEXT_MUTED;
        }
        switch (status) {
            case CONFIRMED:
                return ACCENT_CYAN;
            case COMPLETED:
                return COLOR_SUCCESS;
            case CANCELLED:
                return COLOR_ERROR;
            case NO_SHOW:
                return COLOR_WARNING;
            default:
                return TEXT_MUTED;
        }
    }

    public static Color roleColor(Role role) {
        if (role == null) {
            return TEXT_MUTED;
        }
        switch (role) {
            case ADMIN:
                return ACCENT_PURPLE;
            case STAFF:
                return ACCENT_CYAN;
            case PLAYER:
            default:
                return COLOR_SUCCESS;
        }
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_SUBTLE);
        table.setSelectionBackground(withAlpha(ACCENT_PURPLE, 75));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(10, 0));

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_SECONDARY);
        header.setForeground(TEXT_SECONDARY);
        header.setFont(FONT_SMALL_BOLD);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    comp.setBackground(withAlpha(ACCENT_PURPLE, 75));
                    comp.setForeground(TEXT_PRIMARY);
                } else {
                    comp.setBackground(row % 2 == 0 ? BG_CARD : BG_CARD_ALT);
                    comp.setForeground(TEXT_PRIMARY);
                }
                return comp;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static JScrollPane wrapScroll(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBackground(BG_CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static JScrollPane wrapTransparentScroll(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(BG_PRIMARY);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(BG_INPUT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(FONT_BODY);
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    public static void styleTextArea(JTextArea area) {
        area.setBackground(BG_INPUT);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(ACCENT_CYAN);
        area.setFont(FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        Border line = BorderFactory.createLineBorder(BORDER_SUBTLE, 1);
        Border pad = BorderFactory.createEmptyBorder(8, 10, 8, 10);
        area.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    public static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation / Action Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
