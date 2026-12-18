package com.enrollmentsystem.viewmodels.admin.archive;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.ArchiveDTO;
import com.enrollmentsystem.dtos.SchoolYearDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.services.ArchiveService;
import com.enrollmentsystem.utils.filters.ArchiveFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// Checks that an older load finishing late does not replace a newer one. No database.
// The real service cannot be made to answer in a chosen order, so a stand-in holds each answer back.
// ApplicationExtension starts JavaFX, which a load needs to report back to the screen.
@ExtendWith(ApplicationExtension.class)
class ArchiveRecordsViewModelTest {
    private final HeldBackService service = new HeldBackService();
    private Object realService;
    private ArchiveRecordsViewModel viewModel;

    private final ArchiveDTO droppedRow = new ArchiveDTO(1, "100000000001", "Reyes", "Ana", "",
            1, "2025-2026", 11, Semester.FIRST, 1, "ACAD", 1, "STEM", EnrollmentStatus.DROPPED);
    private final ArchiveDTO archivedRow = new ArchiveDTO(2, "100000000002", "Cruz", "Ben", "",
            1, "2025-2026", 11, Semester.FIRST, 1, "ACAD", 1, "STEM", EnrollmentStatus.ARCHIVED);

    @BeforeEach
    void useTheStandInService() throws ReflectiveOperationException {
        Field field = AppContext.class.getDeclaredField("archiveService");
        field.setAccessible(true);
        realService = field.get(null);
        field.set(null, service);
        viewModel = new ArchiveRecordsViewModel();
    }

    @AfterEach
    void putTheRealServiceBack() throws ReflectiveOperationException {
        Field field = AppContext.class.getDeclaredField("archiveService");
        field.setAccessible(true);
        field.set(null, realService);
    }

    @Test
    void anOlderListArrivingLateDoesNotReplaceTheNewerTab() {
        startArchivedThenDroppedLoads();

        service.heldLists.get(1).complete(List.of(droppedRow));
        WaitForAsyncUtils.waitForFxEvents();
        service.heldLists.get(0).complete(List.of(archivedRow));
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(1, viewModel.getArchiveRecords().size());
        assertEquals("100000000001", viewModel.getArchiveRecords().get(0).lrnProperty().get());
        assertEquals(EnrollmentStatus.DROPPED, viewModel.statusProperty().get());
    }

    @Test
    void anOlderLoadFailingLateDoesNotShowTheError() {
        startArchivedThenDroppedLoads();

        service.heldLists.get(1).complete(List.of(droppedRow));
        WaitForAsyncUtils.waitForFxEvents();
        service.heldLists.get(0).completeExceptionally(new RuntimeException("made-up failure"));
        WaitForAsyncUtils.waitForFxEvents();

        assertFalse(viewModel.loadFailedProperty().get());
        assertEquals(1, viewModel.getArchiveRecords().size());
        assertEquals("100000000001", viewModel.getArchiveRecords().get(0).lrnProperty().get());
    }

    // The user opens Archived, then switches to Dropped before the first answer comes back
    private void startArchivedThenDroppedLoads() {
        viewModel.statusProperty().set(EnrollmentStatus.ARCHIVED);
        viewModel.loadArchives(0);
        viewModel.statusProperty().set(EnrollmentStatus.DROPPED);
        viewModel.loadArchives(0);
    }

    // Answers counts at once and keeps each list answer until the test releases it
    private static class HeldBackService extends ArchiveService {
        final List<CompletableFuture<List<ArchiveDTO>>> heldLists = new ArrayList<>();

        HeldBackService() {
            super(null, null, null, null);
        }

        @Override
        public CompletableFuture<Integer> getRowCount(ArchiveFilter filter) {
            return CompletableFuture.completedFuture(1);
        }

        @Override
        public CompletableFuture<List<SchoolYearDTO>> getSchoolYears() {
            return CompletableFuture.completedFuture(List.of());
        }

        @Override
        public CompletableFuture<List<ArchiveDTO>> getArchiveRecords(ArchiveFilter filter) {
            CompletableFuture<List<ArchiveDTO>> held = new CompletableFuture<>();
            heldLists.add(held);
            return held;
        }
    }
}
