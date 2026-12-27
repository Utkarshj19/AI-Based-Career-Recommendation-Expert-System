package com.careerexpert.ui;

import com.careerexpert.ai.AgentResult;
import com.careerexpert.ai.CareerRecommendation;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Screen 4     : Results
 * ============================================================================
 *
 * Top    : ranked table (rank, career, suitability %, logical status)
 * Bottom : details of the selected career - description, score breakdown,
 *          matched skills, missing skills, reason and skills to learn.
 */
public class ResultsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Rank", "Career", "Suitability", "Logical Status (from inference)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextArea details = UITheme.textArea(false);
    private final JLabel summary = new JLabel(" ");
    private List<CareerRecommendation> recommendations = new ArrayList<>();

    public ResultsPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        add(UITheme.header("Career Recommendation Results",
                "Careers ranked by suitability. Select a row to see full details."), BorderLayout.NORTH);

        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(280);
        table.getColumnModel().getColumn(2).setCellRenderer(new PercentRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetails(table.getSelectedRow());
        });

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BACKGROUND);
        summary.setFont(UITheme.SUBHEADING);
        summary.setForeground(UITheme.PRIMARY);
        summary.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        tablePanel.add(summary, BorderLayout.NORTH);
        tablePanel.add(UITheme.scroll(table), BorderLayout.CENTER);

        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBackground(UITheme.CARD);
        detailPanel.setBorder(UITheme.section("Career Details"));
        detailPanel.add(UITheme.scroll(details), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, detailPanel);
        split.setResizeWeight(0.4);
        split.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        split.setBackground(UITheme.BACKGROUND);
        add(split, BorderLayout.CENTER);

        JButton reasoning = UITheme.accentButton("View AI Reasoning");
        reasoning.addActionListener(e -> frame.showScreen(MainFrame.REASONING));
        JButton pipeline = UITheme.primaryButton("Back to AI Pipeline");
        pipeline.addActionListener(e -> frame.showScreen(MainFrame.INFERENCE));
        JButton again = UITheme.secondaryButton("New Assessment");
        again.addActionListener(e -> frame.startNewAssessment());
        JButton home = UITheme.secondaryButton("Home");
        home.addActionListener(e -> frame.showScreen(MainFrame.HOME));
        add(UITheme.buttonBar(home, again, pipeline, reasoning), BorderLayout.SOUTH);
    }

    public void showResult(AgentResult r) {
        recommendations = r.getRecommendations();
        model.setRowCount(0);
        for (CareerRecommendation c : recommendations) {
            model.addRow(new Object[]{"#" + c.getRank(), c.getCareer().getName(), c.getScore(), c.getStatus()});
        }
        if (recommendations.isEmpty()) {
            summary.setText("No recommendations could be generated.");
            details.setText("");
        } else {
            summary.setText("Recommendations for " + r.getProfile().getName()
                    + "  (" + recommendations.size() + " careers, best match: "
                    + recommendations.get(0).getCareer().getName() + ")");
            table.setRowSelectionInterval(0, 0);
            showDetails(0);
        }
    }

    private void showDetails(int row) {
        if (row < 0 || row >= recommendations.size()) return;
        CareerRecommendation c = recommendations.get(row);
        StringBuilder sb = new StringBuilder();
        sb.append(c.getCareer().getName().toUpperCase()).append("   -   Suitability: ")
                .append(c.getScore()).append("%   -   ").append(c.getStatus()).append("\n\n");
        sb.append("CAREER DESCRIPTION\n").append(c.getCareer().getDescription()).append("\n\n");
        sb.append("SCORE BREAKDOWN (calculated from matched criteria)\n").append(c.scoreBreakdown()).append("\n\n");
        sb.append("MATCHED SKILLS\n").append(list(c.getMatchedSkills())).append("\n\n");
        sb.append("MISSING SKILLS\n").append(list(c.getMissingSkills())).append("\n\n");
        sb.append("EDUCATIONAL REQUIREMENT\n").append(c.getCareer().getEducationRequirement()).append("\n\n");
        sb.append("REASON FOR RECOMMENDATION\n").append(c.getReason()).append("\n\n");
        sb.append("SKILLS YOU SHOULD LEARN\n");
        for (String s : c.getSkillsToLearn()) sb.append("  - ").append(s).append("\n");
        details.setText(sb.toString());
        details.setCaretPosition(0);
    }

    private String list(List<String> items) {
        return items.isEmpty() ? "  (none)" : "  " + String.join(", ", items);
    }

    /** Draws the suitability value as a coloured progress bar. */
    private static class PercentRenderer extends DefaultTableCellRenderer {
        private final JProgressBar bar = new JProgressBar(0, 100);

        PercentRenderer() {
            bar.setStringPainted(true);
            bar.setBorderPainted(false);
            bar.setFont(UITheme.SUBHEADING);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus,
                                                       int row, int col) {
            int v = (Integer) value;
            bar.setValue(v);
            bar.setString(v + "%");
            bar.setForeground(v >= 70 ? UITheme.ACCENT : v >= 45 ? new Color(214, 150, 20) : new Color(190, 70, 60));
            bar.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            return bar;
        }
    }

    /** Colours the status text by its strength. */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus,
                                                       int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            String s = String.valueOf(value);
            if (s.equals(CareerRecommendation.STATUS_STRONG)) c.setForeground(new Color(0, 120, 70));
            else if (s.equals(CareerRecommendation.STATUS_RECOMMENDED)) c.setForeground(UITheme.PRIMARY_LIGHT);
            else if (s.equals(CareerRecommendation.STATUS_SUITABLE)) c.setForeground(new Color(170, 110, 0));
            else c.setForeground(UITheme.MUTED);
            c.setFont(UITheme.SUBHEADING);
            return c;
        }
    }
}
