package com.careerexpert.ui;

import com.careerexpert.ai.AgentResult;
import com.careerexpert.ai.CareerAgent;
import com.careerexpert.ai.KnowledgeBase;
import com.careerexpert.db.RecommendationDAO;
import com.careerexpert.db.StudentDAO;
import com.careerexpert.model.StudentProfile;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.sql.SQLException;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Topic        : Main window + integration of UI, AI engine and database
 * ============================================================================
 *
 * Uses a CardLayout to switch between the screens:
 *   HOME -> ASSESSMENT -> INFERENCE (AI Career Recommendation) -> RESULTS -> REASONING
 *   plus ABOUT and HISTORY (saved assessments).
 */
public class MainFrame extends JFrame {

    public static final String HOME = "home";
    public static final String ASSESSMENT = "assessment";
    public static final String INFERENCE = "inference";
    public static final String RESULTS = "results";
    public static final String REASONING = "reasoning";
    public static final String ABOUT = "about";
    public static final String HISTORY = "history";

    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(cards);

    private final CareerAgent agent;
    private final AssessmentPanel assessmentPanel;
    private final InferencePanel inferencePanel;
    private final ResultsPanel resultsPanel;
    private final ReasoningPanel reasoningPanel;
    private final HistoryPanel historyPanel;

    public MainFrame(KnowledgeBase kb) {
        super("AI-Based Career Recommendation Expert System");
        this.agent = new CareerAgent(kb);

        assessmentPanel = new AssessmentPanel(this);
        inferencePanel = new InferencePanel(this);
        resultsPanel = new ResultsPanel(this);
        reasoningPanel = new ReasoningPanel(this);
        historyPanel = new HistoryPanel(this);

        container.add(new HomePanel(this), HOME);
        container.add(assessmentPanel, ASSESSMENT);
        container.add(inferencePanel, INFERENCE);
        container.add(resultsPanel, RESULTS);
        container.add(reasoningPanel, REASONING);
        container.add(new AboutPanel(this), ABOUT);
        container.add(historyPanel, HISTORY);

        setContentPane(container);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setSize(1150, 780);
        setLocationRelativeTo(null);
        showScreen(HOME);
    }

    /** Switches to another screen. */
    public void showScreen(String name) {
        if (HISTORY.equals(name)) {
            historyPanel.refresh();   // always show the latest saved data
        }
        cards.show(container, name);
    }

    /** Opens a fresh assessment form. */
    public void startNewAssessment() {
        assessmentPanel.clearForm();
        showScreen(ASSESSMENT);
    }

    /**
     * Called when the user clicks "Recommend Career".
     * 1. The knowledge-based agent reasons about the student.
     * 2. The assessment and the results are saved in SQLite.
     * 3. The AI Career Recommendation screen shows what happened.
     */
    public void runRecommendation(StudentProfile profile) {
        AgentResult result;
        try {
            result = agent.run(profile);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "The inference engine reported an error:\n" + ex.getMessage(),
                    "AI Engine Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String dbStatus;
        try {
            int studentId = StudentDAO.saveStudent(profile);
            RecommendationDAO.saveRecommendations(studentId, result.getRecommendations());
            dbStatus = "Assessment saved in SQLite as student #" + studentId + " with "
                    + result.getRecommendations().size() + " recommendation rows.";
        } catch (SQLException ex) {
            dbStatus = "WARNING: results could not be saved to the database (" + ex.getMessage() + ")";
            JOptionPane.showMessageDialog(this, "Recommendations were generated, but saving failed:\n"
                    + ex.getMessage(), "Database Error", JOptionPane.WARNING_MESSAGE);
        }

        inferencePanel.showResult(result, dbStatus);
        resultsPanel.showResult(result);
        reasoningPanel.showResult(result);
        showScreen(INFERENCE);
    }
}
