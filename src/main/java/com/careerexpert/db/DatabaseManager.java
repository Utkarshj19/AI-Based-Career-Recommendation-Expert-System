package com.careerexpert.db;

import com.careerexpert.ai.Career;
import com.careerexpert.ai.KnowledgeBaseData;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Topic        : SQLite database + JDBC connectivity
 * ============================================================================
 *
 * - Opens JDBC connections to the SQLite file "career_expert.db"
 *   (created automatically in the folder the application is started from).
 * - On the first launch creates all five tables and inserts the initial
 *   career data, skills and FOL rules from KnowledgeBaseData.
 */
public final class DatabaseManager {

    /** Database file name. IntelliJ runs the app from the project folder, so the file appears there. */
    public static final String DB_FILE = "career_expert.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private DatabaseManager() { }

    /** Opens a new connection. Callers must close it (we always use try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return con;
    }

    /** Creates the tables (if missing) and inserts the initial data on the first launch. */
    public static void initialize() throws SQLException {
        try {
            // Make sure the SQLite JDBC driver is on the classpath
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found. Reload the Maven project so that "
                    + "org.xerial:sqlite-jdbc is downloaded.", e);
        }

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS students ("
                            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + " name TEXT NOT NULL,"
                            + " qualification TEXT NOT NULL,"
                            + " languages TEXT,"
                            + " technical_skills TEXT,"
                            + " interests TEXT,"
                            + " problem_solving TEXT NOT NULL,"
                            + " preferred_domain TEXT NOT NULL,"
                            + " created_at TEXT DEFAULT (datetime('now','localtime')))");

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS careers ("
                            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + " code TEXT NOT NULL UNIQUE,"
                            + " name TEXT NOT NULL,"
                            + " description TEXT NOT NULL,"
                            + " domain TEXT NOT NULL,"
                            + " education_requirement TEXT NOT NULL,"
                            + " required_skills TEXT NOT NULL,"       // ';' separated skill codes
                            + " relevant_interests TEXT NOT NULL,"    // ';' separated interest codes
                            + " accepted_backgrounds TEXT NOT NULL,"  // ';' separated
                            + " skills_to_learn TEXT NOT NULL)");     // ';' separated

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS skills ("
                            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + " code TEXT NOT NULL UNIQUE,"
                            + " display_name TEXT NOT NULL,"
                            + " category TEXT NOT NULL CHECK (category IN ('LANGUAGE','TECHNICAL')))");

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS career_rules ("
                            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + " rule_code TEXT NOT NULL UNIQUE,"
                            + " rule_type TEXT NOT NULL,"
                            + " career_code TEXT REFERENCES careers(code),"
                            + " conditions TEXT NOT NULL,"   // e.g. Knows(?s, Java) AND GoodAt(?s, ProblemSolving)
                            + " conclusion TEXT NOT NULL,"   // e.g. SuitableFor(?s, SoftwareDeveloper)
                            + " explanation TEXT)");

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS recommendations ("
                            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + " student_id INTEGER NOT NULL REFERENCES students(id) ON DELETE CASCADE,"
                            + " career_code TEXT NOT NULL REFERENCES careers(code),"
                            + " rank_no INTEGER NOT NULL,"
                            + " suitability INTEGER NOT NULL,"
                            + " status TEXT NOT NULL,"
                            + " matched_skills TEXT,"
                            + " missing_skills TEXT,"
                            + " reason TEXT,"
                            + " created_at TEXT DEFAULT (datetime('now','localtime')))");

            if (countRows(con, "careers") == 0) {
                insertInitialData(con);
            }
        }
    }

    /** Copies the expert knowledge from KnowledgeBaseData into the database (first launch only). */
    private static void insertInitialData(Connection con) throws SQLException {
        con.setAutoCommit(false);
        try {
            // ---- skills ----
            String skillSql = "INSERT INTO skills (code, display_name, category) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(skillSql)) {
                for (Map.Entry<String, String> e : KnowledgeBaseData.LANGUAGES.entrySet()) {
                    ps.setString(1, e.getKey());
                    ps.setString(2, e.getValue());
                    ps.setString(3, "LANGUAGE");
                    ps.addBatch();
                }
                for (Map.Entry<String, String> e : KnowledgeBaseData.TECHNICAL_SKILLS.entrySet()) {
                    ps.setString(1, e.getKey());
                    ps.setString(2, e.getValue());
                    ps.setString(3, "TECHNICAL");
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // ---- careers ----
            String careerSql = "INSERT INTO careers (code, name, description, domain, education_requirement,"
                    + " required_skills, relevant_interests, accepted_backgrounds, skills_to_learn)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(careerSql)) {
                for (Career c : KnowledgeBaseData.careers()) {
                    ps.setString(1, c.getCode());
                    ps.setString(2, c.getName());
                    ps.setString(3, c.getDescription());
                    ps.setString(4, c.getDomain());
                    ps.setString(5, c.getEducationRequirement());
                    ps.setString(6, String.join(";", c.getRequiredSkills()));
                    ps.setString(7, String.join(";", c.getRelevantInterests()));
                    ps.setString(8, String.join(";", c.getAcceptedBackgrounds()));
                    ps.setString(9, String.join(";", c.getSkillsToLearn()));
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // ---- FOL rules ----
            String ruleSql = "INSERT INTO career_rules (rule_code, rule_type, career_code, conditions,"
                    + " conclusion, explanation) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(ruleSql)) {
                for (String[] r : KnowledgeBaseData.RULES) {
                    for (int i = 0; i < 6; i++) {
                        ps.setString(i + 1, r[i]);
                    }
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    /** Returns the number of rows in a table (table names are fixed constants, not user input). */
    public static int countRows(Connection con, String table) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Convenience method that opens its own connection. */
    public static int countRows(String table) throws SQLException {
        try (Connection con = getConnection()) {
            return countRows(con, table);
        }
    }
}
