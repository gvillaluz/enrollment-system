package com.enrollmentsystem.services;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertThrows;

// Uses the local XAMPP enrollment_db. The student does not exist, so no row is ever changed.
class RequirementServiceTest {

    @BeforeEach
    void connectAndSignIn() {
        DatabaseConnection.validate();
        UserSession.login(new UserDTO());
    }

    // Other tests expect no database connection, so this one is closed and removed again.
    @AfterEach
    void disconnectAndSignOut() throws ReflectiveOperationException {
        Field pool = DatabaseConnection.class.getDeclaredField("pool");
        pool.setAccessible(true);
        ((HikariDataSource) pool.get(null)).close();
        pool.set(null, null);
        UserSession.logout();
    }

    @Test
    void aSaveThatChangesNoRowIsAFailure() {
        RequirementService service = AppContext.getRequirementService();

        assertThrows(CompletionException.class,
                () -> service.updateStudentRequirement("TEST-NO-SUCH-LRN", 1, true).join());
    }
}
