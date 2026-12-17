package com.enrollmentsystem.viewmodels.academic.strand;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.services.StrandService;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.concurrent.CompletableFuture;

public class StrandManagementViewModel {
    private final StrandService _service = AppContext.getStrandService();
    private final ObservableList<StrandViewModel> strands = FXCollections.observableArrayList();
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);

    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);

    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }

    public ObservableList<StrandViewModel> getStrands() { return strands; }

    public void loadStrands() {
        isLoading.set(true);
        loadFailed.set(false);
        _service.loadStrands()
                .thenAccept(strandDTOS -> {
                    Platform.runLater(() -> {
                        strands.setAll(strandDTOS.stream()
                                .map(StrandViewModel::new)
                                .toList());

                        isLoading.set(false);
                    });
                })
                .exceptionally(ex -> {
                    System.out.println("Error to load strands: " + ex.getMessage());
                    Platform.runLater(() -> {
                        strands.clear();
                        loadFailed.set(true);
                        isLoading.set(false);
                    });
                    return null;
                });
    }

    // The line above the list, such as "ACAD · 4 strands" or "All tracks · 1 strand"
    public static String summaryFor(String shownName, int count) {
        if (count == 1) {
            return shownName + " · 1 strand";
        }
        return shownName + " · " + count + " strands";
    }

    public CompletableFuture<Boolean> deleteStrand(StrandViewModel strand) {
        int strandId = strand.strandIdProperty().get();

        if (strandId <= 0) {
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("No strand is selected.")
            );
        }

        return _service.deleteStrand(strandId, strand.strandCodeProperty().get())
                .thenApply(success -> {
                    if (success) {
                        Platform.runLater(this::loadStrands);
                    }
                    return success;
                });
    }
}
