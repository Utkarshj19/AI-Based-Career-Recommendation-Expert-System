package com.careerexpert.ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Screen 6     : About Us
 * ============================================================================
 */
public class AboutPanel extends JPanel {

    public AboutPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        add(UITheme.header("About Us", "AI-Based Career Recommendation Expert System - MCA AI Minor Project"),
                BorderLayout.NORTH);

        JPanel members = new JPanel(new GridLayout(1, 2, 24, 0));
        members.setOpaque(false);
        members.add(memberCard("Kartik Kumar", "992510170028",
                "AI Engine",
                new String[]{"Knowledge base", "First Order Logic", "Knowledge-based agent", "Logical rules",
                        "Forward-chaining inference engine", "Expert system",
                        "Career recommendation logic"},
                "Package: com.careerexpert.ai"));
        members.add(memberCard("Utkarsh Jaiswal", "992510170018",
                "Interface, Database & Integration",
                new String[]{"Java Swing interface", "Student assessment form", "SQLite database",
                        "JDBC connectivity", "Results screen", "AI reasoning explanation interface",
                        "Integration and testing"},
                "Packages: ui, db, test (com.careerexpert)"));

        JLabel tech = new JLabel("Technology: Core Java 17  |  Java Swing  |  SQLite  |  JDBC  |  Maven (SQLite driver only)",
                SwingConstants.CENTER);
        tech.setFont(UITheme.SMALL);
        tech.setForeground(UITheme.MUTED);
        tech.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(members, BorderLayout.CENTER);
        content.add(tech, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.add(content);
        add(wrapper, BorderLayout.CENTER);

        JButton home = UITheme.primaryButton("Back to Home");
        home.addActionListener(e -> frame.showScreen(MainFrame.HOME));
        add(UITheme.buttonBar(home), BorderLayout.SOUTH);
    }

    private JPanel memberCard(String name, String roll, String role, String[] tasks, String pkg) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.CARD);
        card.setPreferredSize(new Dimension(380, 330));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 1, 1, 1, UITheme.PRIMARY),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)));

        JLabel n = new JLabel(name);
        n.setFont(UITheme.HEADING);
        n.setForeground(UITheme.PRIMARY);
        JLabel r = new JLabel("Roll Number: " + roll);
        r.setFont(UITheme.SUBHEADING);
        r.setForeground(UITheme.TEXT);
        JLabel ro = new JLabel(role);
        ro.setFont(UITheme.BODY);
        ro.setForeground(UITheme.ACCENT);
        ro.setBorder(BorderFactory.createEmptyBorder(6, 0, 10, 0));

        card.add(n);
        card.add(r);
        card.add(ro);
        JLabel resp = new JLabel("Responsible for:");
        resp.setFont(UITheme.SUBHEADING);
        card.add(resp);
        for (String t : tasks) {
            JLabel l = new JLabel("  -  " + t);
            l.setFont(UITheme.BODY);
            l.setForeground(UITheme.TEXT);
            card.add(l);
        }
        JLabel p = new JLabel(pkg);
        p.setFont(UITheme.SMALL);
        p.setForeground(new Color(120, 120, 120));
        p.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        card.add(p);

        for (Component c : card.getComponents()) {
            ((JLabel) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return card;
    }
}
