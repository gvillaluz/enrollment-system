package com.enrollmentsystem.repositories;

import com.enrollmentsystem.models.Strand;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class StrandRepositoryTest {
    private Connection conn;

    @BeforeEach
    void openConnection() throws IOException, SQLException {
        Properties properties = new Properties();
        try (FileInputStream file = new FileInputStream("database.properties")) {
            properties.load(file);
        }

        conn = DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")
        );
        conn.setAutoCommit(false);
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    private int insertRow(String sql) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // An archived strand sits under track 1. Adding it again under track 2 must move it to track 2.
    @Test
    void restoringAStrandSavesTheNewlyChosenTrack() throws SQLException {
        int firstTrackId = insertRow(
                "INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('ZT1', 'Made-up track one 7741', 0)");
        int secondTrackId = insertRow(
                "INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('ZT2', 'Made-up track two 7742', 0)");
        int strandId = insertRow(
                "INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) " +
                "VALUES ('ZS1', 'Made-up old strand description 7743', " + firstTrackId + ", 1)");

        Strand chosen = new Strand();
        chosen.setStrandCode("ZS1");
        chosen.setStrandDescription("Made-up new strand description 7744");
        chosen.setTrackId(secondTrackId);

        int rowsChanged = new StrandRepository().restoreAndUpdateStrand(conn, chosen);

        assertEquals(1, rowsChanged);
        try (PreparedStatement statement = conn.prepareStatement(
                "SELECT shs_track_id, is_archived FROM shs_strand WHERE shs_strand_id = ?")) {
            statement.setInt(1, strandId);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                assertEquals(secondTrackId, rs.getInt("shs_track_id"));
                assertEquals(0, rs.getInt("is_archived"));
            }
        }
    }
}
