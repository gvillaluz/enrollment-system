package com.enrollmentsystem.controllers.dashboard.core;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kordamp.ikonli.javafx.FontIcon;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real main window with a made-up user and checks only the sidebar.
// The Dashboard page behind it may load or fail, depending on the local database.
@ExtendWith(ApplicationExtension.class)
class MainScreenTest {
    private Stage stage;
    private Parent window;

    @Start
    void start(Stage stage) {
        this.stage = stage;
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void staffSeeOnlyTheEnrollmentItemsInOrder(FxRobot robot) {
        open(robot, Role.ENROLLMENT_STAFF);

        assertEquals(List.of(
                "Dashboard",
                "Enrollment",
                "Enrolled Students",
                "Grade 11",
                "Grade 12",
                "Requirements Checklist",
                "Student Records",
                "Classlist Generator"), sidebarWords());
    }

    @Test
    void adminAlsoSeeSchoolSetupAndUsersAndRecordsInOrder(FxRobot robot) {
        open(robot, Role.ADMIN);

        assertEquals(List.of(
                "Dashboard",
                "Enrollment",
                "Enrolled Students",
                "Grade 11",
                "Grade 12",
                "Requirements Checklist",
                "Student Records",
                "Classlist Generator",
                "School Setup",
                "Manage School Years",
                "Manage Tracks",
                "Manage Strands",
                "Manage Sections",
                "Run Batch Sectioning",
                "Users and Records",
                "Manage Users",
                "Archived Records",
                "Audit Trail"), sidebarWords());
    }

    @Test
    void gradeElevenAndTwelveShowWithNoClick(FxRobot robot) {
        open(robot, Role.ENROLLMENT_STAFF);

        assertTrue(isShown(sidebarButton("Grade 11")), "Grade 11 should show as soon as the window opens");
        assertTrue(isShown(sidebarButton("Grade 12")), "Grade 12 should show as soon as the window opens");
    }

    @Test
    void clickingGradeTwelveMarksOnlyGradeTwelve(FxRobot robot) {
        open(robot, Role.ENROLLMENT_STAFF);
        assertEquals(List.of("Dashboard"), markedItems(), "Dashboard should be marked when the window opens");

        robot.clickOn(sidebarButton("Grade 12"));
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(List.of("Grade 12"), markedItems());
    }

    @Test
    void adminMenuScrollsButLogoutStaysInsideTheWindow(FxRobot robot) {
        open(robot, Role.ADMIN);

        ScrollPane menu = (ScrollPane) window.lookup(".sidebar-scroll");
        double menuHeight = menu.getContent().getBoundsInLocal().getHeight();
        assertTrue(menuHeight > menu.getViewportBounds().getHeight(), "The Admin menu should be taller than its space");

        Button logoutButton = robot.lookup("Logout").queryButton();
        Bounds logout = logoutButton.localToScene(logoutButton.getBoundsInLocal());
        assertTrue(logout.getMinY() >= 0, "Logout should not start above the window");
        assertTrue(logout.getMaxY() <= window.getScene().getHeight(), "Logout should end inside the window");
    }

    @Test
    void noTwoItemsShareAnIcon(FxRobot robot) {
        open(robot, Role.ADMIN);

        List<String> icons = new ArrayList<>();
        // Only the sidebar: the page beside it has icons of its own
        for (Node node : window.lookup(".sidebar-container").lookupAll(".ikonli-font-icon")) {
            icons.add(((FontIcon) node).getIconLiteral());
        }
        Set<String> different = new HashSet<>(icons);

        // 12 menu items, the Enrolled Students label and Logout each have one
        assertEquals(14, icons.size(), "Every item but the two grade rows should have an icon");
        assertEquals(14, different.size(), "No two items should share an icon: " + icons);
    }

    private void open(FxRobot robot, Role role) {
        UserSession.login(new UserDTO(0, "Santos", "Maria", null, "test-user", null, role, UserStatus.ACTIVE));
        robot.interact(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/core/Main.fxml"));
                window = loader.load();
                // A maximized window on a 1366x768 laptop, below the Windows taskbar
                Scene scene = new Scene(window, 1366, 689);
                scene.getStylesheets().add(App.class.getResource("styles/core/main.css").toExternalForm());
                stage.setScene(scene);
                stage.show();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    // The headings, the Enrolled Students label and the items the user can see, top to bottom
    private List<String> sidebarWords() {
        List<Node> all = new ArrayList<>();
        all.addAll(window.lookupAll(".sidebar-heading"));
        all.addAll(window.lookupAll(".sidebar-label"));
        all.addAll(window.lookupAll(".sidebar-item"));
        List<Node> shown = new ArrayList<>();
        for (Node node : all) {
            if (isShown(node)) {
                shown.add(node);
            }
        }
        shown.sort(Comparator.comparingDouble(node -> node.localToScene(node.getBoundsInLocal()).getMinY()));

        List<String> words = new ArrayList<>();
        for (Node node : shown) {
            words.add(((Labeled) node).getText());
        }
        return words;
    }

    private List<String> markedItems() {
        List<String> marked = new ArrayList<>();
        for (Node node : window.lookupAll(".sidebar-item")) {
            if (isShown(node) && node.getStyleClass().contains("active")) {
                marked.add(((Labeled) node).getText());
            }
        }
        return marked;
    }

    private Button sidebarButton(String words) {
        for (Node node : window.lookupAll(".sidebar-item")) {
            if (words.equals(((Labeled) node).getText())) {
                return (Button) node;
            }
        }
        throw new AssertionError("The sidebar should have an item called " + words);
    }

    // A node is on screen only if it and every box around it are visible
    private boolean isShown(Node node) {
        Node current = node;
        while (current != null) {
            if (!current.isVisible()) {
                return false;
            }
            current = current.getParent();
        }
        return node.getBoundsInLocal().getHeight() > 0;
    }
}
