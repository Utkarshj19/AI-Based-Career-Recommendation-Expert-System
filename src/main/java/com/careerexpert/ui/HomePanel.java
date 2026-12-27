package com.careerexpert.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Screen 1     : Home Page
 * ============================================================================
 */
public class HomePanel extends JPanel {

    public HomePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        // Centre card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(30, 50, 30, 50)));

        JLabel tag = center(new JLabel("MCA Artificial Intelligence Minor Project"));
        tag.setFont(UITheme.SUBHEADING);
        tag.setForeground(UITheme.ACCENT);

        JLabel title = center(new JLabel("AI-Based Career Recommendation Expert System"));
        title.setFont(UITheme.TITLE);
        title.setForeground(UITheme.PRIMARY);

        JLabel intro = center(new JLabel("<html><div style='text-align:center; width:560px'>"
                + "This expert system collects your skills, interests and education, converts them into "
                + "<b>First Order Logic facts</b>, and uses a <b>knowledge-based agent</b> with a "
                + "<b>forward-chaining inference engine</b> to recommend suitable careers. "
                + "Every recommendation comes with a step-by-step explanation of the reasoning."
                + "</div></html>"));
        intro.setFont(UITheme.BODY);
        intro.setForeground(UITheme.TEXT);
        intro.setHorizontalAlignment(SwingConstants.CENTER);

        // AI concepts row
        JPanel concepts = new JPanel(new GridLayout(1, 4, 10, 0));
        concepts.setOpaque(false);
        concepts.add(chip("Knowledge-Based Agent"));
        concepts.add(chip("First Order Logic"));
        concepts.add(chip("Logical Inference"));
        concepts.add(chip("Expert System"));
        concepts.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Buttons
        JButton start = UITheme.accentButton("Start Recommendation");
        start.addActionListener(e -> frame.startNewAssessment());
        JButton history = UITheme.primaryButton("Saved Assessments");
        history.addActionListener(e -> frame.showScreen(MainFrame.HISTORY));
        JButton about = UITheme.primaryButton("About Us");
        about.addActionListener(e -> frame.showScreen(MainFrame.ABOUT));
        JButton exit = UITheme.secondaryButton("Exit");
        exit.addActionListener(e -> System.exit(0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(start);
        buttons.add(history);
        buttons.add(about);
        buttons.add(exit);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Students
        JPanel team = new JPanel(new GridLayout(1, 2, 20, 0));
        team.setOpaque(false);
        team.add(student("Kartik Kumar", "992510170028"));
        team.add(student("Utkarsh Jaiswal", "992510170018"));
        team.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel submitted = center(new JLabel("Submitted by"));
        submitted.setFont(UITheme.SMALL);
        submitted.setForeground(UITheme.MUTED);

        card.add(tag);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(18));
        card.add(intro);
        card.add(Box.createVerticalStrut(20));
        card.add(concepts);
        card.add(Box.createVerticalStrut(26));
        card.add(buttons);
        card.add(Box.createVerticalStrut(30));
        card.add(submitted);
        card.add(Box.createVerticalStrut(8));
        card.add(team);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);
    }

    private JLabel center(JLabel l) {
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JLabel chip(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(UITheme.SMALL);
        l.setOpaque(true);
        l.setBackground(new Color(230, 238, 250));
        l.setForeground(UITheme.PRIMARY);
        l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return l;
    }

    private JPanel student(String name, String roll) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(new Color(247, 249, 252));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        JLabel n = new JLabel(name, SwingConstants.CENTER);
        n.setFont(UITheme.SUBHEADING);
        n.setForeground(UITheme.TEXT);
        JLabel r = new JLabel("Roll No: " + roll, SwingConstants.CENTER);
        r.setFont(UITheme.BODY);
        r.setForeground(UITheme.MUTED);
        p.add(n);
        p.add(r);
        return p;
    }
}
