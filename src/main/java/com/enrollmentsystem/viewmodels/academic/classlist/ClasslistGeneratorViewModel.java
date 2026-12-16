package com.enrollmentsystem.viewmodels.academic.classlist;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.ClasslistRecordDTO;
import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.services.ClasslistService;
import com.enrollmentsystem.services.SectionService;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ClasslistGeneratorViewModel {
    private final IntegerProperty gradeLevel = new SimpleIntegerProperty();
    private final IntegerProperty sectionId = new SimpleIntegerProperty();
    private final StringProperty sectionName = new SimpleStringProperty();
    private final BooleanProperty isLoading = new SimpleBooleanProperty(false);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);
    private final BooleanProperty noSections = new SimpleBooleanProperty(false);
    private final StringProperty schoolYear = new SimpleStringProperty();
    private final StringProperty summary = new SimpleStringProperty("");
    // The section of the list on screen. The dropdown may have changed since it was shown.
    private final StringProperty loadedSectionName = new SimpleStringProperty();

    private final ObservableList<ClasslistRecordViewModel> classlist = FXCollections.observableArrayList();
    private final ObservableList<SectionDTO> sections = FXCollections.observableArrayList();

    private final ClasslistService _service = AppContext.getClasslistService();
    private final SectionService _secService = AppContext.getSectionService();

    public ClasslistGeneratorViewModel() {
        loadSections();
    }

    public IntegerProperty gradeLevelProperty() { return gradeLevel; }
    public IntegerProperty sectionIdProperty() { return sectionId; }
    public StringProperty sectionNameProperty() { return sectionName; }
    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }
    public BooleanProperty noSectionsProperty() { return noSections; }
    public StringProperty schoolYearProperty() { return schoolYear; }
    public StringProperty summaryProperty() { return summary; }
    public StringProperty loadedSectionNameProperty() { return loadedSectionName; }

    public ObservableList<ClasslistRecordViewModel> getClasslist() { return classlist; }
    public ObservableList<SectionDTO> getSections() { return sections; }

    public void refresh() {
        // With no sections on screen, they failed to load or an Admin may have made them since
        if (sections.isEmpty()) {
            loadSections();
        } else {
            loadClasslist();
        }
    }

    private void loadSections() {
        isLoading.set(true);
        loadFailed.set(false);

        // The page heading and the export use it. If the database is down, the section check below reports it
        _service.getActiveSchoolYear()
                .thenAccept(year -> Platform.runLater(() -> schoolYear.set(year)));

        _service.checkSectionsExists()
                .thenCompose(exists -> {
                    if (exists) {
                        return _secService.getAllSections();
                    }
                    return CompletableFuture.completedFuture(List.<SectionDTO>of());
                })
                .thenAccept(sectionDTOS -> Platform.runLater(() -> {
                    sections.setAll(sectionDTOS);
                    noSections.set(sectionDTOS.isEmpty());
                    // An older load may have failed while this one was running
                    loadFailed.set(false);
                    isLoading.set(false);
                }))
                .exceptionally(ex -> {
                    Platform.runLater(this::showLoadFailed);
                    return null;
                });
    }

    private void showLoadFailed() {
        // The table only shows its message when it has no rows
        classlist.clear();
        summary.set("");
        noSections.set(false);
        loadFailed.set(true);
        isLoading.set(false);
    }

    public CompletableFuture<Boolean> loadClasslist() {
        if (gradeLevel.get() <= 0 || sectionId.get() <= 0)
            return CompletableFuture.failedFuture(new IllegalArgumentException("Fields must not be empty."));

        isLoading.set(true);
        loadFailed.set(false);

        // The line names the section that was loaded, even if the dropdown changes later
        String shownSectionName = sectionName.get();

        return _service.getClasslistRecords(gradeLevel.get(), sectionId.get())
                .thenApply(classlistRecordDTOS -> {
                    Platform.runLater(() -> {
                        classlist.setAll(classlistRecordDTOS.stream()
                                .map(ClasslistRecordViewModel::new)
                                .toList());
                        this.loadedSectionName.set(shownSectionName);
                        summary.set(summaryFor(shownSectionName, classlist.size()));

                        // An older load may have failed while this one was running
                        loadFailed.set(false);
                        isLoading.set(false);
                    });

                    return true;
                })
                .exceptionally(ex -> {
                    Platform.runLater(this::showLoadFailed);
                    return false;
                });
    }

    public void clearFields() {
        gradeLevel.set(0);
        sectionId.set(0);
        classlist.clear();
        summary.set("");

        // Keep the failed message while the sections still haven't loaded
        if (!sections.isEmpty()) {
            loadFailed.set(false);
        }
    }

    public static String summaryFor(String sectionName, int studentCount) {
        if (studentCount == 1) {
            return sectionName + " · 1 student";
        }
        return sectionName + " · " + studentCount + " students";
    }

    public String getSuggestedExportFileName() {
        return loadedSectionName.get() + " - " + schoolYear.get() + ".xlsx";
    }

    public CompletableFuture<Boolean> exportClasslist(File file) {
        List<ClasslistRecordDTO> dtos = classlist.stream()
                .map(cl -> {
                    return new ClasslistRecordDTO(
                            cl.lrnProperty().get(),
                            cl.lastNameProperty().get(),
                            cl.firstNameProperty().get(),
                            cl.middleNameProperty().get(),
                            cl.genderProperty().get(),
                            cl.gradeLevelProperty().get(),
                            cl.sectionIdProperty().get(),
                            cl.sectionNameProperty().get()
                    );
                })
                .sorted(Comparator.comparing(ClasslistRecordDTO::getGender)
                        .thenComparing(ClasslistRecordDTO::getLastName))
                .toList();

        return _service.exportRecord(dtos, file, loadedSectionName.get(), schoolYear.get());
    }
}
