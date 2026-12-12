package com.enrollmentsystem.repositories;

import com.enrollmentsystem.dtos.DashboardDTO;
import com.enrollmentsystem.dtos.StrandCountDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    // Each student counts once per school year, under the track and strand of their latest Enrolled or Dropped row.
    // Only strands that had students in one of the two school years come back, archived or not.
    public List<StrandCountDTO> getStrandCounts(Connection conn, int previousSchoolYearId, int schoolYearId) throws SQLException {
        String query = "SELECT t.track_code, st.strand_code, " +
                "    COUNT(CASE WHEN latest.school_year_id = ? AND latest.is_dropped = 0 THEN 1 END) AS previous_enrolled, " +
                "    COUNT(CASE WHEN latest.school_year_id = ? AND latest.is_dropped = 0 THEN 1 END) AS enrolled, " +
                "    COUNT(CASE WHEN latest.school_year_id = ? AND latest.is_dropped = 1 THEN 1 END) AS previous_dropped, " +
                "    COUNT(CASE WHEN latest.school_year_id = ? AND latest.is_dropped = 1 THEN 1 END) AS dropped " +
                "FROM (SELECT e.school_year_id, e.shs_track_id, e.shs_strand_id, " +
                "        EXISTS (SELECT 1 FROM enrollments dropped " +
                "            WHERE dropped.student_lrn = e.student_lrn AND dropped.school_year_id = e.school_year_id " +
                "            AND dropped.enrollment_status = 'Dropped') AS is_dropped " +
                "    FROM enrollments e " +
                "    WHERE e.school_year_id IN (?, ?) " +
                "        AND e.enrollment_status IN ('Enrolled', 'Dropped') " +
                "        AND NOT EXISTS (SELECT 1 FROM enrollments later " +
                "            WHERE later.student_lrn = e.student_lrn AND later.school_year_id = e.school_year_id " +
                "            AND later.enrollment_status IN ('Enrolled', 'Dropped') " +
                "            AND (later.sem_term > e.sem_term " +
                "                OR (later.sem_term = e.sem_term AND later.enrollment_id > e.enrollment_id)))" +
                ") latest " +
                "JOIN shs_track t ON latest.shs_track_id = t.shs_track_id " +
                "JOIN shs_strand st ON latest.shs_strand_id = st.shs_strand_id " +
                "GROUP BY t.track_code, st.strand_code " +
                "ORDER BY t.track_code, st.strand_code";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, previousSchoolYearId);
            statement.setInt(2, schoolYearId);
            statement.setInt(3, previousSchoolYearId);
            statement.setInt(4, schoolYearId);
            statement.setInt(5, previousSchoolYearId);
            statement.setInt(6, schoolYearId);

            try (ResultSet rs = statement.executeQuery()) {
                List<StrandCountDTO> counts = new ArrayList<>();
                while (rs.next()) {
                    counts.add(new StrandCountDTO(
                            rs.getString("track_code"),
                            rs.getString("strand_code"),
                            rs.getInt("previous_enrolled"),
                            rs.getInt("enrolled"),
                            rs.getInt("previous_dropped"),
                            rs.getInt("dropped")
                    ));
                }
                return counts;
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
