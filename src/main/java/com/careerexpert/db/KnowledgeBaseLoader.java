package com.careerexpert.db;

import com.careerexpert.ai.Career;
import com.careerexpert.ai.KnowledgeBase;
import com.careerexpert.ai.Rule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Topic        : JDBC - loading the knowledge base from SQLite
 * ============================================================================
 *
 * Integration point between the database and the AI engine:
 * reads the careers, skills and FOL rules from the database and builds the
 * KnowledgeBase object used by the agent. Rules are parsed from their text
 * form (conditions / conclusion columns) into Predicate objects.
 */
public final class KnowledgeBaseLoader {

    private KnowledgeBaseLoader() { }

    public static KnowledgeBase load() throws SQLException {
        KnowledgeBase kb = new KnowledgeBase();
        try (Connection con = DatabaseManager.getConnection(); Statement st = con.createStatement()) {

            // Programming languages -> ProgrammingLanguage(x) background facts
            try (ResultSet rs = st.executeQuery(
                    "SELECT code FROM skills WHERE category = 'LANGUAGE' ORDER BY id")) {
                while (rs.next()) {
                    kb.addProgrammingLanguage(rs.getString("code"));
                }
            }

            // Career profiles
            try (ResultSet rs = st.executeQuery("SELECT * FROM careers ORDER BY id")) {
                while (rs.next()) {
                    kb.addCareer(new Career(
                            rs.getString("code"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("domain"),
                            rs.getString("education_requirement"),
                            split(rs.getString("required_skills")),
                            split(rs.getString("relevant_interests")),
                            split(rs.getString("accepted_backgrounds")),
                            split(rs.getString("skills_to_learn"))));
                }
            }

            // FOL rules (parsed from text)
            try (ResultSet rs = st.executeQuery("SELECT * FROM career_rules ORDER BY id")) {
                while (rs.next()) {
                    try {
                        kb.addRule(Rule.fromText(
                                rs.getString("rule_code"),
                                rs.getString("rule_type"),
                                rs.getString("career_code"),
                                rs.getString("conditions"),
                                rs.getString("conclusion"),
                                rs.getString("explanation")));
                    } catch (IllegalArgumentException e) {
                        throw new SQLException("Invalid rule " + rs.getString("rule_code")
                                + " in career_rules table: " + e.getMessage(), e);
                    }
                }
            }
        }
        if (kb.getCareers().isEmpty() || kb.getRules().isEmpty()) {
            throw new SQLException("Knowledge base tables are empty. Delete "
                    + DatabaseManager.DB_FILE + " and restart the application.");
        }
        return kb;
    }

    /** Loads skills of a category ("LANGUAGE" or "TECHNICAL") as code -> display name, for the form. */
    public static Map<String, String> loadSkills(String category) throws SQLException {
        Map<String, String> map = new LinkedHashMap<>();
        String sql = "SELECT code, display_name FROM skills WHERE category = ? ORDER BY id";
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("code"), rs.getString("display_name"));
                }
            }
        }
        return map;
    }

    private static List<String> split(String text) {
        if (text == null || text.isBlank()) return new ArrayList<>();
        List<String> list = new ArrayList<>();
        for (String s : Arrays.asList(text.split(";"))) {
            if (!s.isBlank()) list.add(s.trim());
        }
        return list;
    }
}
