package com.careerexpert.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Topic        : Java Swing - shared colours, fonts and small component helpers
 * ============================================================================
 * Keeping all styling in one class gives every screen the same look.
 */
public final class UITheme {

    private UITheme() { }

    // Colours
    public static final Color PRIMARY = new Color(30, 64, 120);      // dark blue
    public static final Color PRIMARY_LIGHT = new Color(52, 101, 164);
    public static final Color ACCENT = new Color(0, 128, 96);        // green
    public static final Color BACKGROUND = new Color(244, 246, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(33, 37, 41);
    public static final Color MUTED = new Color(100, 108, 120);
    public static final Color SUCCESS_BG = new Color(222, 245, 232);
    public static final Color FAIL_BG = new Color(253, 232, 232);
    public static final Color BORDER = new Color(210, 216, 226);

    // Fonts
    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 26);
    public static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    public static final Font SUBHEADING = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    /** Standard coloured button. */
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(SUBHEADING);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return b;
    }

    public static JButton primaryButton(String text) { return button(text, PRIMARY); }
    public static JButton accentButton(String text) { return button(text, ACCENT); }
    public static JButton secondaryButton(String text) { return button(text, MUTED); }

    /** Blue header bar used at the top of every screen. */
    public static JPanel header(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel t = new JLabel(title);
        t.setFont(HEADING);
        t.setForeground(Color.WHITE);
        p.add(t, BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(SMALL);
            s.setForeground(new Color(210, 222, 240));
            p.add(s, BorderLayout.SOUTH);
        }
        return p;
    }

    /** Row of buttons aligned to the right, used at the bottom of screens. */
    public static JPanel buttonBar(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        p.setBackground(BACKGROUND);
        for (JButton b : buttons) p.add(b);
        return p;
    }

    /** Titled white section border. */
    public static Border section(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), " " + title + " ");
        tb.setTitleFont(SUBHEADING);
        tb.setTitleColor(PRIMARY);
        return BorderFactory.createCompoundBorder(tb, BorderFactory.createEmptyBorder(6, 8, 8, 8));
    }

    /** Read-only, word-wrapped text area. */
    public static JTextArea textArea(boolean monospaced) {
        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(monospaced ? MONO : BODY);
        ta.setForeground(TEXT);
        ta.setMargin(new Insets(10, 12, 10, 12));
        return ta;
    }

    /** Scroll pane with a light border. */
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Applies consistent styling to a JTable. */
    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(28);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(204, 222, 245));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        JTableHeader h = table.getTableHeader();
        h.setFont(SUBHEADING);
        h.setBackground(new Color(225, 232, 243));
        h.setForeground(PRIMARY);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 32));
        h.setReorderingAllowed(false);
    }
}
