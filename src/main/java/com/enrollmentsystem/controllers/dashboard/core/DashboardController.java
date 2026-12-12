package com.enrollmentsystem.controllers.dashboard.core;

import com.enrollmentsystem.utils.Scroll;
import com.enrollmentsystem.viewmodels.core.ComparisonStatViewModel;
import com.enrollmentsystem.viewmodels.core.DashboardViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.beans.value.ObservableBooleanValue;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

public class DashboardController {
    @FXML private ScrollPane scrollPane;
    @FXML private PieChart grade11Chart;
    @FXML private PieChart grade12Chart;

    @FXML private Label schoolYearLabel, totalEnrolledLabel, totalSectionsLabel;
    @FXML private Label grade11Label, grade11SectionsLabel, grade12Label, grade12SectionsLabel;
    @FXML private Label grade11Heading, grade11BoysLabel, grade11GirlsLabel;
    @FXML private Label grade12Heading, grade12BoysLabel, grade12GirlsLabel;

    // Admin comparison area
    @FXML private VBox comparisonCard, noPreviousYearBox, sectionsStatBox;
    @FXML private HBox gradeCharts;
    @FXML private BarChart<String, Number> enrolledChart, droppedChart;
    @FXML private Label comparisonSubtitleLabel, noPreviousYearLabel;
    @FXML private Label enrolledValueLabel, enrolledChangeLabel, enrolledFromLabel;
    @FXML private Label droppedValueLabel, droppedChangeLabel, droppedFromLabel;
    @FXML private Label dropoutRateLabel, previousDropoutRateLabel;
    @FXML private Label sectionsValueLabel, sectionsChangeLabel, sectionsFromLabel;
    @FXML private Label enrolledPreviousLegend, enrolledActiveLegend, droppedPreviousLegend, droppedActiveLegend;

    @FXML private Button refreshBtn;

    private final DashboardViewModel viewModel = new DashboardViewModel();

    @FXML
    public void initialize() {
        Scroll.fixScrollSpeed(scrollPane);
        setupLabel();
        setupChart();
        setupComparison();
        setupRefreshButton();

        viewModel.loadData();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        viewModel.loadData();
    }

    private void setupLabel() {
        schoolYearLabel.textProperty().bind(viewModel.schoolYearProperty());
        totalEnrolledLabel.textProperty().bind(viewModel.totalEnrolledProperty());
        totalSectionsLabel.textProperty().bind(viewModel.totalSectionsProperty());
        grade11Label.textProperty().bind(viewModel.grade11CountProperty());
        grade12Label.textProperty().bind(viewModel.grade12CountProperty());
        grade11SectionsLabel.textProperty().bind(viewModel.grade11SectionsProperty());
        grade12SectionsLabel.textProperty().bind(viewModel.grade12SectionsProperty());
        grade11Heading.textProperty().bind(viewModel.grade11HeadingProperty());
        grade12Heading.textProperty().bind(viewModel.grade12HeadingProperty());
        grade11BoysLabel.textProperty().bind(viewModel.grade11BoysProperty());
        grade11GirlsLabel.textProperty().bind(viewModel.grade11GirlsProperty());
        grade12BoysLabel.textProperty().bind(viewModel.grade12BoysProperty());
        grade12GirlsLabel.textProperty().bind(viewModel.grade12GirlsProperty());
    }

    private void setupChart() {
        grade11Chart.setData(viewModel.getGrade11Data());
        grade12Chart.setData(viewModel.getGrade12Data());
    }

