package com.careerexpert.db;

import com.careerexpert.ai.CareerRecommendation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Topic        : JDBC - saving and reading recommendation results
 * ============================================================================
 */
public final class RecommendationDAO {

    private RecommendationDAO() { }

    /** Saves all ranked recommendations of one student in a single transaction. */
    public static void saveRecommendations(int studentId, List<CareerRecommendation> recs) throws SQLException {
        String sql = "INSERT INTO recommendations (student_id, career_code, rank_no, suitability, status,"
                + " matched_skills, missing_skills, reason) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseManager.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (CareerRecommendation r : recs) {
                    ps.setInt(1, studentId);
                    ps.setString(2, r.getCareer().getCode());
                    ps.setInt(3, r.getRank());
                    ps.setInt(4, r.getScore());
                    ps.setString(5, r.getStatus());
                    ps.setString(6, String.join(", ", r.getMatchedSkills()));
                    ps.setString(7, String.join(", ", r.getMissingSkills()));
                    ps.setString(8, r.getReason());
                    ps.addBatch();
                }
                ps.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Returns one row per saved assessment for the "Saved Assessments" screen:
     * {id, date, name, qualification, top career, suitability %, status, number of recommendations}
     */
    public static List<Object[]> loadHistory() throws SQLException {
        String sql = "SELECT s.id, s.created_at, s.name, s.qualification, c.name AS career,"
                + " r.suitability, r.status,"
                + " (SELECT COUNT(*) FROM recommendations r2 WHERE r2.student_id = s.id) AS total"
                + " FROM students s"
                + " LEFT JOIN recommendations r ON r.student_id = s.id AND r.rank_no = 1"
                + " LEFT JOIN careers c ON c.code = r.career_code"
                + " ORDER BY s.id DESC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("created_at"),
                        rs.getString("name"),
                        rs.getString("qualification"),
                        rs.getString("career") == null ? "-" : rs.getString("career"),
                        rs.getString("career") == null ? "-" : rs.getInt("suitability") + "%",
                        rs.getString("status") == null ? "-" : rs.getString("status"),
                        rs.getInt("total")
                });
            }
        }
        return rows;
    }
}
