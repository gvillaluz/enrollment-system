package com.enrollmentsystem.viewmodels.academic.schoolyear;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.enums.SchoolYearStatus;
import com.enrollmentsystem.mappers.SchoolYearMapper;
import com.enrollmentsystem.services.SchoolYearService;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.concurrent.CompletableFuture;

public class SchoolYearModuleViewModel {
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);

    private final ObservableList<SchoolYearViewModel> schoolYears = FXCollections.observableArrayList();
    private final SchoolYearService _service = AppContext.getSchoolYearService();

    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }

    public ObservableList<SchoolYearViewModel> getSchoolYears() { return schoolYears; }

    // The open year's name, such as "S.Y. 2026-2027", or null when no year is open
    public String getOpenYear() {
        for (SchoolYearViewModel schoolYear : schoolYears) {
            if (schoolYear.statusProperty().get() == SchoolYearStatus.OPEN) {
                return schoolYear.academicYearProperty().get();
            }
        }
        return null;
    }

    public void loadSchoolYears() {
        isLoading.set(true);
        loadFailed.set(false);

        _service.getAllSchoolYears()
                .thenAccept(schoolYearDTOS -> {
                    Platform.runLater(() -> {
                        schoolYears.setAll(schoolYearDTOS.stream()
                                .map(SchoolYearViewModel::new)
                                .toList());

                        // An older load may have failed while this one was running
                        loadFailed.set(false);
                        isLoading.set(false);
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        schoolYears.clear();
                        loadFailed.set(true);
                        isLoading.set(false);
                    });
                    return null;
                });
    }

    public CompletableFuture<Boolean> openSchoolYear(SchoolYearViewModel schoolYear) {
        return _service.openSchoolYear(SchoolYearMapper.vmToDTO(schoolYear))
                .thenApply(success -> {
                    Platform.runLater(() -> {
                        if (success) {
                            loadSchoolYears();
                        }
                    });
                    return success;
                });
    }
}
