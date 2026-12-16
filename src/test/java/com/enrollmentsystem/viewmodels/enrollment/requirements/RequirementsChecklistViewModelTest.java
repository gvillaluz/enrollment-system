package com.enrollmentsystem.viewmodels.enrollment.requirements;

import com.enrollmentsystem.dtos.RequirementSummaryDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// No database connection exists here, so every load and save fails.
@ExtendWith(ApplicationExtension.class)
class RequirementsChecklistViewModelTest {
    private final RequirementsChecklistViewModel viewModel = new RequirementsChecklistViewModel();
    private final List<String> messages = new ArrayList<>();

    @BeforeEach
    void signIn() {
        UserSession.login(new UserDTO());
        viewModel.setOnError(messages::add);
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void aTickThatFailsToSaveIsPutBack(FxRobot robot) {
        RequirementsSummaryViewModel row = madeUpRow(false);
        viewModel.attachListeners(row);

        robot.interact(() -> row.beefProperty().set(true));
        waitForTheDatabaseWork();

        assertFalse(row.beefProperty().get());
        assertEquals(List.of("Couldn't save the tick. Try again."), messages);
    }

    @Test
    void anUntickThatFailsToSaveIsPutBack(FxRobot robot) {
        RequirementsSummaryViewModel row = madeUpRow(true);
        viewModel.attachListeners(row);

        robot.interact(() -> row.beefProperty().set(false));
        waitForTheDatabaseWork();

        assertTrue(row.beefProperty().get());
    }

    // Neither click was saved, so the box must show what it showed before both.
    @Test
    void twoQuickClicksThatBothFailLeaveTheBoxAsItWas(FxRobot robot) {
        RequirementsSummaryViewModel row = madeUpRow(false);
        viewModel.attachListeners(row);

        robot.interact(() -> {
            row.beefProperty().set(true);
            // Waiting here makes the first save fail first, so the test runs the same way every time.
            // The screen cannot react to it until this block ends, so the second click still comes before it.
            ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
            row.beefProperty().set(false);
        });
        waitForTheDatabaseWork();

        assertFalse(row.beefProperty().get());
    }

    @Test
    void aFailedLoadStopsLoadingAndIsMarkedAsFailed() {
        viewModel.loadChecklist(0);
        waitForTheDatabaseWork();

        assertFalse(viewModel.loadingProperty().get());
        assertTrue(viewModel.loadFailedProperty().get());
    }

    // A failure must reach the screen as a failure, not as an empty list of notes.
    @Test
    void notesThatFailToLoadAreReportedAsAFailure() {
        assertThrows(ExecutionException.class,
                () -> viewModel.getRequirementNotes("TEST-0000000001").get(5, TimeUnit.SECONDS));
    }

    @Test
    void emptyMessageNamesSearchTextWhenSearching() {
        viewModel.showEmptyMessage("");
        assertEquals("No students yet", viewModel.emptyTitleProperty().get());
        assertEquals("Enrolled students will appear here.", viewModel.emptyTextProperty().get());

        viewModel.showEmptyMessage("Santos");
        assertEquals("No students match \"Santos\"", viewModel.emptyTitleProperty().get());
        assertEquals("Check the spelling, or clear the search.", viewModel.emptyTextProperty().get());
    }

    private RequirementsSummaryViewModel madeUpRow(boolean beefTicked) {
        return new RequirementsSummaryViewModel(new RequirementSummaryDTO(1, "TEST-0000000001", "Dela Prueba", "Juan", "Santos",
                beefTicked, false, false, false, false, false, false, 0));
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
