package com.careerexpert.ui;

import com.careerexpert.ai.AgentResult;
import com.careerexpert.ai.CareerRecommendation;
import com.careerexpert.ai.InferenceStep;
import com.careerexpert.ai.Predicate;
import com.careerexpert.ai.RuleEvaluation;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Screen 3     : AI Career Recommendation (what the AI engine just did)
 * ============================================================================
 *
 * Shows the six stages that run after "Recommend Career" is clicked:
 *   1. convert input to facts   2. pass facts to the KB   3. apply logical rules
 *   4. forward chaining         5. suitability scores     6. recommendations
 */
public class InferencePanel extends JPanel {

    private final JTextArea[] stageText = new JTextArea[6];
    private final JLabel dbLabel = new JLabel(" ");
    private final JLabel agentLabel = new JLabel(" ");

    private static final String[] STAGE_TITLES = {
            "1. Convert student input into FOL facts",
            "2. Pass facts to the knowledge base (TELL)",
            "3. Apply logical rules",
            "4. Execute forward chaining",
            "5. Calculate career suitability scores",
            "6. Generate career recommendations"
    };

    public InferencePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        add(UITheme.header("AI Career Recommendation",
                "The knowledge-based agent has processed the assessment. Each stage of the AI pipeline is shown below."),
                BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 2, 12, 12));
        grid.setBackground(UITheme.BACKGROUND);
        grid.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        for (int i = 0; i < 6; i++) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(UITheme.CARD);
            card.setBorder(UITheme.section(STAGE_TITLES[i]));
            stageText[i] = UITheme.textArea(true);
            stageText[i].setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            card.add(UITheme.scroll(stageText[i]), BorderLayout.CENTER);
            grid.add(card);
        }
        add(grid, BorderLayout.CENTER);

        JButton results = UITheme.accentButton("View Results");
        results.addActionListener(e -> frame.showScreen(MainFrame.RESULTS));
        JButton reasoning = UITheme.primaryButton("View AI Reasoning");
        reasoning.addActionListener(e -> frame.showScreen(MainFrame.REASONING));
        JButton again = UITheme.secondaryButton("New Assessment");
        again.addActionListener(e -> frame.startNewAssessment());

        JPanel status = new JPanel(new GridLayout(2, 1));
        status.setBackground(UITheme.BACKGROUND);
        status.setBorder(BorderFactory.createEmptyBorder(4, 18, 0, 0));
        agentLabel.setFont(UITheme.SMALL);
        agentLabel.setForeground(UITheme.PRIMARY);
        dbLabel.setFont(UITheme.SMALL);
        status.add(agentLabel);
        status.add(dbLabel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UITheme.BACKGROUND);
        bottom.add(status, BorderLayout.CENTER);
        bottom.add(UITheme.buttonBar(again, reasoning, results), BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Fills the six stage cards from the agent's result. */
    public void showResult(AgentResult r, String dbStatus) {
        String s = r.getStudentConstant();

        // 1. Facts
        StringBuilder sb = new StringBuilder("Student constant: " + s + "\n");
        sb.append(r.getStudentFacts().size()).append(" facts created:\n");
        for (Predicate p : r.getStudentFacts()) sb.append("  ").append(p).append("\n");
        stageText[0].setText(sb.toString());

        // 2. Knowledge base
        int total = r.getBackgroundFacts().size() + r.getStudentFacts().size();
        stageText[1].setText("Knowledge base loaded from SQLite:\n"
                + "  Rules             : " + r.getRules().size() + "\n"
                + "  Background facts  : " + r.getBackgroundFacts().size() + "\n"
                + "  Student facts     : " + r.getStudentFacts().size() + "\n"
                + "  Working memory    : " + total + " facts before inference\n\n"
                + "Example background facts:\n"
                + "  " + sample(r, "ProgrammingLanguage") + "\n"
                + "  " + sample(r, "ComputingDegree") + "\n"
                + "  " + sample(r, "AcceptsBackground"));

        // 3. Rules
        StringBuilder rb = new StringBuilder();
        rb.append("Rules checked : ").append(r.getRules().size()).append("\n");
        rb.append("Rules fired   : ").append(r.getFiredRuleCount()).append("\n\n");
        rb.append("Triggered rules:\n");
        for (RuleEvaluation e : r.getRuleEvaluations()) {
            if (e.isFired()) {
                rb.append("  ").append(e.getRule().getId()).append(" -> ")
                        .append(String.join(", ", e.getConclusions())).append("\n");
            }
        }
        stageText[2].setText(rb.toString());

        // 4. Forward chaining
        StringBuilder fc = new StringBuilder();
        fc.append("Iterations    : ").append(r.getIterations())
                .append(" (the last one derives nothing new = fixed point)\n");
        fc.append("Facts derived : ").append(r.getSteps().size()).append("\n\n");
        for (InferenceStep st : r.getSteps()) {
            fc.append("  [it ").append(st.getIteration()).append("] ").append(st.getRule().getId())
                    .append(" => ").append(st.getDerivedFact()).append("\n");
        }
        stageText[3].setText(fc.toString());

        // 5. Scores
        StringBuilder sc = new StringBuilder("Score = Skills(50) + Interests(20) + Education(10)\n"
                + "        + Problem solving(10) + Preferred domain(10)\n\n");
        for (CareerRecommendation c : r.getRecommendations()) {
            sc.append(String.format("  %-22s %3d%%%n", c.getCareer().getName(), c.getScore()));
        }
        stageText[4].setText(sc.toString());

        // 6. Recommendations
        StringBuilder rc = new StringBuilder();
        rc.append(r.getRecommendations().size()).append(" careers recommended, ranked by suitability:\n\n");
        for (CareerRecommendation c : r.getRecommendations()) {
            rc.append("  #").append(c.getRank()).append(" ").append(c.getCareer().getName())
                    .append(" - ").append(c.getScore()).append("% - ").append(c.getStatus()).append("\n");
        }
        stageText[5].setText(rc.toString());

        for (JTextArea ta : stageText) ta.setCaretPosition(0);

        agentLabel.setText("Agent cycle completed: PERCEIVE -> TELL -> REASON -> ASK -> ACT -> EXPLAIN");
        dbLabel.setText(dbStatus);
        dbLabel.setForeground(dbStatus.startsWith("WARNING") ? new Color(180, 40, 40) : UITheme.ACCENT);
    }

    private String sample(AgentResult r, String predicateName) {
        for (Predicate p : r.getBackgroundFacts()) {
            if (p.getName().equals(predicateName)) return p.toString();
        }
        return "-";
    }
}
