package com.enrollmentsystem.repositories;

import com.enrollmentsystem.dtos.DashboardDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardRepository {
    // Students with any Dropped semester in the school year, each counted once,
    // under the grade of their latest Enrolled or Dropped row.
    public int getDroppedCount(Connection conn, int schoolYearId, int gradeLevel) throws SQLException {
        String query = "SELECT COUNT(*) FROM enrollments e " +
                "WHERE e.school_year_id = ? AND e.grade_level = ? " +
                "    AND e.enrollment_status IN ('Enrolled', 'Dropped') " +
                "    AND NOT EXISTS (SELECT 1 FROM enrollments later " +
                "        WHERE later.student_lrn = e.student_lrn AND later.school_year_id = e.school_year_id " +
                "        AND later.enrollment_status IN ('Enrolled', 'Dropped') " +
                "        AND (later.sem_term > e.sem_term " +
                "            OR (later.sem_term = e.sem_term AND later.enrollment_id > e.enrollment_id))) " +
                "    AND EXISTS (SELECT 1 FROM enrollments dropped " +
                "        WHERE dropped.student_lrn = e.student_lrn AND dropped.school_year_id = e.school_year_id " +
                "        AND dropped.enrollment_status = 'Dropped')";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, schoolYearId);
            statement.setInt(2, gradeLevel);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean hasSecondSemester(Connection conn, int schoolYearId) throws SQLException {
        String query = "SELECT 1 FROM enrollments " +
                "WHERE school_year_id = ? AND sem_term = '2nd' " +
                "    AND enrollment_status IN ('Enrolled', 'Dropped') LIMIT 1";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, schoolYearId);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public DashboardDTO getData(Connection conn, int schoolYearId) throws SQLException {
        // One row per student is counted: their newest Enrolled row, from their latest semester.
        // Other rows (such as Archived) are ignored, but one Dropped semester removes the student for that school year.
        String query = "SELECT " +
                "    CONCAT('S.Y. ', sy.start_year, '-', sy.end_year) AS school_year, " +
                "    COUNT(CASE WHEN e.grade_level = 11 THEN 1 END) AS total_grade_11, " +
                "    COUNT(CASE WHEN e.grade_level = 12 THEN 1 END) AS total_grade_12, " +
                "    (SELECT COUNT(*) FROM sections WHERE name LIKE '%11%' AND school_year_id = sy.school_year_id) AS total_grade11_section, " +
                "    (SELECT COUNT(*) FROM sections WHERE name LIKE '%12%' AND school_year_id = sy.school_year_id) AS total_grade12_section, " +
                "    COUNT(CASE WHEN e.grade_level = 11 AND s.sex = 'Male' THEN 1 END) AS g11_male, " +
                "    COUNT(CASE WHEN e.grade_level = 11 AND s.sex = 'Female' THEN 1 END) AS g11_female, " +
                "    COUNT(CASE WHEN e.grade_level = 12 AND s.sex = 'Male' THEN 1 END) AS g12_male, " +
                "    COUNT(CASE WHEN e.grade_level = 12 AND s.sex = 'Female' THEN 1 END) AS g12_female " +
                "FROM school_year sy " +
                "LEFT JOIN enrollments e ON e.school_year_id = sy.school_year_id " +
                "    AND e.enrollment_status = 'Enrolled' " +
                "    AND NOT EXISTS (SELECT 1 FROM enrollments later " +
                "        WHERE later.student_lrn = e.student_lrn AND later.school_year_id = e.school_year_id " +
                "        AND later.enrollment_status = 'Enrolled' " +
                "        AND (later.sem_term > e.sem_term " +
                "            OR (later.sem_term = e.sem_term AND later.enrollment_id > e.enrollment_id))) " +
                "    AND NOT EXISTS (SELECT 1 FROM enrollments dropped " +
                "        WHERE dropped.student_lrn = e.student_lrn AND dropped.school_year_id = e.school_year_id " +
                "        AND dropped.enrollment_status = 'Dropped') " +
                "LEFT JOIN student s ON e.student_lrn = s.student_lrn " +
                "WHERE sy.school_year_id = ? " +
                "GROUP BY sy.school_year_id, sy.start_year, sy.end_year";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, schoolYearId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new DashboardDTO(
                            rs.getString("school_year"),
                            rs.getInt("total_grade11_section"),
                            rs.getInt("total_grade12_section"),
                            rs.getInt("total_grade_11"),
                            rs.getInt("total_grade_12"),
                            rs.getInt("g11_male"),
                            rs.getInt("g11_female"),
                            rs.getInt("g12_male"),
                            rs.getInt("g12_female")
                    );
                } else {
                    return null;
                }
            }
        }
    }
}
