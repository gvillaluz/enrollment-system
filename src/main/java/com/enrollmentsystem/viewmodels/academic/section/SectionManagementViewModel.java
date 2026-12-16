package com.enrollmentsystem.viewmodels.academic.section;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.services.SectionService;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SectionManagementViewModel {
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);

    private final ObservableList<SectionViewModel> sections = FXCollections.observableArrayList();
    private final SectionService _service = AppContext.getSectionService();

    public BooleanProperty loadingProperty() { return isLoading; }

    public BooleanProperty loadFailedProperty() { return loadFailed; }

    public ObservableList<SectionViewModel> getSections() { return sections; }

    public void loadSections() {
        isLoading.set(true);
        loadFailed.set(false);

        _service.getAllSections()
                .thenAccept(sectionDTOS -> {
                    Platform.runLater(() -> {
                        sections.setAll(sectionDTOS.stream()
                                .map(SectionViewModel::new)
                                .toList());

                        // An older load may have failed while this one was running
                        loadFailed.set(false);
                        isLoading.set(false);
                    });
                })
                .exceptionally(ex -> {
                    System.out.println(ex.getMessage());
                    Platform.runLater(() -> {
                        // The table only shows its message when it has no rows
                        sections.clear();
                        loadFailed.set(true);
                        isLoading.set(false);
                    });
                    return null;
                });
    }
}
