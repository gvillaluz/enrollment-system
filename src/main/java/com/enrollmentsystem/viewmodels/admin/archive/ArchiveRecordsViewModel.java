package com.enrollmentsystem.viewmodels.admin.archive;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.ArchiveDTO;
import com.enrollmentsystem.dtos.SchoolYearDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.services.ArchiveService;
import com.enrollmentsystem.utils.filters.ArchiveFilter;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ArchiveRecordsViewModel {
    private final IntegerProperty totalPages = new SimpleIntegerProperty(1);
    private final StringProperty searchValue = new SimpleStringProperty();
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);
    private final IntegerProperty gradeLevel = new SimpleIntegerProperty();
    private final IntegerProperty schoolYearId = new SimpleIntegerProperty();
    private final ObjectProperty<EnrollmentStatus> status = new SimpleObjectProperty<>(EnrollmentStatus.DROPPED); // the picked tab
    private final IntegerProperty droppedCount = new SimpleIntegerProperty();
    private final IntegerProperty archivedCount = new SimpleIntegerProperty();

    private final int PAGE_LIMIT = 15;
    private int latestLoad;

    public ArchiveRecordsViewModel() {
        loadSchoolYears();
    }

    private final ArchiveService _service = AppContext.getArchiveService();
    private final ObservableList<SchoolYearDTO> schoolYearList = FXCollections.observableArrayList();
    private final ObservableList<ArchiveViewModel> archiveRecords = FXCollections.observableArrayList();

    public IntegerProperty totalPagesProperty() { return totalPages; }
    public StringProperty searchValueProperty() { return searchValue; }
    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }
    public IntegerProperty gradeLevelProperty() { return gradeLevel; }
    public IntegerProperty schoolYearIdProperty() { return schoolYearId; }
    public ObjectProperty<EnrollmentStatus> statusProperty() { return status; }
    public IntegerProperty droppedCountProperty() { return droppedCount; }
    public IntegerProperty archivedCountProperty() { return archivedCount; }

    public ObservableList<ArchiveViewModel> getArchiveRecords() { return archiveRecords; }
    public ObservableList<SchoolYearDTO> getSchoolYearList() { return schoolYearList; }

    public void loadSchoolYears() {
        _service.getSchoolYears()
                .thenAccept(schoolYearDTOS -> {
                    Platform.runLater(() -> {
                        // Id 0 means every school year
                        schoolYearList.setAll(new SchoolYearDTO());
                        schoolYearList.addAll(schoolYearDTOS);
                    });
                })
                .exceptionally(ex  -> {
                    System.out.println(ex.getMessage());
                    return null;
                });
    }

    public void loadArchives(int pageIndex) {
        int load = ++latestLoad;
        isLoading.set(true);
        loadFailed.set(false);

        int offset = pageIndex * PAGE_LIMIT;
        var filter = new ArchiveFilter(gradeLevel.get(), schoolYearId.get(), searchValue.get(), status.get(), offset);
        // Each tab's count uses the same name, school year and grade as the list
        var droppedFilter = new ArchiveFilter(gradeLevel.get(), schoolYearId.get(), searchValue.get(), EnrollmentStatus.DROPPED, offset);
        var archivedFilter = new ArchiveFilter(gradeLevel.get(), schoolYearId.get(), searchValue.get(), EnrollmentStatus.ARCHIVED, offset);

        CompletableFuture<Integer> droppedTask = _service.getRowCount(droppedFilter);
        CompletableFuture<Integer> archivedTask = _service.getRowCount(archivedFilter);
        CompletableFuture<List<ArchiveDTO>> archiveTask = _service.getArchiveRecords(filter);

        CompletableFuture.allOf(droppedTask, archivedTask, archiveTask).thenAccept(v -> {
                    int dropped = droppedTask.join();
                    int archived = archivedTask.join();
                    List<ArchiveDTO> archiveDTOS = archiveTask.join();

                    Platform.runLater(() -> {
                        if (load != latestLoad) {
                            return;
                        }
                        droppedCount.set(dropped);
                        archivedCount.set(archived);

                        int totalRows = archived;
                        if (filter.getStatus() == EnrollmentStatus.DROPPED) {
                            totalRows = dropped;
                        }
                        int pages = (int) Math.ceil((double) totalRows / PAGE_LIMIT);
                        totalPages.set(Math.max(pages, 1));

                        archiveRecords.setAll(archiveDTOS.stream()
                                .map(ArchiveViewModel::new)
                                .toList());

                        isLoading.set(false);
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        if (load != latestLoad) {
                            return;
                        }
                        // The table only shows its message when it has no rows
                        archiveRecords.clear();
                        loadFailed.set(true);
                        isLoading.set(false);
                    });
                    System.out.println(ex.getMessage());
                    return null;
                });
    }

    public CompletableFuture<Boolean> restoreRecord(int archiveId, String lrn) {
        if (archiveId == 0 || lrn.isBlank())
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Invalid record.")
            );

        return _service.restoreRecord(archiveId, lrn);
    }

    public CompletableFuture<Boolean> permanentDeleteRecord(int archiveId, String lrn) {
        if (archiveId == 0 || lrn.isBlank())
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Invalid record.")
            );

        return _service.deleteRecord(archiveId, lrn);
    }
}
