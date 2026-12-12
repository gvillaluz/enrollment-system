package com.enrollmentsystem.viewmodels.core;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.ComparisonDTO;
import com.enrollmentsystem.dtos.DashboardDTO;
import com.enrollmentsystem.services.DashboardService;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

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

    // Admin comparison area
    private final BooleanProperty comparisonShown = new SimpleBooleanProperty(false);
    private final BooleanProperty previousYearShown = new SimpleBooleanProperty(false);
    private final StringProperty comparisonSubtitle = new SimpleStringProperty();
    private final StringProperty noPreviousYearText = new SimpleStringProperty();
    private final StringProperty activeYearName = new SimpleStringProperty();
    private final StringProperty previousYearName = new SimpleStringProperty();
    private final StringProperty dropoutRate = new SimpleStringProperty();
    private final StringProperty previousDropoutRate = new SimpleStringProperty();
    private final ComparisonStatViewModel enrolledStat = new ComparisonStatViewModel();
    private final ComparisonStatViewModel droppedStat = new ComparisonStatViewModel();
    private final ComparisonStatViewModel sectionsStat = new ComparisonStatViewModel();
    private final ObservableList<XYChart.Series<String, Number>> enrolledSeries = FXCollections.observableArrayList();
    private final ObservableList<XYChart.Series<String, Number>> droppedSeries = FXCollections.observableArrayList();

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

    public BooleanProperty comparisonShownProperty() { return comparisonShown; }
    public BooleanProperty previousYearShownProperty() { return previousYearShown; }
    public StringProperty comparisonSubtitleProperty() { return comparisonSubtitle; }
    public StringProperty noPreviousYearTextProperty() { return noPreviousYearText; }
    public StringProperty activeYearNameProperty() { return activeYearName; }
    public StringProperty previousYearNameProperty() { return previousYearName; }
    public StringProperty dropoutRateProperty() { return dropoutRate; }
    public StringProperty previousDropoutRateProperty() { return previousDropoutRate; }
    public ComparisonStatViewModel getEnrolledStat() { return enrolledStat; }
    public ComparisonStatViewModel getDroppedStat() { return droppedStat; }
    public ComparisonStatViewModel getSectionsStat() { return sectionsStat; }
    public ObservableList<XYChart.Series<String, Number>> getEnrolledSeries() { return enrolledSeries; }
    public ObservableList<XYChart.Series<String, Number>> getDroppedSeries() { return droppedSeries; }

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

    void showData(DashboardDTO dto) {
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

        ComparisonDTO comparison = dto.getComparison();
        comparisonShown.set(comparison != null);
        if (comparison != null) {
            showComparison(dto, comparison);
        }
    }

    private void showComparison(DashboardDTO active, ComparisonDTO comparison) {
        DashboardDTO previous = comparison.getPrevious();
        int enrolled = active.getTotalGrade11() + active.getTotalGrade12();
        int dropped = comparison.getDroppedGrade11() + comparison.getDroppedGrade12();

        String activeYearText = active.getSchoolYear();
        if (!comparison.hasSecondSemester()) {
            activeYearText = activeYearText + " (1st semester so far)";
        }

        activeYearName.set(active.getSchoolYear());
        dropoutRate.set(rateText(dropped, enrolled));
        previousYearShown.set(previous != null);

        if (previous == null) {
            comparisonSubtitle.set(activeYearText);
            noPreviousYearText.set("There is no school year before " + active.getSchoolYear()
                    + " in the system, so there is nothing to compare yet. The comparison appears once the next school year starts.");
            enrolledStat.showValue(enrolled);
            droppedStat.showValue(dropped);
            return;
        }

        int previousEnrolled = previous.getTotalGrade11() + previous.getTotalGrade12();
        int previousDropped = comparison.getPreviousDroppedGrade11() + comparison.getPreviousDroppedGrade12();
        int sections = active.getTotalGrade11Section() + active.getTotalGrade12Section();
        int previousSections = previous.getTotalGrade11Section() + previous.getTotalGrade12Section();

        comparisonSubtitle.set(activeYearText + " compared with " + previous.getSchoolYear());
        previousYearName.set(previous.getSchoolYear());
        previousDropoutRate.set("from " + rateText(previousDropped, previousEnrolled));

        enrolledStat.show(previousEnrolled, enrolled, true);
        droppedStat.show(previousDropped, dropped, false);
        sectionsStat.show(previousSections, sections, true);

        enrolledSeries.setAll(
                gradeSeries(previous.getTotalGrade11(), previous.getTotalGrade12()),
                gradeSeries(active.getTotalGrade11(), active.getTotalGrade12())
        );
        droppedSeries.setAll(
                gradeSeries(comparison.getPreviousDroppedGrade11(), comparison.getPreviousDroppedGrade12()),
                gradeSeries(comparison.getDroppedGrade11(), comparison.getDroppedGrade12())
        );
    }

    // Dropped students out of everyone who started the school year.
    private String rateText(int dropped, int enrolled) {
        double rate = 0;
        if (enrolled + dropped > 0) {
            rate = (dropped * 100.0) / (enrolled + dropped);
        }
        return String.format("%.1f%%", rate);
    }

    // One school year's bars: one for each grade.
    private XYChart.Series<String, Number> gradeSeries(int grade11, int grade12) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Grade 11", grade11));
        series.getData().add(new XYChart.Data<>("Grade 12", grade12));
        return series;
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
