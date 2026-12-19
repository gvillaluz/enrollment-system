package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.config.AppConfig;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.admin.user.UserViewModel;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Manage Users screen as a made-up Admin (Jose, user 1). The database may or may not answer,
// so each test waits for that work to finish, then sets the rows it checks. Nothing is saved.
@ExtendWith(ApplicationExtension.class)
class UserManagementScreenTest {
    private static final int YOUR_ID = 1;

    private Parent screen;
    private UserManagementController controller;

    @Start
    void start(Stage stage) throws Exception {
        signInAs(Role.ADMIN);
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/admin/ManageUsers.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/admin/manageusers.css").toExternalForm());
        // The content area of a 1366x768 laptop beside the sidebar
        Scene scene = new Scene(screen, 1116, 620);
        scene.getStylesheets().add(App.class.getResource("styles/core/main.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void screenUsesTheSharedStyleWithTheRolePickerLeftOfTheTable(FxRobot robot) {
        showUsers(robot, fiveUsers());

        assertTrue(screen.getStyleClass().contains("screen"), "Root should use the shared screen style");
        assertTrue(robot.lookup("Manage Users").tryQuery().isPresent(), "Page title should be shown");
        assertEquals(List.of("Add user"), words(robot, ".main-btn"), "Add user should be the only orange button");
        assertEquals(List.of("Refresh"), words(robot, ".quiet-btn"));

        List<String> headers = table(robot).getColumns().stream().map(column -> column.getText()).toList();
        assertEquals(List.of("Name", "Username", "Role", "Status", "Actions"), headers);

        Node picker = robot.lookup(".group-picker").tryQuery()
                .orElseThrow(() -> new AssertionError("The role picker should be shown"));
        Bounds pickerBounds = picker.localToScene(picker.getBoundsInLocal());
        Bounds tableBounds = table(robot).localToScene(table(robot).getBoundsInLocal());
        assertTrue(pickerBounds.getMaxX() < tableBounds.getMinX(), "The picker should be on the left of the table");
    }

    @Test
    void pickerCountsEachRoleAndShowsOnlyItsUsersWithoutLoadingAgain(FxRobot robot) {
        showUsers(robot, fiveUsers());

        // 2 Admins (Jose, Liza) and 3 Enrollment Staff (Ana, Carla, Paolo); only Paolo is inactive
        assertEquals(List.of("All users, 5", "Administrators, 2", "Enrollment Staff, 3"), pickerRows(robot));
        assertEquals("All users · 5 users · 1 inactive", summary(robot));

        robot.clickOn(pickerRow(robot, "Administrators"));
        assertEquals(List.of("jvillanueva", "lmendoza"), shownUsernames(robot));
        assertEquals("Administrators · 2 users", summary(robot));

        robot.clickOn(pickerRow(robot, "Enrollment Staff"));
        assertEquals(List.of("areyes", "caquino", "pgarcia"), shownUsernames(robot));
        assertEquals("Enrollment Staff · 3 users · 1 inactive", summary(robot));
        assertFalse(controller.viewModel.loadingProperty().get(), "Picking a role should not load the list again");
        assertEquals(5, controller.viewModel.getUserList().size(), "The loaded list should stay as it was");
    }

    @Test
    void nameIsOneColumnAndYourOwnRowSaysYou(FxRobot robot) {
        showUsers(robot, fiveUsers());

        // Paolo has no middle name
        assertEquals("Villanueva, Jose Ramos · you", cell(robot, 0, 0).getText());
        assertEquals("Reyes, Ana Cruz", cell(robot, 2, 0).getText());
        assertEquals("Garcia, Paolo", cell(robot, 4, 0).getText());
        assertEquals("Administrator", cell(robot, 0, 2).getText());
    }

    @Test
    void statusShowsItsMarkAndClickingItDoesNothing(FxRobot robot) {
        showUsers(robot, fiveUsers());

        Label active = statusLabel(robot, 2);
        assertEquals("Active", active.getText());
        assertTrue(active.getStyleClass().contains("good"), "Active should be green");
        Label inactive = statusLabel(robot, 4);
        assertEquals("Inactive", inactive.getText());
        assertFalse(inactive.getStyleClass().contains("good"), "Inactive should be gray");

        robot.clickOn(active);
        assertTrue(robot.lookup("#confirmBtn").tryQuery().isEmpty(), "Clicking the Status word should open nothing");
    }

    @Test
    void yourOwnRowHasEditButNoMoreMenu(FxRobot robot) {
        showUsers(robot, fiveUsers());

        assertTrue(rowButton(robot, 0, "Edit").isVisible(), "Your own row should have Edit");
        assertFalse(rowButton(robot, 0, "More actions").isVisible(), "Your own row should have no More menu");
        assertTrue(rowButton(robot, 1, "More actions").isVisible(), "Other rows should have a More menu");
    }

    @Test
    void moreMenuOffersDeactivateForAnActiveUserAndActivateForAnInactiveOne(FxRobot robot) {
        showUsers(robot, fiveUsers());

        robot.clickOn(rowButton(robot, 2, "More actions"));
        assertEquals(List.of("Reset password", "Deactivate"), menuWords(robot));
        robot.clickOn("Deactivate");
        assertEquals("Deactivate Ana Reyes?", labelWords(robot, "#titleLabel"));
        robot.clickOn("Cancel");

        robot.clickOn(rowButton(robot, 4, "More actions"));
        assertEquals(List.of("Reset password", "Activate"), menuWords(robot));
        robot.clickOn("Activate");
        assertEquals("Activate Paolo Garcia?", labelWords(robot, "#titleLabel"));
        robot.clickOn("Cancel");
    }

    @Test
    void resetPopupNamesThePersonAndNeverShowsTheStartingPassword(FxRobot robot) {
        showUsers(robot, fiveUsers());

        robot.clickOn(rowButton(robot, 2, "More actions"));
        robot.clickOn("Reset password");

        assertEquals("Reset Ana Reyes's password?", labelWords(robot, "#titleLabel"));
        String message = labelWords(robot, "#messageLabel");
        assertFalse(message.contains(AppConfig.DEFAULT_PASSWORD), "The starting password must not be shown");
        assertEquals("Ana Reyes's password goes back to the school's starting password. "
                + "Ana Reyes must choose a new one at the next login.", message);
        Button confirmBtn = robot.lookup("#confirmBtn").queryButton();
        assertEquals("Reset password", confirmBtn.getText());
        assertTrue(confirmBtn.getStyleClass().contains("serious-btn"), "Reset password should be the red button");
        robot.clickOn("Cancel");
    }

    // The service refuses anyone who is not an Admin, so its refusal shows that confirming really asks it.
    // It also keeps the database untouched.
    @Test
    void confirmingAResetAsksTheService(FxRobot robot) {
        showUsers(robot, fiveUsers());
        signInAs(Role.ENROLLMENT_STAFF);

        robot.clickOn(rowButton(robot, 2, "More actions"));
        robot.clickOn("Reset password");
        robot.clickOn("#confirmBtn");
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(robot.lookup("Unauthorized Access.").tryQuery().isPresent(), "The service should have been asked");
    }

    @Test
    void confirmingADeactivateAsksTheService(FxRobot robot) {
        showUsers(robot, fiveUsers());
        signInAs(Role.ENROLLMENT_STAFF);

        robot.clickOn(rowButton(robot, 2, "More actions"));
        robot.clickOn("Deactivate");
        robot.clickOn("#confirmBtn");
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(robot.lookup("Unauthorized Access.").tryQuery().isPresent(), "The service should have been asked");
    }

    @Test
    void aStatusChangeUpdatesTheWordAndTheCountAndKeepsThePage(FxRobot robot) {
        showUsers(robot, staffUsers(16));
        robot.interact(() -> pagination(robot).setCurrentPageIndex(1));
        assertEquals(List.of("staff16"), shownUsernames(robot));

        robot.interact(() -> controller.viewModel.getUserList().get(15).statusProperty().set(UserStatus.INACTIVE));

        assertEquals("Inactive", statusLabel(robot, 0).getText());
        assertFalse(statusLabel(robot, 0).getStyleClass().contains("good"), "The green mark should turn gray");
        assertEquals("All users · 16 users · 1 inactive", summary(robot));
        assertEquals(List.of("staff16"), shownUsernames(robot), "A status change should stay on the same page");
    }

    @Test
    void fifteenUsersFitOnePageSoThePageButtonsAreHidden(FxRobot robot) {
        showUsers(robot, staffUsers(15));

        assertEquals(15, table(robot).getItems().size());
        assertFalse(robot.lookup(".pagination-control").query().isVisible(), "One page needs no page buttons");
    }

    @Test
    void sixteenUsersMakeTwoPagesAndPickingARoleGoesBackToTheFirst(FxRobot robot) {
        List<UserViewModel> users = new ArrayList<>(staffUsers(16));
        users.add(user(17, "Mendoza", "Liza", "Bautista", "lmendoza", Role.ADMIN, UserStatus.ACTIVE));
        showUsers(robot, users);
        assertEquals(15, shownUsernames(robot).size());
        assertTrue(robot.lookup(".pagination-control").query().isVisible(), "Two pages need page buttons");

        robot.clickOn(pageButton(robot, "2"));
        assertEquals(List.of("staff16", "lmendoza"), shownUsernames(robot));

        robot.clickOn(pickerRow(robot, "Enrollment Staff"));
        assertEquals(0, pagination(robot).getCurrentPageIndex());
        assertEquals(15, shownUsernames(robot).size());
        assertEquals("staff1", shownUsernames(robot).get(0));

        robot.clickOn(pickerRow(robot, "Administrators"));
        assertEquals(List.of("lmendoza"), shownUsernames(robot));
        assertFalse(robot.lookup(".pagination-control").query().isVisible(), "One Admin needs no page buttons");
    }

    @Test
    void emptyListSaysHowToAddAUser(FxRobot robot) {
        showUsers(robot, List.of());

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("No users yet", stateWords(placeholder, ".state-title"));
        assertEquals("Press Add user to add the first one.", stateWords(placeholder, ".state-text"));
    }

    @Test
    void aFailedLoadSaysSoHidesTheCountsAndUnlocksThePageButtons(FxRobot robot) {
        showUsers(robot, fiveUsers());
        // The service refuses anyone who is not an Admin, so this load really fails
        signInAs(Role.ENROLLMENT_STAFF);

        robot.clickOn("Refresh");
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(table(robot).getItems().isEmpty(), "Old rows should be removed");
        Node placeholder = table(robot).getPlaceholder();
        assertEquals("Couldn't load the list.", stateWords(placeholder, ".state-title"));
        assertEquals("Press Refresh to try again.", stateWords(placeholder, ".state-text"));
        assertEquals("Refresh", ((Button) placeholder.lookup(".second-btn")).getText());
        assertFalse(robot.lookup(".group-picker").query().isVisible(), "The picker's counts would be wrong");
        assertFalse(robot.lookup("#summaryLabel").query().isVisible(), "The count above the list would be wrong");
        assertFalse(pagination(robot).isDisabled(), "Page buttons should be unlocked");
        assertTrue(robot.lookup("Couldn't load the list. Press Refresh to try again.").tryQuery().isPresent(),
                "A red pop-up message should show");
    }

    private void signInAs(Role role) {
        UserDTO user = new UserDTO();
        user.setUserId(YOUR_ID);
        user.setRole(role);
        UserSession.login(user);
    }

    private List<UserViewModel> fiveUsers() {
        return List.of(
                user(YOUR_ID, "Villanueva", "Jose", "Ramos", "jvillanueva", Role.ADMIN, UserStatus.ACTIVE),
                user(2, "Mendoza", "Liza", "Bautista", "lmendoza", Role.ADMIN, UserStatus.ACTIVE),
                user(3, "Reyes", "Ana", "Cruz", "areyes", Role.ENROLLMENT_STAFF, UserStatus.ACTIVE),
                user(4, "Aquino", "Carla", "Flores", "caquino", Role.ENROLLMENT_STAFF, UserStatus.ACTIVE),
                user(5, "Garcia", "Paolo", "", "pgarcia", Role.ENROLLMENT_STAFF, UserStatus.INACTIVE));
    }

    // Active Enrollment Staff with the usernames staff1, staff2 and so on
    private List<UserViewModel> staffUsers(int count) {
        List<UserViewModel> users = new ArrayList<>();
        for (int number = 1; number <= count; number++) {
            users.add(user(100 + number, "Santos", "Maria", "Lopez", "staff" + number,
                    Role.ENROLLMENT_STAFF, UserStatus.ACTIVE));
        }
        return users;
    }

    private UserViewModel user(int id, String last, String first, String middle, String username, Role role, UserStatus status) {
        return new UserViewModel(new UserDTO(id, last, first, middle, username, null, role, status));
    }

    // Waits for the screen's own load, so it can't replace the rows handed over here
    private void showUsers(FxRobot robot, List<UserViewModel> users) {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        robot.interact(() -> {
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.getUserList().setAll(users);
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    private List<String> pickerRows(FxRobot robot) {
        List<String> rows = new ArrayList<>();
        for (Button row : robot.lookup(".picker-row").queryAllAs(Button.class)) {
            rows.add(row.getAccessibleText());
        }
        return rows;
    }

    private Node pickerRow(FxRobot robot, String role) {
        return robot.lookup(".picker-row").match(node -> node.getAccessibleText().startsWith(role + ","))
                .tryQuery()
                .orElseThrow(() -> new AssertionError("No picker row for " + role));
    }

    private ToggleButton pageButton(FxRobot robot, String number) {
        for (ToggleButton button : robot.lookup(".pagination-control .toggle-button").queryAllAs(ToggleButton.class)) {
            if (number.equals(button.getText())) {
                return button;
            }
        }
        throw new AssertionError("No page button " + number);
    }

    private List<String> shownUsernames(FxRobot robot) {
        List<String> usernames = new ArrayList<>();
        for (UserViewModel user : table(robot).getItems()) {
            usernames.add(user.usernameProperty().get());
        }
        return usernames;
    }

    private TableCell<?, ?> cell(FxRobot robot, int row, int column) {
        for (TableCell<?, ?> cell : robot.lookup("#userTable .table-cell").queryAllAs(TableCell.class)) {
            if (cell.getIndex() == row && cell.getTableColumn() == table(robot).getColumns().get(column)) {
                return cell;
            }
        }
        throw new AssertionError("No cell in row " + row + ", column " + column);
    }

    private Label statusLabel(FxRobot robot, int row) {
        Node label = cell(robot, row, 3).lookup(".status-badge");
        if (label == null) {
            throw new AssertionError("The status should have its mark");
        }
        return (Label) label;
    }

    // Finds a row's button by its words, or by its tooltip words when it only has an icon
    private Button rowButton(FxRobot robot, int row, String words) {
        for (Node node : cell(robot, row, 4).lookupAll(".button")) {
            Button button = (Button) node;
            if (words.equals(button.getText()) || words.equals(button.getAccessibleText())) {
                return button;
            }
        }
        throw new AssertionError("Row " + row + " has no " + words + " button");
    }

    private List<String> menuWords(FxRobot robot) {
        List<String> words = new ArrayList<>();
        for (Label label : robot.lookup(".menu-item .label").queryAllAs(Label.class)) {
            if (label.getParent().isVisible() && !label.getText().isEmpty()) {
                words.add(label.getText());
            }
        }
        return words;
    }

    private List<String> words(FxRobot robot, String styleClass) {
        List<String> words = new ArrayList<>();
        for (Button button : robot.lookup(styleClass).queryAllAs(Button.class)) {
            words.add(button.getText());
        }
        return words;
    }

    private String labelWords(FxRobot robot, String id) {
        return robot.lookup(id).queryAs(Label.class).getText();
    }

    private String summary(FxRobot robot) {
        Node label = robot.lookup("#summaryLabel").tryQuery()
                .orElseThrow(() -> new AssertionError("The line above the list should be shown"));
        return ((Label) label).getText();
    }

    private String stateWords(Node placeholder, String styleClass) {
        Node label = placeholder.lookup(styleClass);
        if (label == null) {
            throw new AssertionError("The table message should have a " + styleClass + " line");
        }
        return ((Label) label).getText();
    }

    private Pagination pagination(FxRobot robot) {
        return robot.lookup("#pagination").queryAs(Pagination.class);
    }

    private TableView<UserViewModel> table(FxRobot robot) {
        return robot.lookup("#userTable").queryAs(TableView.class);
    }
}
