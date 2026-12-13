package com.enrollmentsystem.controllers.dashboard.core;

import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.Scroll;
import com.enrollmentsystem.viewmodels.core.ComparisonStatViewModel;
import com.enrollmentsystem.viewmodels.core.DashboardViewModel;
import com.enrollmentsystem.viewmodels.core.StrandBarViewModel;
import com.enrollmentsystem.viewmodels.core.TrackBarsViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;

public class DashboardController {
    @FXML private ScrollPane scrollPane;
    @FXML private PieChart grade11Chart;
    @FXML private PieChart grade12Chart;

    @FXML private Label schoolYearLabel, totalEnrolledLabel, totalSectionsLabel;
    @FXML private Label grade11Label, grade11SectionsLabel, grade12Label, grade12SectionsLabel;
    @FXML private Label grade11Heading, grade11BoysLabel, grade11GirlsLabel;
    @FXML private Label grade12Heading, grade12BoysLabel, grade12GirlsLabel;

    // Admin comparison area
    @FXML private VBox comparisonCard, noPreviousYearBox, sectionsStatBox, previousYearCharts;
    @FXML private VBox enrolledStrandBox, droppedStrandBox;
    @FXML private BarChart<String, Number> enrolledChart, droppedChart, sexChart, sectionChart;
    @FXML private Label comparisonSubtitleLabel, noPreviousYearLabel;
    @FXML private Label enrolledValueLabel, enrolledChangeLabel, enrolledFromLabel;
    @FXML private Label droppedValueLabel, droppedChangeLabel, droppedFromLabel;
    @FXML private Label dropoutRateLabel, previousDropoutRateLabel;
    @FXML private Label sectionsValueLabel, sectionsChangeLabel, sectionsFromLabel;
    @FXML private Label enrolledPreviousLegend, enrolledActiveLegend, droppedPreviousLegend, droppedActiveLegend;
    @FXML private Label sexPreviousLegend, sexActiveLegend, sectionPreviousLegend, sectionActiveLegend;
    @FXML private Label enrolledStrandPreviousLegend, enrolledStrandActiveLegend, droppedStrandPreviousLegend, droppedStrandActiveLegend;

    @FXML private Button refreshBtn;

    private final DashboardViewModel viewModel = new DashboardViewModel();

    @FXML
    public void initialize() {
        Scroll.fixScrollSpeed(scrollPane);
        setupLabel();
        setupChart();
        setupComparison();
        setupRefreshButton();

        loadData();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        loadData();
    }

    private void loadData() {
        viewModel.loadData()
                .exceptionally(error -> {
                    Platform.runLater(() -> showLoadFailed());
                    return null;
                });
    }

    private void showLoadFailed() {
        // No scene means the user has already moved to another page, so there is nothing to say.
        if (refreshBtn.getScene() != null) {
            NotificationHelper.showToast(refreshBtn.getScene().getWindow(),
                    "Couldn't load the dashboard. Press Refresh to try again.", "error");
        }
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
        showWhen(previousYearCharts, viewModel.previousYearShownProperty());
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
        setupLegend(enrolledPreviousLegend, enrolledActiveLegend);
        setupLegend(droppedPreviousLegend, droppedActiveLegend);
        setupLegend(sexPreviousLegend, sexActiveLegend);
        setupLegend(sectionPreviousLegend, sectionActiveLegend);
        setupLegend(enrolledStrandPreviousLegend, enrolledStrandActiveLegend);
        setupLegend(droppedStrandPreviousLegend, droppedStrandActiveLegend);

        setupStat(viewModel.getEnrolledStat(), enrolledValueLabel, enrolledChangeLabel, enrolledFromLabel);
        setupStat(viewModel.getDroppedStat(), droppedValueLabel, droppedChangeLabel, droppedFromLabel);
        setupStat(viewModel.getSectionsStat(), sectionsValueLabel, sectionsChangeLabel, sectionsFromLabel);

        setupBarChart(enrolledChart, viewModel.getEnrolledSeries());
        setupBarChart(droppedChart, viewModel.getDroppedSeries());
        setupBarChart(sexChart, viewModel.getSexSeries());
        setupBarChart(sectionChart, viewModel.getSectionSeries());

        setupStrandBars(enrolledStrandBox, viewModel.getEnrolledTracks(), "active-swatch");
        setupStrandBars(droppedStrandBox, viewModel.getDroppedTracks(), "dropped-swatch");
    }

