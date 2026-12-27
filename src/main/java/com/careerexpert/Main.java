package com.careerexpert;

import com.careerexpert.ai.KnowledgeBase;
import com.careerexpert.db.DatabaseManager;
import com.careerexpert.db.KnowledgeBaseLoader;
import com.careerexpert.ui.MainFrame;

import javax.swing.JOptionPane;
import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * AI-Based Career Recommendation Expert System
 * MCA Artificial Intelligence Minor Project
 *
 *   Kartik Kumar    - 992510170028  (AI engine: package com.careerexpert.ai)
 *   Utkarsh Jaiswal - 992510170018  (UI, database, integration: packages ui, db, test)
 *
 * Start-up sequence:
 *   1. Create the SQLite database and tables (first launch inserts the career data and rules)
 *   2. Load the knowledge base FROM the database
 *   3. Open the Swing main window
 */
public class Main {

    public static void main(String[] args) {
        try {
            // Cross-platform look and feel so colours look the same on Windows, macOS and Linux
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine if this fails
        }
        // Readable text on the suitability bars (white on the filled part, dark on the empty part)
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
        UIManager.put("ProgressBar.selectionBackground", new Color(33, 37, 41));

        final KnowledgeBase kb;
        try {
            DatabaseManager.initialize();
            kb = KnowledgeBaseLoader.load();
            System.out.println("Database ready (" + DatabaseManager.DB_FILE + "). Knowledge base loaded: "
                    + kb.getCareers().size() + " careers, " + kb.getRules().size() + " rules.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "The application could not start because the database failed to load:\n\n"
                            + e.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        SwingUtilities.invokeLater(() -> new MainFrame(kb).setVisible(true));
    }
}
