package com.careerexpert.ui;

import com.careerexpert.ai.AgentResult;
import com.careerexpert.ai.CareerRecommendation;
import com.careerexpert.ai.InferenceStep;
import com.careerexpert.ai.Predicate;
import com.careerexpert.ai.Rule;
import com.careerexpert.ai.RuleEvaluation;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Screen 5     : AI Reasoning Explanation
 * ============================================================================
 *
 * Shows how the system reached its decision, in five tabs:
 *   1. Student facts (and the agent cycle)
 *   2. Knowledge base rules (with a Triggered column)
 *   3. Forward-chaining trace (iteration by iteration, with substitutions)
 *   4. Rule evaluation - satisfied / NOT satisfied conditions for every rule
 *   5. Conclusions derived by the inference engine + final recommendations
 */
public class ReasoningPanel extends JPanel {

    private final JTextArea factsText = UITheme.textArea(true);
    private final JTextArea traceText = UITheme.textArea(true);
    private final JTextArea evalText = UITheme.textArea(true);
    private final JTextArea conclusionText = UITheme.textArea(true);
    private final DefaultTableModel rulesModel = new DefaultTableModel(
            new Object[]{"ID", "Type", "FOL Rule  (conditions  =>  conclusion)", "Triggered"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable rulesTable = new JTable(rulesModel);
    private final JTabbedPane tabs = new JTabbedPane();

    public ReasoningPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        add(UITheme.header("AI Reasoning Explanation",
                "How the knowledge-based agent and the forward-chaining inference engine reached the decision"),
                BorderLayout.NORTH);

        UITheme.styleTable(rulesTable);
        rulesTable.getColumnModel().getColumn(0).setMaxWidth(50);
        rulesTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        rulesTable.getColumnModel().getColumn(1).setMaxWidth(150);
        rulesTable.getColumnModel().getColumn(2).setPreferredWidth(700);
        rulesTable.getColumnModel().getColumn(3).setMaxWidth(90);
        rulesTable.setFont(UITheme.MONO);
        rulesTable.setDefaultRenderer(Object.class, new TriggeredRowRenderer());

        tabs.setFont(UITheme.SUBHEADING);
        tabs.addTab("1. Student Facts", UITheme.scroll(factsText));
        JPanel rulesTab = new JPanel(new BorderLayout());
        JLabel hint = new JLabel("  Green rows = rules triggered for this student. "
                + "Hover over a rule to see it in full; tab 4 shows every condition.");
        hint.setFont(UITheme.SMALL);
        hint.setForeground(UITheme.MUTED);
        rulesTab.add(hint, BorderLayout.NORTH);
        rulesTab.add(UITheme.scroll(rulesTable), BorderLayout.CENTER);
        tabs.addTab("2. Knowledge Base Rules", rulesTab);
        tabs.addTab("3. Forward Chaining Trace", UITheme.scroll(traceText));
        tabs.addTab("4. Conditions Satisfied / Not Satisfied", UITheme.scroll(evalText));
        tabs.addTab("5. Conclusions & Final Recommendations", UITheme.scroll(conclusionText));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(10, 14, 4, 14));
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton results = UITheme.accentButton("Back to Results");
        results.addActionListener(e -> frame.showScreen(MainFrame.RESULTS));
        JButton again = UITheme.secondaryButton("New Assessment");
        again.addActionListener(e -> frame.startNewAssessment());
        JButton home = UITheme.secondaryButton("Home");
        home.addActionListener(e -> frame.showScreen(MainFrame.HOME));
        add(UITheme.buttonBar(home, again, results), BorderLayout.SOUTH);
    }

    public void showResult(AgentResult r) {
        fillFacts(r);
        fillRules(r);
        fillTrace(r);
        fillEvaluation(r);
        fillConclusions(r);
        for (JTextArea ta : new JTextArea[]{factsText, traceText, evalText, conclusionText}) {
            ta.setCaretPosition(0);
        }
        tabs.setSelectedIndex(0);
    }

    // ---------------- Tab 1 ----------------
    private void fillFacts(AgentResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("KNOWLEDGE-BASED AGENT CYCLE\n");
        sb.append("---------------------------\n");
        for (String line : r.getAgentLog()) sb.append("  ").append(line).append("\n");

        sb.append("\nSTUDENT FACTS (percept converted to First Order Logic)\n");
        sb.append("------------------------------------------------------\n");
        for (Predicate p : r.getStudentFacts()) sb.append("  ").append(p).append("\n");

        sb.append("\nBACKGROUND KNOWLEDGE FACTS (stored permanently in the knowledge base)\n");
        sb.append("---------------------------------------------------------------------\n");
        for (Predicate p : r.getBackgroundFacts()) sb.append("  ").append(p).append("\n");

        sb.append("\nNotation: terms starting with '?' are variables (universally quantified);\n");
        sb.append("all other terms are constants. A rule  A AND B => C  means: for all values\n");
        sb.append("of the variables, if A and B are true then C is true.\n");
        factsText.setText(sb.toString());
    }

    // ---------------- Tab 2 ----------------
    private void fillRules(AgentResult r) {
        rulesModel.setRowCount(0);
        for (RuleEvaluation e : r.getRuleEvaluations()) {
            Rule rule = e.getRule();
            rulesModel.addRow(new Object[]{
                    rule.getId(),
                    rule.getType(),
                    rule.conditionsAsText() + "  =>  " + rule.getConclusion(),
                    e.isFired() ? "YES" : "no"
            });
        }
    }

