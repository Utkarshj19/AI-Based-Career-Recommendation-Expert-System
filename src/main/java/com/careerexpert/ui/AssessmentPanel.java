package com.careerexpert.ui;

import com.careerexpert.ai.KnowledgeBaseData;
import com.careerexpert.db.KnowledgeBaseLoader;
import com.careerexpert.model.SampleData;
import com.careerexpert.model.StudentProfile;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Screen 2     : Student Assessment Form
 * ============================================================================
 *
 * Collects: name, qualification, programming languages, technical skills,
 * areas of interest, problem-solving ability and preferred career domain.
 * Languages and technical skills are loaded from the SQLite "skills" table.
 */
public class AssessmentPanel extends JPanel {

    private final MainFrame frame;

    private final JTextField nameField = new JTextField(28);
    private final JComboBox<Option> qualificationBox = new JComboBox<>();
    private final JComboBox<Option> domainBox = new JComboBox<>();
    private final List<JCheckBox> languageChecks = new ArrayList<>();
    private final List<JCheckBox> skillChecks = new ArrayList<>();
    private final List<JCheckBox> interestChecks = new ArrayList<>();
    private final JRadioButton highRadio = new JRadioButton("High - I enjoy and regularly solve complex problems");
    private final JRadioButton mediumRadio = new JRadioButton("Medium - I can solve standard problems with some effort");
    private final JRadioButton lowRadio = new JRadioButton("Low - I find logical problem solving difficult");
    private final ButtonGroup problemGroup = new ButtonGroup();
    private final JComboBox<Option> sampleBox = new JComboBox<>();

    public AssessmentPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        add(UITheme.header("Student Assessment Form",
                "Fill in your details. Fields marked * are required."), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(0, 0, 12, 0);

        form.add(buildPersonalSection(), gc);
        form.add(buildCheckSection("Programming Languages Known *", loadSkills("LANGUAGE",
                KnowledgeBaseData.LANGUAGES), languageChecks, 4), gc);
        form.add(buildCheckSection("Technical Skills", loadSkills("TECHNICAL",
                KnowledgeBaseData.TECHNICAL_SKILLS), skillChecks, 3), gc);
        form.add(buildCheckSection("Areas of Interest * (select one or more)",
                KnowledgeBaseData.INTERESTS, interestChecks, 3), gc);
        form.add(buildProblemSection(), gc);
        form.add(buildDomainSection(), gc);

        // Filler so that sections stay at the top
        gc.weighty = 1;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        form.add(filler, gc);

        JScrollPane scroll = UITheme.scroll(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
        add(buildButtonBar(), BorderLayout.SOUTH);
    }

    // ------------------------- form sections -------------------------

    private JPanel buildPersonalSection() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.CARD);
        p.setBorder(UITheme.section("Personal & Educational Details"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 12);
        gc.anchor = GridBagConstraints.WEST;

        qualificationBox.addItem(new Option("", "-- Select qualification --"));
        for (Map.Entry<String, String> e : KnowledgeBaseData.QUALIFICATIONS.entrySet()) {
            qualificationBox.addItem(new Option(e.getKey(), e.getValue()));
        }
        nameField.setFont(UITheme.BODY);
        qualificationBox.setFont(UITheme.BODY);

        gc.gridx = 0; gc.gridy = 0;
        p.add(label("Student Name *"), gc);
        gc.gridx = 1;
        p.add(nameField, gc);
        gc.gridx = 2;
        p.add(label("Educational Qualification *"), gc);
        gc.gridx = 3;
        gc.weightx = 1;
        p.add(qualificationBox, gc);
        return p;
    }

    private JPanel buildCheckSection(String title, Map<String, String> items, List<JCheckBox> store, int cols) {
        JPanel p = new JPanel(new GridLayout(0, cols, 8, 4));
        p.setBackground(UITheme.CARD);
        p.setBorder(UITheme.section(title));
        for (Map.Entry<String, String> e : items.entrySet()) {
            JCheckBox cb = new JCheckBox(e.getValue());
            cb.setActionCommand(e.getKey());   // the FOL code is kept in the action command
            cb.setFont(UITheme.BODY);
            cb.setBackground(UITheme.CARD);
            store.add(cb);
            p.add(cb);
        }
        return p;
    }

