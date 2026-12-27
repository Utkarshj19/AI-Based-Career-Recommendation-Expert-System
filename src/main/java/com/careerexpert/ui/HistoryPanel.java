package com.careerexpert.ui;

import com.careerexpert.db.RecommendationDAO;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Extra screen : Saved Assessments (proves data is stored in SQLite)
 * ============================================================================
 */
public class HistoryPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Date / Time", "Student", "Qualification", "Top Career", "Suitability",
                    "Status", "Saved Recs"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel info = new JLabel(" ");

    public HistoryPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        add(UITheme.header("Saved Assessments",
                "Student assessments and recommendation results stored in the SQLite database"), BorderLayout.NORTH);

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        info.setFont(UITheme.SMALL);
        info.setForeground(UITheme.MUTED);
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        center.add(info, BorderLayout.NORTH);
        center.add(UITheme.scroll(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton refresh = UITheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> refresh());
        JButton home = UITheme.primaryButton("Back to Home");
        home.addActionListener(e -> frame.showScreen(MainFrame.HOME));
        add(UITheme.buttonBar(refresh, home), BorderLayout.SOUTH);
    }

    /** Reloads the table from the database. */
    public void refresh() {
        model.setRowCount(0);
        try {
            List<Object[]> rows = RecommendationDAO.loadHistory();
            for (Object[] row : rows) model.addRow(row);
            info.setText(rows.size() + " saved assessment(s). Database file: career_expert.db");
        } catch (SQLException e) {
            info.setText("Could not read the database: " + e.getMessage());
        }
    }
}
