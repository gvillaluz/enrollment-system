package com.enrollmentsystem.controllers.dashboard.core;

import com.enrollmentsystem.utils.Scroll;
import com.enrollmentsystem.viewmodels.core.DashboardViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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

    @FXML private Button refreshBtn;

    private final DashboardViewModel viewModel = new DashboardViewModel();

    @FXML
    public void initialize() {
        Scroll.fixScrollSpeed(scrollPane);
        setupLabel();
        setupChart();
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
