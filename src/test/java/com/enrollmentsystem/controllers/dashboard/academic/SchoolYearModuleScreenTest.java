package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.SchoolYearDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.SchoolYearStatus;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.schoolyear.SchoolYearViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real School Year Module screen. The made-up user is not an Admin, so the service
// refuses every load and save before it reaches the database. Each test sets the rows it checks.
@ExtendWith(ApplicationExtension.class)
class SchoolYearModuleScreenTest {
    private Parent screen;
    private SYModuleController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO(0, "Staff", "Test", null, "test-staff", null, Role.ENROLLMENT_STAFF, UserStatus.ACTIVE));
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/SchoolYearModule.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/academic/schoolyearmodule.css").toExternalForm());
        // The content area of a 1366x768 laptop beside the sidebar
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void pageTitleIsManageSchoolYears(FxRobot robot) {
        assertEquals("Manage School Years", robot.lookup(".page-title").queryAs(Label.class).getText());
    }

    @Test
    void screenUsesTheSharedStyleWithNoIdColumn(FxRobot robot) {
        assertTrue(screen.getStyleClass().contains("screen"), "Root should use the shared screen style");
        assertTrue(screen.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "FXML should load shared/screen.css");

        List<String> headers = table(robot).getColumns().stream().map(column -> column.getText()).toList();
        assertEquals(List.of("School year", "Status", "Actions"), headers);

        List<String> mainButtons = robot.lookup(".main-btn").queryAllAs(Button.class).stream().map(Button::getText).toList();
        assertEquals(List.of("Add school year"), mainButtons, "Add school year should be the only orange button");
        Button refreshBtn = robot.lookup("#refreshBtn").queryButton();
        assertTrue(refreshBtn.getStyleClass().contains("quiet-btn"), "Refresh should be quiet");
    }

    @Test
    void rulesCardSitsRightOfTheList(FxRobot robot) {
        assertTrue(robot.lookup("How school years work").tryQuery().isPresent(), "The rules card should have its title");

        List<String> rules = new ArrayList<>();
        for (TextFlow rule : robot.lookup(".help-point").queryAllAs(TextFlow.class)) {
            String words = "";
            for (Node part : rule.getChildren()) {
                words += ((Text) part).getText();
            }
            rules.add(words);
            assertTrue(left(rule) > right(table(robot)), "The rules should be right of the list");
        }
        assertEquals(List.of(
                "Only one school year is open at a time. Enrollments, sections and classlists use it.",
                "Add school year opens the new year and closes the one that's open now.",
                "Make this the open year opens a closed year and closes the one that's open now.",
                "Edit only fixes the years. It doesn't open or close anything."), rules);
    }

    @Test
    void newestSchoolYearIsAtTheTop(FxRobot robot) {
        showYears(robot,
                schoolYear(1, 2024, SchoolYearStatus.CLOSED),
                schoolYear(2, 2026, SchoolYearStatus.OPEN),
                schoolYear(3, 2025, SchoolYearStatus.CLOSED));

        List<String> names = table(robot).getItems().stream().map(year -> year.academicYearProperty().get()).toList();
        assertEquals(List.of("S.Y. 2026-2027", "S.Y. 2025-2026", "S.Y. 2024-2025"), names);
    }

    @Test
    void lineAboveTheListCountsTheSchoolYears(FxRobot robot) {
        showYears(robot,
                schoolYear(1, 2025, SchoolYearStatus.CLOSED),
                schoolYear(2, 2026, SchoolYearStatus.OPEN));
        assertEquals("2 school years", summaryLabel(robot).getText());

        showYears(robot, schoolYear(2, 2026, SchoolYearStatus.OPEN));
        assertEquals("1 school year", summaryLabel(robot).getText());
    }

    @Test
    void onlyTheOpenYearHasTheGreenMark(FxRobot robot) {
        showOneOpenAndOneClosedYear(robot);

        List<Label> badges = List.copyOf(robot.lookup(".table-row-cell .status-badge").queryAllAs(Label.class));
        assertEquals(1, badges.size(), "Only the open year should have a mark");
        assertEquals("Open", badges.get(0).getText());
        assertTrue(badges.get(0).getStyleClass().contains("good"), "Open should be green");
        assertTrue(robot.lookup("Closed").tryQuery().isPresent(), "The closed year should say Closed");
    }

    @Test
    void everyYearHasEditButOnlyAClosedYearHasTheMoreMenu(FxRobot robot) {
        showOneOpenAndOneClosedYear(robot);

        assertEquals(2, rowButtons(robot, "Edit").size(), "Both years should have Edit");
        assertEquals(1, moreButtons(robot).size(), "Only the closed year should have the menu");
        Node closedWord = robot.lookup("Closed").query();
        assertEquals(middle(closedWord), middle(moreButtons(robot).get(0)), 2, "The menu should be on the closed year's row");
    }

    @Test
    void clickingTheWordClosedOpensNothing(FxRobot robot) {
        showOneOpenAndOneClosedYear(robot);
        int windowsBefore = Window.getWindows().size();

        robot.clickOn("Closed");

        assertEquals(windowsBefore, Window.getWindows().size(), "No popup should open");
    }

    @Test
    void makeThisTheOpenYearNamesBothYearsAndAsksFirst(FxRobot robot) {
        showOneOpenAndOneClosedYear(robot);

        chooseMakeThisTheOpenYear(robot);

        assertEquals("Make S.Y. 2025-2026 the open year?", robot.lookup(".dialog-title").queryAs(Label.class).getText());
        assertEquals("S.Y. 2026-2027 will be closed. From now on, enrollments, sections and classlists use S.Y. 2025-2026.",
                robot.lookup("#messageLabel").queryAs(Label.class).getText());
        assertTrue(robot.lookup("#confirmBtn").queryButton().getStyleClass().contains("serious-btn"), "The button should be red");

        robot.clickOn("Cancel");
        assertTrue(robot.lookup(".notification-bar").tryQuery().isEmpty(), "Cancel should do nothing");
    }

    @Test
    void withNoOpenYearTheConfirmPopupStillWarnsAboutClosing(FxRobot robot) {
        showYears(robot, schoolYear(1, 2025, SchoolYearStatus.CLOSED));

        chooseMakeThisTheOpenYear(robot);

        assertEquals("Any open school year will be closed. From now on, enrollments, sections and classlists use S.Y. 2025-2026.",
                robot.lookup("#messageLabel").queryAs(Label.class).getText());
        robot.clickOn("Cancel");
    }

    // The service's refusal shows that confirming really asks it to open the year
    @Test
    void confirmingAsksTheServiceToOpenTheYear(FxRobot robot) {
        showOneOpenAndOneClosedYear(robot);

        chooseMakeThisTheOpenYear(robot);
        robot.clickOn("Make it the open year");
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(robot.lookup("Unauthorized access.").tryQuery().isPresent(), "The service should have been asked");
    }

    @Test
    void emptyListSaysHowToAddTheFirstSchoolYear(FxRobot robot) {
        showYears(robot);

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("No school years yet", stateTitle(placeholder));
        assertEquals("Press Add school year to add the first one.", stateText(placeholder));
    }

    @Test
    void failedLoadShowsTheMessageAndHidesTheCount(FxRobot robot) {
        showYears(robot);
        robot.interact(() -> controller.viewModel.loadFailedProperty().set(true));

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("Couldn't load the list.", stateTitle(placeholder));
        assertEquals("Press Refresh to try again.", stateText(placeholder));
        assertEquals("Refresh", ((Button) placeholder.lookup(".second-btn")).getText());
        assertTrue(robot.lookup(".notification-bar").tryQuery().isPresent(), "A pop-up message should be shown");
        assertTrue(!summaryLabel(robot).isVisible(), "A count would be wrong after a failed load");
    }

    private void chooseMakeThisTheOpenYear(FxRobot robot) {
        assertEquals(1, moreButtons(robot).size(), "The closed year should have a More menu");
        robot.clickOn(moreButtons(robot).get(0));
        // Found by its place in the menu, because the rules card has the same words
        Label menuWords = robot.lookup(".menu-item .label").queryAs(Label.class);
        assertEquals("Make this the open year", menuWords.getText());
        robot.clickOn(menuWords);
    }

    private void showOneOpenAndOneClosedYear(FxRobot robot) {
        showYears(robot,
                schoolYear(1, 2025, SchoolYearStatus.CLOSED),
                schoolYear(2, 2026, SchoolYearStatus.OPEN));
    }

    private void showYears(FxRobot robot, SchoolYearViewModel... years) {
        WaitForAsyncUtils.waitForFxEvents();
        robot.interact(() -> {
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.getSchoolYears().setAll(years);
        });
        WaitForAsyncUtils.waitForFxEvents();
        // The refused first load showed its own message, which must not count for the test
        robot.interact(() -> Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide));
    }

    private SchoolYearViewModel schoolYear(int id, int startYear, SchoolYearStatus status) {
        return new SchoolYearViewModel(new SchoolYearDTO(id, startYear, startYear + 1, status));
    }

    private List<Button> rowButtons(FxRobot robot, String text) {
        Set<Button> buttons = robot.lookup(".table-row-cell .button").queryAllAs(Button.class);
        return buttons.stream().filter(button -> button.isVisible() && text.equals(button.getText())).toList();
    }

    private List<Button> moreButtons(FxRobot robot) {
        Set<Button> buttons = robot.lookup(".table-row-cell .button").queryAllAs(Button.class);
        return buttons.stream()
                .filter(button -> button.isVisible() && "More actions".equals(button.getAccessibleText()))
                .toList();
    }

    private Label summaryLabel(FxRobot robot) {
        Node label = screen.lookup("#summaryLabel");
        assertNotNull(label, "There should be a line above the list");
        return (Label) label;
    }

    private String stateTitle(Node placeholder) {
        Node title = placeholder.lookup(".state-title");
        assertNotNull(title, "The table message should have a bold line");
        return ((Label) title).getText();
    }

    private String stateText(Node placeholder) {
        Node text = placeholder.lookup(".state-text");
        assertNotNull(text, "The table message should say what to do");
        return ((Label) text).getText();
    }

    private TableView<SchoolYearViewModel> table(FxRobot robot) {
        return robot.lookup("#schoolYearTable").queryAs(TableView.class);
    }

    private double left(Node node) {
        return node.localToScene(node.getBoundsInLocal()).getMinX();
    }

    private double right(Node node) {
        return node.localToScene(node.getBoundsInLocal()).getMaxX();
    }

    private double middle(Node node) {
        return node.localToScene(node.getBoundsInLocal()).getCenterY();
    }
}