    private JPanel buildProblemSection() {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 2));
        p.setBackground(UITheme.CARD);
        p.setBorder(UITheme.section("Problem-Solving Ability *"));
        highRadio.setActionCommand("High");
        mediumRadio.setActionCommand("Medium");
        lowRadio.setActionCommand("Low");
        for (JRadioButton rb : new JRadioButton[]{highRadio, mediumRadio, lowRadio}) {
            rb.setFont(UITheme.BODY);
            rb.setBackground(UITheme.CARD);
            problemGroup.add(rb);
            p.add(rb);
        }
        return p;
    }

    private JPanel buildDomainSection() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        p.setBackground(UITheme.CARD);
        p.setBorder(UITheme.section("Preferred Career Domain *"));
        domainBox.addItem(new Option("", "-- Select preferred domain --"));
        for (Map.Entry<String, String> e : KnowledgeBaseData.DOMAINS.entrySet()) {
            domainBox.addItem(new Option(e.getKey(), e.getValue()));
        }
        domainBox.setFont(UITheme.BODY);
        domainBox.setPreferredSize(new Dimension(320, 30));
        p.add(domainBox);
        return p;
    }

    private JPanel buildButtonBar() {
        for (int i = 0; i < SampleData.samples().size(); i++) {
            StudentProfile s = SampleData.samples().get(i);
            sampleBox.addItem(new Option(String.valueOf(i), "Sample: " + s.getName()));
        }
        sampleBox.setFont(UITheme.SMALL);

        JButton loadSample = UITheme.secondaryButton("Load Sample");
        loadSample.addActionListener(e -> loadSample());
        JButton clear = UITheme.secondaryButton("Clear");
        clear.addActionListener(e -> clearForm());
        JButton back = UITheme.primaryButton("Back to Home");
        back.addActionListener(e -> frame.showScreen(MainFrame.HOME));
        JButton recommend = UITheme.accentButton("Recommend Career");
        recommend.addActionListener(e -> onRecommend());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BACKGROUND);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        left.setBackground(UITheme.BACKGROUND);
        left.add(sampleBox);
        left.add(loadSample);
        bar.add(left, BorderLayout.WEST);
        bar.add(UITheme.buttonBar(clear, back, recommend), BorderLayout.EAST);
        return bar;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.SUBHEADING);
        l.setForeground(UITheme.TEXT);
        return l;
    }

    /** Reads skills from the database; falls back to the built-in list if the DB read fails. */
    private Map<String, String> loadSkills(String category, Map<String, String> fallback) {
        try {
            Map<String, String> fromDb = KnowledgeBaseLoader.loadSkills(category);
            if (!fromDb.isEmpty()) return fromDb;
        } catch (SQLException e) {
            System.err.println("Could not load skills from database: " + e.getMessage());
        }
        return new LinkedHashMap<>(fallback);
    }

    // ------------------------- actions -------------------------

    /** Validates the input, builds a StudentProfile and hands it to the main frame. */
    private void onRecommend() {
        List<String> errors = new ArrayList<>();
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            errors.add("Please enter the student name.");
        } else if (!name.matches("[A-Za-z][A-Za-z .'-]*")) {
            errors.add("Name may contain only letters, spaces, dots, apostrophes and hyphens.");
        } else if (name.length() < 2 || name.length() > 50) {
            errors.add("Name must be between 2 and 50 characters.");
        }
        Option qual = (Option) qualificationBox.getSelectedItem();
        if (qual == null || qual.getCode().isEmpty()) {
            errors.add("Please select your educational qualification.");
        }
        List<String> languages = selectedCodes(languageChecks);
        List<String> skills = selectedCodes(skillChecks);
        List<String> interests = selectedCodes(interestChecks);
        if (languages.isEmpty()) {
            errors.add("Please select at least one programming language.");
        }
        if (interests.isEmpty()) {
            errors.add("Please select at least one area of interest.");
        }
        if (problemGroup.getSelection() == null) {
            errors.add("Please select your problem-solving ability.");
        }
        Option domain = (Option) domainBox.getSelectedItem();
        if (domain == null || domain.getCode().isEmpty()) {
            errors.add("Please select your preferred career domain (choose 'Not sure yet' if undecided).");
        }

        if (!errors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please correct the following:\n\n- "
                    + String.join("\n- ", errors), "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StudentProfile p = new StudentProfile();
        p.setName(name.replaceAll("\\s+", " "));
        p.setQualification(qual.getCode());
        p.setLanguages(languages);
        p.setTechnicalSkills(skills);
        p.setInterests(interests);
        p.setProblemSolving(problemGroup.getSelection().getActionCommand());
        p.setPreferredDomain(domain.getCode());
        frame.runRecommendation(p);
    }

    private List<String> selectedCodes(List<JCheckBox> checks) {
        List<String> codes = new ArrayList<>();
        for (JCheckBox cb : checks) {
            if (cb.isSelected()) codes.add(cb.getActionCommand());
        }
        return codes;
    }

    /** Resets every field. */
    public void clearForm() {
        nameField.setText("");
        qualificationBox.setSelectedIndex(0);
        domainBox.setSelectedIndex(0);
        for (List<JCheckBox> list : List.of(languageChecks, skillChecks, interestChecks)) {
            for (JCheckBox cb : list) cb.setSelected(false);
        }
        problemGroup.clearSelection();
    }

    /** Fills the form with the chosen sample student (only fills the form; the AI still decides). */
    private void loadSample() {
        Option o = (Option) sampleBox.getSelectedItem();
        if (o == null) return;
        StudentProfile s = SampleData.samples().get(Integer.parseInt(o.getCode()));
        clearForm();
        nameField.setText(s.getName());
        selectCombo(qualificationBox, s.getQualification());
        selectCombo(domainBox, s.getPreferredDomain());
        tick(languageChecks, s.getLanguages());
        tick(skillChecks, s.getTechnicalSkills());
        tick(interestChecks, s.getInterests());
        switch (s.getProblemSolving()) {
            case "High": highRadio.setSelected(true); break;
            case "Medium": mediumRadio.setSelected(true); break;
            default: lowRadio.setSelected(true);
        }
    }

    private void selectCombo(JComboBox<Option> box, String code) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getCode().equals(code)) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void tick(List<JCheckBox> checks, List<String> codes) {
        for (JCheckBox cb : checks) {
            cb.setSelected(codes.contains(cb.getActionCommand()));
        }
    }
}
