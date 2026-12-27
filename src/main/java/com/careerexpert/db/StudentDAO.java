package com.careerexpert.db;

import com.careerexpert.model.StudentProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Topic        : JDBC - saving student assessments
 * ============================================================================
 */
public final class StudentDAO {

    private StudentDAO() { }

    /**
     * Inserts the student's assessment into the students table.
     * @return the generated student id
     */
    public static int saveStudent(StudentProfile p) throws SQLException {
        String sql = "INSERT INTO students (name, qualification, languages, technical_skills, interests,"
                + " problem_solving, preferred_domain) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getName().trim());
            ps.setString(2, p.getQualification());
            ps.setString(3, String.join(";", p.getLanguages()));
            ps.setString(4, String.join(";", p.getTechnicalSkills()));
            ps.setString(5, String.join(";", p.getInterests()));
            ps.setString(6, p.getProblemSolving());
            ps.setString(7, p.getPreferredDomain());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Student was saved but no id was returned.");
    }
}