    // ---------------- Tab 3 ----------------
    private void fillTrace(AgentResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("FORWARD CHAINING (data-driven inference)\n");
        sb.append("----------------------------------------\n");
        sb.append("Algorithm: repeat { for every rule, find every substitution (unification) that makes\n");
        sb.append("all its conditions true; add the instantiated conclusion if it is a new fact }\n");
        sb.append("until an iteration adds no new fact (fixed point).\n\n");

        int current = 0;
        for (InferenceStep st : r.getSteps()) {
            if (st.getIteration() != current) {
                current = st.getIteration();
                sb.append("ITERATION ").append(current).append("\n");
            }
            sb.append("  Rule ").append(st.getRule().getId()).append(": ")
                    .append(st.getRule().conditionsAsText()).append("  =>  ")
                    .append(st.getRule().getConclusion()).append("\n");
            sb.append("     substitution ").append(st.bindingsText()).append("\n");
            sb.append("     NEW FACT  ==> ").append(st.getDerivedFact()).append("\n\n");
        }
        sb.append("ITERATION ").append(r.getIterations()).append("\n");
        sb.append("  No rule produced a new fact -> fixed point reached, inference stops.\n\n");
        sb.append("Total: ").append(r.getSteps().size()).append(" facts derived in ")
                .append(r.getIterations()).append(" iterations.\n");
        traceText.setText(sb.toString());
    }

    // ---------------- Tab 4 ----------------
    private void fillEvaluation(AgentResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("RULE EVALUATION FOR ").append(r.getStudentConstant()).append("  (?s = ")
                .append(r.getStudentConstant()).append(")\n");
        sb.append("[+] = condition satisfied     [-] = condition NOT satisfied\n\n");

        appendEvaluations(sb, r, Rule.TYPE_CAREER, "CAREER RULES (one per career)");
        appendEvaluations(sb, r, Rule.TYPE_RECOMMENDATION, "RECOMMENDATION RULES");
        appendEvaluations(sb, r, Rule.TYPE_DERIVATION, "DERIVATION RULES (intermediate knowledge)");
        evalText.setText(sb.toString());
    }

    private void appendEvaluations(StringBuilder sb, AgentResult r, String type, String title) {
        sb.append("=== ").append(title).append(" ===\n\n");
        for (RuleEvaluation e : r.getRuleEvaluations()) {
            if (!e.getRule().getType().equals(type)) continue;
            Rule rule = e.getRule();
            sb.append(rule.getId()).append("  ").append(e.isFired() ? "TRIGGERED" : "NOT TRIGGERED");
            if (rule.getCareerCode() != null) sb.append("   (career: ").append(rule.getCareerCode()).append(")");
            sb.append("\n    ").append(rule.getExplanation()).append("\n");
            if (e.isFired()) {
                for (String c : e.getSatisfied()) sb.append("    [+] ").append(c).append("\n");
            } else {
                // keep the original order of the conditions in the rule
                Map<String, String> start = new LinkedHashMap<>();
                start.put("?s", r.getStudentConstant());
                for (Predicate cond : rule.getConditions()) {
                    String text = cond.substitute(start).toString();
                    sb.append(e.getSatisfied().contains(text) ? "    [+] " : "    [-] ").append(text).append("\n");
                }
            }
            if (e.isFired()) {
                for (String c : e.getConclusions()) sb.append("    THEREFORE: ").append(c).append("\n");
            }
            sb.append("\n");
        }
    }

    // ---------------- Tab 5 ----------------
    private void fillConclusions(AgentResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("CONCLUSIONS DERIVED BY THE INFERENCE ENGINE\n");
        sb.append("-------------------------------------------\n");

        // group derived facts by predicate name
        Map<String, StringBuilder> groups = new LinkedHashMap<>();
        for (InferenceStep st : r.getSteps()) {
            groups.computeIfAbsent(st.getDerivedFact().getName(), k -> new StringBuilder())
                    .append("    ").append(st.getDerivedFact())
                    .append("      (by ").append(st.getRule().getId()).append(")\n");
        }
        if (groups.isEmpty()) {
            sb.append("  No new facts could be derived from the student's facts.\n");
        }
        for (Map.Entry<String, StringBuilder> g : groups.entrySet()) {
            sb.append("  ").append(g.getKey()).append(":\n").append(g.getValue());
        }

        sb.append("\nFINAL CAREER RECOMMENDATIONS (ranked by suitability)\n");
        sb.append("----------------------------------------------------\n");
        List<CareerRecommendation> recs = r.getRecommendations();
        for (CareerRecommendation c : recs) {
            sb.append(String.format("  #%d  %-22s %3d%%   %s%n", c.getRank(), c.getCareer().getName(),
                    c.getScore(), c.getStatus()));
            sb.append("       ").append(c.scoreBreakdown()).append("\n");
        }
        sb.append("\nHow to read the status:\n");
        sb.append("  Strongly Recommended  = StronglyRecommend(s, c) derived (career rule + R25 + R26)\n");
        sb.append("  Recommended           = Recommend(s, c) derived (career rule + R25)\n");
        sb.append("  Suitable              = SuitableFor(s, c) derived, but education not accepted\n");
        sb.append("  Partial Match         = career rule not triggered; score shows criteria met\n");
        conclusionText.setText(sb.toString());
    }

    /** Highlights rows of rules that were triggered. */
    private static class TriggeredRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus,
                                                       int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            boolean fired = "YES".equals(t.getValueAt(row, 3));
            if (!sel) {
                c.setBackground(fired ? UITheme.SUCCESS_BG : Color.WHITE);
            }
            c.setForeground(UITheme.TEXT);
            setToolTipText(String.valueOf(value));
            return c;
        }
    }
}
