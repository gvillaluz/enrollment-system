package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.section.SectionViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableView;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Manage Sections screen. No database connection exists here, so the load fails.
@ExtendWith(ApplicationExtension.class)
class SectionManagementScreenTest {
    private Parent screen;
    private SectionManagementController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/ManageSections.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/academic/managesections.css").toExternalForm());
        stage.setScene(new Scene(screen, 1116, 600));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void aFailedLoadSaysSoInsteadOfNoSections(FxRobot robot) {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();

        TableView<?> table = robot.lookup(".table-view").queryTableView();
        Node placeholder = table.getPlaceholder();
        assertFalse(placeholder instanceof ProgressIndicator, "The spinner should have stopped");
        assertTrue(placeholder instanceof Label, "The table should show a message");
        assertEquals("Couldn't load the list. Press Refresh to try again.", ((Label) placeholder).getText());
        assertTrue(robot.lookup(".notification-bar").tryQuery().isPresent(), "A pop-up message should be shown");
    }

    @Test
    void aFailedRefreshReplacesTheRowsWithTheMessage(FxRobot robot) {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        TableView<SectionViewModel> table = robot.lookup(".table-view").queryTableView();
        // A made-up section that was on screen before the Refresh
        SectionDTO shown = new SectionDTO(7, "Maharlika", 1, "2026-2027", 3, "STEM", "Room 101");
        robot.interact(() -> table.getItems().setAll(new SectionViewModel(shown)));

        robot.interact(() -> controller.onRefresh(null));
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(table.getItems().isEmpty(), "The old rows should be gone so the message can show");
        assertEquals("Couldn't load the list. Press Refresh to try again.", ((Label) table.getPlaceholder()).getText());
    }
}
