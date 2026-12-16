package com.enrollmentsystem.repositories;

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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class TrackRepositoryTest {
    private static final String DESCRIPTION = "Made-up test track description 7731";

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

    private int insertTrack(String code, String description) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO shs_track (track_code, track_description, is_archived) VALUES (?, ?, 0)",
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, code);
            statement.setString(2, description);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // Track A has the description. Track B is the one being edited, so A is "another track".
    @Test
    void descriptionUsedByAnotherTrackIsFound() throws SQLException {
        insertTrack("ZT1", DESCRIPTION);
        int trackBId = insertTrack("ZT2", "Made-up other description 7732");

        assertTrue(new TrackRepository().existsByDescription(conn, DESCRIPTION, trackBId));
    }

    // Only track A has the description and A is the one being edited, so nothing else uses it.
    @Test
    void descriptionOfTheTrackBeingEditedIsNotFound() throws SQLException {
        int trackAId = insertTrack("ZT1", DESCRIPTION);

        assertFalse(new TrackRepository().existsByDescription(conn, DESCRIPTION, trackAId));
    }
}