    private void setupLegend(Label previous, Label active) {
        previous.textProperty().bind(viewModel.previousYearNameProperty());
        active.textProperty().bind(viewModel.activeYearNameProperty());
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
        stat.changeProperty().addListener((obs, oldText, newText) -> arrow.setIconLiteral(arrowIcon(newText)));
    }

    private String arrowIcon(String change) {
        if (change.startsWith("-")) {
            return "fas-caret-down";
        }
        return "fas-caret-up";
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

    private void setupStrandBars(VBox box, ObservableList<TrackBarsViewModel> tracks, String activeSwatch) {
        tracks.addListener((ListChangeListener<TrackBarsViewModel>) change -> showStrandBars(box, tracks, activeSwatch));
    }

    // A heading for each track, then a pair of sideways bars for each of its strands.
    private void showStrandBars(VBox box, List<TrackBarsViewModel> tracks, String activeSwatch) {
        int biggest = 1;
        for (TrackBarsViewModel track : tracks) {
            for (StrandBarViewModel strand : track.getStrands()) {
                biggest = Math.max(biggest, Math.max(strand.getPrevious(), strand.getActive()));
            }
        }

        box.getChildren().clear();
        for (TrackBarsViewModel track : tracks) {
            box.getChildren().add(trackHeading(track.getTotal()));
            for (StrandBarViewModel strand : track.getStrands()) {
                box.getChildren().add(strandRow(strand, biggest, activeSwatch));
            }
        }
    }

    private HBox trackHeading(StrandBarViewModel total) {
        Label name = new Label(total.getName() + " track");
        name.getStyleClass().add("chart-heading");

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        Label numbers = new Label(total.getPrevious() + " \u2192 " + total.getActive());
        numbers.getStyleClass().add("soft-text");

        HBox heading = new HBox(8, name, space, numbers, changeBadge(total.getChange()));
        heading.setAlignment(Pos.CENTER_LEFT);
        heading.getStyleClass().add("track-heading");
        return heading;
    }

    // The strand's name, the previous year's bar above this year's bar, and the change badge.
    private HBox strandRow(StrandBarViewModel strand, int biggest, String activeSwatch) {
        Label name = new Label(strand.getName());
        name.getStyleClass().add("soft-text");
        // Fixed widths for the name and the badge, so every row's bars have the same scale.
        name.setMinWidth(90);
        name.setMaxWidth(90);

        // Takes whatever width is left, so the bars can be sized from it.
        VBox bars = new VBox(2);
        bars.setMinWidth(0);
        bars.setPrefWidth(0);
        HBox.setHgrow(bars, Priority.ALWAYS);
        bars.getChildren().add(barLine(bars, strand.getPrevious(), biggest, "previous-swatch"));
        bars.getChildren().add(barLine(bars, strand.getActive(), biggest, activeSwatch));

        HBox badge = new HBox(changeBadge(strand.getChange()));
        badge.setAlignment(Pos.CENTER_RIGHT);
        badge.setMinWidth(130);
        badge.setMaxWidth(130);

        HBox row = new HBox(16, name, bars, badge);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // One bar with its number after it. The biggest bar fills 85% of the line, leaving room for the number.
    private HBox barLine(VBox bars, int count, int biggest, String swatch) {
        Region bar = new Region();
        bar.getStyleClass().addAll("strand-bar", swatch);
        bar.setMinWidth(Region.USE_PREF_SIZE);
        bar.setMaxWidth(Region.USE_PREF_SIZE);
        bar.prefWidthProperty().bind(bars.widthProperty().multiply(0.85 * count / biggest));

        Label number = new Label(String.valueOf(count));
        number.getStyleClass().add("bar-value");
        number.setMinWidth(Region.USE_PREF_SIZE);

        HBox line = new HBox(6, bar, number);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    private Label changeBadge(ComparisonStatViewModel stat) {
        String text = stat.changeProperty().get();
        Label badge = new Label(text, new FontIcon(arrowIcon(text)));
        badge.getStyleClass().add("change-badge");
        if (stat.goodProperty().get()) {
            badge.getStyleClass().add("good");
        }
        return badge;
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
