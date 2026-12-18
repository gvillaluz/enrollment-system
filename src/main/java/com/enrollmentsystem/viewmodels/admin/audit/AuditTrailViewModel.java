package com.enrollmentsystem.viewmodels.admin.audit;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.AuditDTO;
import com.enrollmentsystem.enums.AuditAction;
import com.enrollmentsystem.enums.AuditModule;
import com.enrollmentsystem.services.AuditService;
import com.enrollmentsystem.utils.filters.AuditFilter;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AuditTrailViewModel {
    private final ObjectProperty<AuditModule> moduleFilter = new SimpleObjectProperty<>();
    private final ObjectProperty<AuditAction> actionFilter = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> dateToFilter = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> dateFromFilter = new SimpleObjectProperty<>();
    private final StringProperty usernameFilter = new SimpleStringProperty();
    private final IntegerProperty totalPages = new SimpleIntegerProperty(1);
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);

    private final StringProperty summary = new SimpleStringProperty("");

    private final int PAGE_LIMIT = 15;
    private static final DateTimeFormatter SUMMARY_DATE = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final ObservableList<AuditViewModel> auditList = FXCollections.observableArrayList();
    private final AuditService _service = AppContext.getAuditService();

    public ObservableList<AuditViewModel> getAuditList() { return auditList; }

    public ObjectProperty<AuditModule> moduleFilterProperty() { return moduleFilter; }
    public ObjectProperty<AuditAction> actionFilterProperty() { return  actionFilter; }
    public ObjectProperty<LocalDate> dateToFilterProperty() { return dateToFilter; }
    public ObjectProperty<LocalDate> dateFromFilterProperty() { return dateFromFilter; }
    public StringProperty usernameFilterProperty() { return usernameFilter; }
    public IntegerProperty totalPagesProperty() { return totalPages; }
    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }
    public StringProperty summaryProperty() { return summary; }

    public void loadAuditList(int pageIndex) {
        isLoading.set(true);
        loadFailed.set(false);

        LocalDateTime start = (dateFromFilter.get() != null) ? dateFromFilter.get().atStartOfDay() : null;
        LocalDateTime end = (dateToFilter.get() != null) ? dateToFilter.get().atTime(23, 59, 59) : null;

        var auditFilter = new AuditFilter(
                usernameFilter.get(),
                actionFilter.get(),
                moduleFilter.get(),
                start,
                end,
                pageIndex * PAGE_LIMIT
        );

        // The line above the table names the filters this load used, even if they are changed while it runs
        String username = usernameFilter.get();
        AuditAction action = actionFilter.get();
        AuditModule module = moduleFilter.get();
        LocalDate from = dateFromFilter.get();
        LocalDate to = dateToFilter.get();

        CompletableFuture<Integer> countTask = _service.getTotalCount(auditFilter);
        CompletableFuture<List<AuditDTO>> listTask = _service.getAllLogs(auditFilter);

        CompletableFuture.allOf(listTask, countTask).thenAccept(v -> {
            List<AuditDTO> auditDTOS = listTask.join();
            Integer totalRows = countTask.join();

            Platform.runLater(() -> {
                int pages = (int) Math.ceil((double) totalRows / PAGE_LIMIT);
                totalPages.set(Math.max(pages, 1));
                summary.set(summaryFor(totalRows, username, action, module, from, to));

                auditList.setAll(auditDTOS.stream()
                        .map(AuditViewModel::new)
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
                auditList.clear();
                summary.set("");
                loadFailed.set(true);
                isLoading.set(false);
            });
            return null;
        });
    }

    public static String summaryFor(int totalRows, String username, AuditAction action, AuditModule module,
                                    LocalDate from, LocalDate to) {
        List<String> parts = new ArrayList<>();
        if (totalRows == 1) {
            parts.add("1 entry");
        } else {
            parts.add(totalRows + " entries");
        }
        if (username != null && !username.isBlank()) {
            parts.add("user \"" + username + "\"");
        }
        if (action != null) {
            parts.add(action.getValue());
        }
        if (module != null) {
            parts.add(module.getDisplayName());
        }
        if (from != null) {
            parts.add("from " + from.format(SUMMARY_DATE));
        }
        if (to != null) {
            parts.add("to " + to.format(SUMMARY_DATE));
        }
        return String.join(" · ", parts);
    }

    public void clearFilters() {
        moduleFilter.set(null);
        actionFilter.set(null);
        dateFromFilter.set(null);
        dateToFilter.set(null);
        usernameFilter.set("");
    }
}
