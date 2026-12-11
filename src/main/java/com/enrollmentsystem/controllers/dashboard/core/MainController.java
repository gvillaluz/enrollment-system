package com.enrollmentsystem.controllers.dashboard.core;

import com.enrollmentsystem.controllers.base.BaseController;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.User;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.core.MainViewModel;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class MainController extends BaseController {
    @FXML private BorderPane root;
    @FXML private HBox addStudentBtn;
    @FXML private ImageView arrowIcon;
    @FXML private Label welcomeLabel, usernameLabel, roleLabel;
    @FXML private Button dashboardButton;

    @FXML private ScrollPane scrollPane;

    @FXML private VBox adminTabs, userInfoContainer, subMenuBtns;

    private Button activeButton;

    private final MainViewModel viewModel = new MainViewModel();

    @FXML
    public void initialize() {
        BaseController.setSession(UserSession.getInstance());
        BaseController.setRoot(root);

        root.setOnMouseClicked(e -> Platform.runLater(() -> root.requestFocus()));

        if (!BaseController.session.isAdmin()) {
            adminTabs.setVisible(false);
            adminTabs.setManaged(false);
        }

        setupLabels();
        setupTabs();
    }

    @FXML
    private void handleClick(ActionEvent event) {
        Button clickedBtn = (Button) event.getSource();
        String id = clickedBtn.getId();

        if (id.equals("AddGrade11")) {
            BaseController.setCurrentGradeLevel(11);
            id = "Enrollment";
        }
        else if (id.equals("AddGrade12")) {
            BaseController.setCurrentGradeLevel(12);
            id = "Enrollment";
        }

        String module = getFolderFor(id);
        ViewNavigator.switchContent(module, id, root);

        if (activeButton != null) {
            activeButton.getStyleClass().remove("active");
        }
        clickedBtn.getStyleClass().add("active");
        activeButton = clickedBtn;
    }

    @FXML
    private void logoutUser() {
        BaseController.logout();
        viewModel.logoutUser();
    }

    private void setupLabels() {
        UserDTO user = BaseController.session.getUser();
        welcomeLabel.setText("Welcome, " + user.getFirstName() + "!");
        usernameLabel.setText(user.getFirstName() + " " + user.getLastName());
        roleLabel.setText(user.getRole().getValue());
    }

    private void setupTabs() {
        dashboardButton.getStyleClass().add("active");
        ViewNavigator.switchContent(getFolderFor(dashboardButton.getId()), dashboardButton.getId(), root);
        activeButton = dashboardButton;

        subMenuBtns.setVisible(false);
        subMenuBtns.setManaged(false);

        RotateTransition arrowTurn = new RotateTransition(Duration.millis(200), arrowIcon);
        arrowTurn.setInterpolator(Interpolator.EASE_OUT);

        addStudentBtn.setOnMouseClicked(event -> {
            boolean isVisible = subMenuBtns.isVisible();
            subMenuBtns.setVisible(!isVisible);
            subMenuBtns.setManaged(!isVisible);

            // Start from wherever the arrow is now, so a fast click turns it back from halfway
            arrowTurn.stop();
            arrowTurn.setToAngle(!isVisible ? 90 : 0);
            arrowTurn.play();
        });
    }

    private String getFolderFor(String id) {
        return switch (id) {
            case "Dashboard" -> "core";
            case "Enrollment", "RequirementsChecklist", "RunBatchSectioning",
                 "StudentRecords" -> "enrollment";
            case "ManageSections", "ClasslistGenerator", "ManageStrands", "ManageTracks", "SchoolYearModule" -> "academic";
            default -> "admin";
        };
    }
}
