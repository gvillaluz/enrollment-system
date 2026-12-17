package com.enrollmentsystem.controllers.shared;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.models.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.io.IOException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens each real list that loads page by page and sets its number of pages by hand. Nothing is saved.
// Manage Users has its own page tests.
@ExtendWith(ApplicationExtension.class)
class PageButtonsTest {
    private Stage stage;
    private Pagination pagination;
    private Region bar;

    @Start
    void start(Stage stage) {
        this.stage = stage;
        UserDTO admin = new UserDTO();
        admin.setRole(Role.ADMIN);
        UserSession.login(admin);
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void enrolledStudents(FxRobot robot) {
        open(robot, "enrollment/Enrollment", "enrollment/enrollment");
        checkButtonsHideOnOnePage(robot);
        assertEquals(0, bar.getHeight(), 0.01, "The hidden buttons should leave no gap");
    }

    @Test
    void requirementsChecklist(FxRobot robot) {
        open(robot, "enrollment/RequirementsChecklist", "enrollment/requirementschecklist");
        checkButtonsHideOnOnePage(robot);
        assertEquals(0, bar.getHeight(), 0.01, "The hidden buttons should leave no gap");
    }

    @Test
    void archivedRecords(FxRobot robot) {
        open(robot, "admin/ArchivedRecords", "admin/archivedrecords");
        checkButtonsHideOnOnePage(robot);
        assertEquals(0, bar.getHeight(), 0.01, "The hidden buttons should leave no gap");
    }

    @Test
    void auditTrail(FxRobot robot) {
        open(robot, "admin/AuditTrail", "admin/audittrail");
        checkButtonsHideOnOnePage(robot);
        assertEquals(0, bar.getHeight(), 0.01, "The hidden buttons should leave no gap");
    }

    @Test
    void studentRecordsKeepsTheBarForTheWordsOnIt(FxRobot robot) {
        open(robot, "enrollment/StudentRecords", "enrollment/studentrecords");
        checkButtonsHideOnOnePage(robot);
        // "Showing 1–5 of 5" sits on this bar
        assertTrue(bar.getHeight() > 30, "The bar should stay for the words on it");
    }

    // Ends with one page showing
    private void checkButtonsHideOnOnePage(FxRobot robot) {
        showPages(robot, 2);
        assertTrue(bar.isVisible(), "Two pages need page buttons");

        showPages(robot, 1);
        assertFalse(bar.isVisible(), "One page needs no page buttons");
        TableView<?> table = robot.lookup(".table-view").queryAs(TableView.class);
        assertTrue(table.isVisible() && table.getHeight() > 100, "The list itself should stay");

        showPages(robot, 2);
        assertTrue(bar.isVisible(), "The buttons should come back");

        showPages(robot, 1);
    }

    private void open(FxRobot robot, String view, String style) {
        robot.interact(() -> {
            try {
                Parent screen = FXMLLoader.load(App.class.getResource("views/dashboard/" + view + ".fxml"));
                screen.getStylesheets().add(App.class.getResource("styles/" + style + ".css").toExternalForm());
                Scene scene = new Scene(screen, 1116, 620);
                scene.getStylesheets().add(App.class.getResource("styles/core/main.css").toExternalForm());
                stage.setScene(scene);
                stage.show();
            } catch (IOException e) {
                throw new AssertionError("Could not open " + view, e);
            }
        });
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();

        pagination = robot.lookup(".pagination").queryAs(Pagination.class);
        bar = robot.lookup(".pagination-control").queryAs(Region.class);
    }

    private void showPages(FxRobot robot, int pages) {
        robot.interact(() -> {
            pagination.pageCountProperty().unbind();
            pagination.setPageCount(pages);
            stage.getScene().getRoot().applyCss();
            stage.getScene().getRoot().layout();
        });
        WaitForAsyncUtils.waitForFxEvents();
    }
}
