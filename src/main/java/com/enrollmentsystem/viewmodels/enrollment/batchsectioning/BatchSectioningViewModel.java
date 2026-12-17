package com.enrollmentsystem.viewmodels.enrollment.batchsectioning;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.services.BatchSectioningService;
import javafx.application.Platform;
import javafx.beans.property.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class BatchSectioningViewModel {
    private final ObjectProperty<Integer> maxCap = new SimpleObjectProperty<>();
    private final StringProperty schoolYear = new SimpleStringProperty();
    private final BooleanProperty isProcessing = new SimpleBooleanProperty(false);
    private final StringProperty errorMessage = new SimpleStringProperty("");
    private final StringProperty lastRun = new SimpleStringProperty("");

    private final BatchSectioningService _service = AppContext.getBatchSectioningService();

    public ObjectProperty<Integer> maxCapProperty() { return maxCap; }
    public StringProperty schoolYearProperty() { return schoolYear; }
    public BooleanProperty isProcessingProperty() { return isProcessing; }
    public StringProperty errorMessageProperty() { return errorMessage; }
    public StringProperty lastRunProperty() { return lastRun; }

    public void checkSections() {
        _service.getBatchSectionAudit()
                .thenAccept(dto -> {
                    Platform.runLater(() -> {
                        if (dto != null) {
                            schoolYear.set(dto.getSchoolYear());
                            lastRun.set(lastRunText(dto.getProcessedBy(), dto.getSchoolYear(), dto.getProcessedAt()));
                        }
                    });
                });
    }

    public static boolean isValidClassSize(int classSize) {
        return classSize >= 25 && classSize <= 40;
    }

    public static String lastRunText(String name, String schoolYear, LocalDateTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy, h:mm a", Locale.ENGLISH);
        return "Last run by " + name + " for " + schoolYear + " on " + time.format(formatter) + ".";
    }

    public CompletableFuture<Boolean> activateSectioning() {
        errorMessage.set("");

        Integer classSize = maxCap.get();

        if (classSize == null) {
            return refuse("Enter a class size.");
        }

        if (!isValidClassSize(classSize)) {
            return refuse("Class size must be 25 to 40.");
        }

        isProcessing.set(true);

        return _service.runBatchSectioning(classSize)
                .thenApply(schoolYear -> {
                    Platform.runLater(() -> {
                        isProcessing.set(false);
                        this.schoolYear.set(schoolYear);

                        String admin = UserSession.getInstance().getUser().getFirstName() + " " + UserSession.getInstance().getUser().getLastName();
                        lastRun.set(lastRunText(admin, schoolYear, LocalDateTime.now()));

                        maxCap.set(null);
                    });
                    return true;
                })
                .exceptionally(ex -> {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    Platform.runLater(() -> {
                        isProcessing.set(false);
                        errorMessage.set(cause.getMessage());
                    });
                    return false;
                });
    }

    private CompletableFuture<Boolean> refuse(String message) {
        errorMessage.set(message);
        return CompletableFuture.failedFuture(new IllegalArgumentException(message));
    }
}
