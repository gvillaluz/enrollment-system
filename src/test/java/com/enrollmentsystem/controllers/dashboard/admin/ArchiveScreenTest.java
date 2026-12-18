package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.ArchiveDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.admin.archive.ArchiveViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.controlsfx.control.textfield.CustomTextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kordamp.ikonli.javafx.FontIcon;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

// Opens the real Archived Records screen as an Admin. No database connection exists here, so every load fails.
@ExtendWith(ApplicationExtension.class)
class ArchiveScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        UserDTO admin = new UserDTO();
        admin.setRole(Role.ADMIN);
        UserSession.login(admin);
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        Parent screen = new FXMLLoader(App.class.getResource("views/dashboard/admin/ArchivedRecords.fxml")).load();
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void aFailedLoadSaysSoAndUnlocksThePageButtons(FxRobot robot) {
        waitForTheLoad();

        String message = "Couldn't load the list. Press Refresh to try again.";
        Node placeholder = table(robot).getPlaceholder();
        assertInstanceOf(VBox.class, placeholder, "The table should show words, not a spinner");
        assertEquals("Couldn't load the list.", robot.from(placeholder).lookup(".state-title").queryAs(Label.class).getText());
        assertEquals("Press Refresh to try again.", robot.from(placeholder).lookup(".state-text").queryAs(Label.class).getText());
        assertFalse(robot.lookup("#pagination").queryAs(Pagination.class).isDisabled(), "Page buttons should be unlocked");

        long popUps = robot.lookup(".notification-bar.error .label").queryAllAs(Label.class).stream()
                .filter(popUp -> message.equals(popUp.getText()))
                .count();
        assertEquals(1, popUps, "One red pop-up message should show");
    }

    @Test
    void aFailedLoadRemovesTheOldRows(FxRobot robot) {
        waitForTheLoad();
        ArchiveViewModel oldRow = new ArchiveViewModel(new ArchiveDTO(1, "TEST-0000000001", "Dela Prueba", "Juan", "Santos",
                1, "1990-1991", 11, Semester.fromString("1st"), 1, "TST", 1, "TSTS", EnrollmentStatus.ARCHIVED));
        robot.interact(() -> table(robot).getItems().add(oldRow));

        robot.interact(() -> robot.lookup("#refreshBtn").queryButton().fire());
        waitForTheLoad();

        assertEquals(0, table(robot).getItems().size());
    }

    @Test
    void theColumnsAreTheOnesStaffUseWithNoStatus(FxRobot robot) {
        List<String> headers = table(robot).getColumns().stream().map(TableColumn::getText).toList();

        assertEquals(List.of("LRN", "Name", "School year", "Grade", "Semester", "Track", "Strand", "Actions"), headers);
        // School year and Grade only: the Status dropdown is gone
        assertEquals(2, robot.lookup(".combo-box").queryAll().size());
    }

    @Test
    void theNameSearchHasAMagnifierInside(FxRobot robot) {
        CustomTextField search = robot.lookup("#searchField").queryAs(CustomTextField.class);
        FontIcon icon = (FontIcon) ((StackPane) search.getLeft()).getChildren().get(0);

        assertEquals("fas-search", icon.getIconLiteral());
    }

    private void waitForTheLoad() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private TableView<ArchiveViewModel> table(FxRobot robot) {
        return robot.lookup("#archiveTable").queryTableView();
    }
}
