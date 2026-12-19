package com.enrollmentsystem.controllers.login;

import com.enrollmentsystem.App;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.enrollmentsystem.utils.PasswordHasher;
import com.zaxxer.hikari.HikariDataSource;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Opens the real login screen against the local XAMPP enrollment_db.
// A made-up inactive account is added before each test and deleted after it.
// Both tests stop before the login is written to the Audit Trail, so no audit row is left behind.
@ExtendWith(ApplicationExtension.class)
class LoginInactiveAccountScreenTest {
    private static final String USERNAME = "test-inactive";
    private static final String PASSWORD = "Made-up-pass1";

    private int userId;

    @Start
    void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/login/Login.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }

    @BeforeEach
    void connectAndAddMadeUpAccount() throws SQLException {
        DatabaseConnection.validate();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement statement = conn.prepareStatement(
                     "INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) "
                             + "VALUES ('Test', 'Inactive', '', ?, ?, 'Enrollment Staff', 'Inactive')",
                     Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, USERNAME);
            statement.setString(2, PasswordHasher.hash(PASSWORD));
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                userId = keys.getInt(1);
            }
        }
    }

    // Other tests expect no database connection, so this one is closed and removed again.
    @AfterEach
    void deleteMadeUpAccountAndDisconnect() throws SQLException, ReflectiveOperationException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement statement = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        } finally {
            // Runs even if the delete fails, so the other tests still start with no connection
            Field pool = DatabaseConnection.class.getDeclaredField("pool");
            pool.setAccessible(true);
            ((HikariDataSource) pool.get(null)).close();
            pool.set(null, null);
        }
    }

    @Test
    void rightPasswordOnAnInactiveAccountSaysItIsInactive(FxRobot robot) {
        logIn(robot, PASSWORD);

        assertEquals("This account is inactive. Ask an Administrator to activate it.", errorText(robot));
    }

    @Test
    void wrongPasswordOnAnInactiveAccountDoesNotRevealTheAccount(FxRobot robot) {
        logIn(robot, "Wrong-pass1");

        assertEquals("Invalid username or password.", errorText(robot));
    }

    private void logIn(FxRobot robot, String password) {
        robot.clickOn("#usernameField").write(USERNAME);
        robot.clickOn("#passwordField").write(password);
        robot.clickOn("#loginBtn");

        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private String errorText(FxRobot robot) {
        return robot.lookup("#errorLabel").queryAs(Label.class).getText();
    }
}