    private void setupComparison() {
        showWhen(comparisonCard, viewModel.comparisonShownProperty());
        showWhen(noPreviousYearBox, viewModel.previousYearShownProperty().not());
        showWhen(gradeCharts, viewModel.previousYearShownProperty());
        showWhen(sectionsStatBox, viewModel.previousYearShownProperty());
        showWhen(enrolledChangeLabel, viewModel.previousYearShownProperty());
        showWhen(enrolledFromLabel, viewModel.previousYearShownProperty());
        showWhen(droppedChangeLabel, viewModel.previousYearShownProperty());
        showWhen(droppedFromLabel, viewModel.previousYearShownProperty());
        showWhen(previousDropoutRateLabel, viewModel.previousYearShownProperty());

        comparisonSubtitleLabel.textProperty().bind(viewModel.comparisonSubtitleProperty());
        noPreviousYearLabel.textProperty().bind(viewModel.noPreviousYearTextProperty());
        dropoutRateLabel.textProperty().bind(viewModel.dropoutRateProperty());
        previousDropoutRateLabel.textProperty().bind(viewModel.previousDropoutRateProperty());
        enrolledPreviousLegend.textProperty().bind(viewModel.previousYearNameProperty());
        droppedPreviousLegend.textProperty().bind(viewModel.previousYearNameProperty());
        enrolledActiveLegend.textProperty().bind(viewModel.activeYearNameProperty());
        droppedActiveLegend.textProperty().bind(viewModel.activeYearNameProperty());

        setupStat(viewModel.getEnrolledStat(), enrolledValueLabel, enrolledChangeLabel, enrolledFromLabel);
        setupStat(viewModel.getDroppedStat(), droppedValueLabel, droppedChangeLabel, droppedFromLabel);
        setupStat(viewModel.getSectionsStat(), sectionsValueLabel, sectionsChangeLabel, sectionsFromLabel);

        setupBarChart(enrolledChart, viewModel.getEnrolledSeries());
        setupBarChart(droppedChart, viewModel.getDroppedSeries());
    }

    // A hidden node also takes no space.
    private void showWhen(Node node, ObservableBooleanValue shown) {
        node.visibleProperty().bind(shown);
        node.managedProperty().bind(shown);
    }

    private void setupStat(ComparisonStatViewModel stat, Label value, Label change, Label from) {
        value.textProperty().bind(stat.valueProperty());
        change.textProperty().bind(stat.changeProperty());
        from.textProperty().bind(stat.fromProperty());

        stat.goodProperty().addListener((obs, wasGood, isGood) -> {
            if (isGood) {
                change.getStyleClass().add("good");
            } else {
                change.getStyleClass().remove("good");
            }
        });

        FontIcon arrow = (FontIcon) change.getGraphic();
        stat.changeProperty().addListener((obs, oldText, newText) -> {
            if (newText.startsWith("-")) {
                arrow.setIconLiteral("fas-caret-down");
            } else {
                arrow.setIconLiteral("fas-caret-up");
            }
        });
    }

    private void setupBarChart(BarChart<String, Number> chart, ObservableList<XYChart.Series<String, Number>> series) {
        chart.setData(series);
        // Added after setData, so the bars already exist when this runs.
        series.addListener((ListChangeListener<XYChart.Series<String, Number>>) change -> showBarValues(chart));
    }

    // Writes each bar's number above it.
    private void showBarValues(BarChart<String, Number> chart) {
        int biggest = 1;
        for (XYChart.Series<String, Number> series : chart.getData()) {
            for (XYChart.Data<String, Number> data : series.getData()) {
                biggest = Math.max(biggest, data.getYValue().intValue());

                Label value = new Label(String.valueOf(data.getYValue()));
                value.getStyleClass().add("bar-value");
                value.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
                value.setTranslateY(-18);

                StackPane bar = (StackPane) data.getNode();
                bar.getChildren().add(value);
                StackPane.setAlignment(value, Pos.TOP_CENTER);
            }
        }

        // Leaves room above the tallest bar for its number.
        NumberAxis axis = (NumberAxis) chart.getYAxis();
        axis.setUpperBound(biggest * 1.2);
        axis.setTickUnit(biggest);
    }

    private void setupRefreshButton() {
        FontIcon refreshIcon = new FontIcon("fas-redo");
        refreshIcon.getStyleClass().add("refresh-icon");

        refreshBtn.setGraphic(refreshIcon);
        refreshBtn.setGraphicTextGap(8);

        RotateTransition rotateTransition = new RotateTransition(Duration.seconds(2), refreshIcon);
        rotateTransition.setByAngle(360);
        rotateTransition.setCycleCount(Animation.INDEFINITE);
        rotateTransition.setInterpolator(Interpolator.LINEAR);

        viewModel.loadingProperty().addListener((obs, wasProcessing, isNowProcessing) -> {
            if (isNowProcessing) {
                rotateTransition.play();
            } else {
                rotateTransition.stop();
                refreshIcon.setRotate(0);
            }
        });
    }
}
