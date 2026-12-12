package com.cpuschsim.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * Centralized visual theme, typography, and deterministic process color palette
 * for the CPU Scheduling Simulator GUI.
 */
public final class Theme {

    public static final Color BG_APP = new Color(243, 246, 250);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(15, 23, 42);
    public static final Color BG_SUBTLE = new Color(248, 250, 252);
    public static final Color BG_TABLE_HEADER = new Color(241, 245, 249);
    public static final Color BG_IDLE = new Color(226, 232, 240);

    public static final Color BORDER_LIGHT = new Color(218, 226, 237);
    public static final Color BORDER_STRONG = new Color(148, 163, 184);

    public static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color TEXT_ON_DARK = new Color(248, 250, 252);

    public static final Color ACCENT_BLUE = new Color(37, 99, 235);
    public static final Color ACCENT_TEAL = new Color(13, 148, 136);
    public static final Color ACCENT_AMBER = new Color(217, 119, 6);
    public static final Color ACCENT_RED = new Color(220, 38, 38);
    public static final Color ACCENT_EMERALD = new Color(5, 150, 105);
    public static final Color HIGHLIGHT_BEST_BG = new Color(220, 252, 231);
    public static final Color HIGHLIGHT_ROW_BG = new Color(219, 234, 254);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_CARD_TITLE = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_KPI_VALUE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private static final Color[] PROCESS_PALETTE = {
            new Color(59, 130, 246),   // Blue
            new Color(16, 185, 129),   // Emerald
            new Color(245, 158, 11),   // Amber
            new Color(139, 92, 246),   // Violet
            new Color(236, 72, 153),   // Pink
            new Color(14, 165, 233),   // Sky
            new Color(249, 115, 22),   // Orange
            new Color(20, 184, 166),   // Teal
            new Color(99, 102, 241),   // Indigo
            new Color(239, 68, 68)     // Coral Red
    };

    private Theme() {
        // Utility class
    }

    /**
     * Returns a consistent color for a given Process ID across all charts.
     */
    public static Color colorForPid(String pid) {
        if (pid == null || "IDLE".equalsIgnoreCase(pid)) {
            return BG_IDLE;
        }
        int bucket = Math.floorMod(pid.toUpperCase().hashCode(), PROCESS_PALETTE.length);
        // Extract trailing digits if present (e.g., P1 -> 1) for sequential colors
        String digits = pid.replaceAll("\\D+", "");
        if (!digits.isEmpty()) {
            try {
                int num = Integer.parseInt(digits);
                if (num > 0) {
                    return PROCESS_PALETTE[(num - 1) % PROCESS_PALETTE.length];
                }
            } catch (NumberFormatException ignored) {
                // Fall back to hash
            }
        }
        return PROCESS_PALETTE[bucket];
    }

    /**
     * Picks high-contrast foreground text color for the given fill color.
     */
    public static Color contrastTextFor(Color background) {
        double luminance = (0.299 * background.getRed()
                + 0.587 * background.getGreen()
                + 0.114 * background.getBlue()) / 255.0;
        return luminance > 0.62 ? TEXT_PRIMARY : Color.WHITE;
    }

    /**
     * Creates a styled card container panel with consistent borders and padding.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(BG_CARD);
        Border line = BorderFactory.createLineBorder(BORDER_LIGHT, 1, true);
        Border pad = BorderFactory.createEmptyBorder(12, 12, 12, 12);
        panel.setBorder(BorderFactory.createCompoundBorder(line, pad));
        return panel;
    }
}

