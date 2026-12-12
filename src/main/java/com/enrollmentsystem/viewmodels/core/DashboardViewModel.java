package com.enrollmentsystem.viewmodels.core;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.DashboardDTO;
import com.enrollmentsystem.services.DashboardService;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;

public class DashboardViewModel {
    private final StringProperty schoolYear = new SimpleStringProperty();
    private final StringProperty totalEnrolled = new SimpleStringProperty();
    private final StringProperty totalSections = new SimpleStringProperty();
    private final StringProperty grade11Count = new SimpleStringProperty();
    private final StringProperty grade12Count = new SimpleStringProperty();
    private final StringProperty grade11Sections = new SimpleStringProperty();
    private final StringProperty grade12Sections = new SimpleStringProperty();
    private final StringProperty grade11Heading = new SimpleStringProperty();
    private final StringProperty grade12Heading = new SimpleStringProperty();
    private final StringProperty grade11Boys = new SimpleStringProperty();
    private final StringProperty grade11Girls = new SimpleStringProperty();
    private final StringProperty grade12Boys = new SimpleStringProperty();
    private final StringProperty grade12Girls = new SimpleStringProperty();
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);

    private final ObservableList<PieChart.Data> grade11Data = FXCollections.observableArrayList();
    private final ObservableList<PieChart.Data> grade12Data = FXCollections.observableArrayList();

    private final DashboardService _service = AppContext.getDashboardService();

    public StringProperty schoolYearProperty() { return schoolYear; }
    public StringProperty totalEnrolledProperty() { return totalEnrolled; }
    public StringProperty totalSectionsProperty() { return totalSections; }
    public StringProperty grade11CountProperty() { return grade11Count; }
    public StringProperty grade12CountProperty() { return grade12Count; }
    public StringProperty grade11SectionsProperty() { return grade11Sections; }
    public StringProperty grade12SectionsProperty() { return grade12Sections; }
    public StringProperty grade11HeadingProperty() { return grade11Heading; }
    public StringProperty grade12HeadingProperty() { return grade12Heading; }
    public StringProperty grade11BoysProperty() { return grade11Boys; }
    public StringProperty grade11GirlsProperty() { return grade11Girls; }
    public StringProperty grade12BoysProperty() { return grade12Boys; }
    public StringProperty grade12GirlsProperty() { return grade12Girls; }
    public BooleanProperty loadingProperty() { return isLoading; }

    public ObservableList<PieChart.Data> getGrade11Data() { return grade11Data; }
    public ObservableList<PieChart.Data> getGrade12Data() { return grade12Data; }

    public void loadData() {
        isLoading.set(true);
        _service.getDashboardData()
                .thenAccept(dashboardDTO -> {
                    Platform.runLater(() -> {
                        if (dashboardDTO != null) {
                            showData(dashboardDTO);
                        }

                        isLoading.set(false);
                    });
                });
    }

    private void showData(DashboardDTO dto) {
        int grade11 = dto.getTotalGrade11();
        int grade12 = dto.getTotalGrade12();
        int sections11 = dto.getTotalGrade11Section();
        int sections12 = dto.getTotalGrade12Section();

        schoolYear.set("Active school year: " + dto.getSchoolYear());

        totalEnrolled.set(String.valueOf(grade11 + grade12));
        totalSections.set(countText(sections11 + sections12, "section"));
        grade11Count.set(String.valueOf(grade11));
        grade12Count.set(String.valueOf(grade12));
        grade11Sections.set("enrolled in " + countText(sections11, "section"));
        grade12Sections.set("enrolled in " + countText(sections12, "section"));

        grade11Heading.set("Grade 11 · " + countText(grade11, "student"));
        grade12Heading.set("Grade 12 · " + countText(grade12, "student"));
        grade11Boys.set(shareText("Boys", dto.getG11Male(), grade11));
        grade11Girls.set(shareText("Girls", dto.getG11Female(), grade11));
        grade12Boys.set(shareText("Boys", dto.getG12Male(), grade12));
        grade12Girls.set(shareText("Girls", dto.getG12Female(), grade12));

        updatePieData(grade11Data, dto.getG11Male(), dto.getG11Female());
        updatePieData(grade12Data, dto.getG12Male(), dto.getG12Female());
    }

    // For example "1 section" or "9 sections"
    private String countText(int count, String word) {
        if (count == 1) {
            return "1 " + word;
        }
        return count + " " + word + "s";
    }

    // For example "Boys 205 (47.7%)"
    private String shareText(String name, int count, int total) {
        double percent = 0;
        if (total > 0) {
            percent = (count * 100.0) / total;
        }
        return String.format("%s %d (%.1f%%)", name, count, percent);
    }

    private void updatePieData(ObservableList<PieChart.Data> dataList, int male, int female) {
        dataList.setAll(
                new PieChart.Data("Boys", male),
                new PieChart.Data("Girls", female)
        );
    }
}
