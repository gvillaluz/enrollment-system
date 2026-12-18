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
    private final BooleanProperty isChecking = new SimpleBooleanProperty(false);

    private final BatchSectioningService _service = AppContext.getBatchSectioningService();

    public ObjectProperty<Integer> maxCapProperty() { return maxCap; }
    public StringProperty schoolYearProperty() { return schoolYear; }
    public BooleanProperty isProcessingProperty() { return isProcessing; }
    public StringProperty errorMessageProperty() { return errorMessage; }
    public StringProperty lastRunProperty() { return lastRun; }
    public BooleanProperty isCheckingProperty() { return isChecking; }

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

    // False, with the reason on screen, when the class size is empty or not 25 to 40
    public boolean checkClassSize() {
        errorMessage.set("");

        Integer classSize = maxCap.get();

        if (classSize == null) {
            errorMessage.set("Enter a class size.");
            return false;
        }

        if (!isValidClassSize(classSize)) {
            errorMessage.set("Class size must be 25 to 40.");
            return false;
        }

        return true;
    }

    // Ends with the open school year's name if it has sections, or null if it has none.
    // If the check fails, the screen says so and the returned check fails too, so nothing runs.
    public CompletableFuture<String> findSchoolYearWithSections() {
        isChecking.set(true);

        return _service.getSchoolYearWithSections()
                .whenComplete((foundSchoolYear, ex) -> {
                    Platform.runLater(() -> {
                        isChecking.set(false);

                        if (ex != null) {
                            errorMessage.set("Could not check this year's sections. Nothing was changed. Try again.");
                        } else if (foundSchoolYear != null) {
                            schoolYear.set(foundSchoolYear);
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

    // classSize is the one checkClassSize accepted
    public CompletableFuture<Boolean> activateSectioning(int classSize) {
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
}
