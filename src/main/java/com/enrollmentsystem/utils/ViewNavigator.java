package com.enrollmentsystem.utils;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.shared.ConfirmationModalController;
import com.enrollmentsystem.utils.filters.ModalConfig;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.awt.*;
import java.io.IOException;
import java.util.Objects;

public class ViewNavigator {
    public static void loadLogin(Stage stage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("views/login/Login.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            scene.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource("styles/login/login.css")).toExternalForm()
            );

            stage.setScene(scene);
            stage.setMaximized(true);
            stage.setResizable(false);
            stage.setOpacity(0);
            stage.show();

            SplashScreen splash = SplashScreen.getSplashScreen();
            if (splash != null) {
                splash.close();
            }

            FadeTransition fade = new FadeTransition(Duration.millis(600), stage.getScene().getRoot());
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setOnFinished(e -> stage.setOpacity(1));
            stage.setOpacity(0);
            fade.play();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void logout(Node root) {
        try {
            FXMLLoader loginLoader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/login/Login.fxml"));
            Parent loginRoot = loginLoader.load();

            Scene currentScene = root.getScene();

            currentScene.getStylesheets().clear();
            currentScene.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource("styles/login/login.css")).toExternalForm()
            );

            currentScene.setRoot(loginRoot);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void switchContent(String module, String fxmlName, BorderPane root) {
        try {
            FXMLLoader contentLoader = new FXMLLoader(
                    App.class.getResource("/com/enrollmentsystem/views/dashboard/" + module + "/" + fxmlName +".fxml")
            );
            Parent contentRoot = contentLoader.load();
            contentRoot.getStylesheets().add(
                Objects.requireNonNull(App.class.getResource(
                        "/com/enrollmentsystem/styles/" + module + "/" + fxmlName.toLowerCase() + ".css")
                ).toExternalForm()
            );

            // Place the page first, then animate it, so a fast click simply replaces it with a new page
            root.setCenter(contentRoot);

            FadeTransition fade = new FadeTransition(Duration.millis(200), contentRoot);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition glide = new TranslateTransition(Duration.millis(200), contentRoot);
            glide.setFromY(12);
            glide.setToY(0);
            glide.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition fadeAndGlide = new ParallelTransition(fade, glide);
            fadeAndGlide.play();
        } catch (IOException e) {
            System.out.println("Error: "+ e.getMessage());
        }
    }

    public static void exitAddPopup(Button exitBtn) {
        Stage popupStage = (Stage) exitBtn.getScene().getWindow();
        popupStage.close();
    }

    public static void showModal(Parent modalLoader, Stage ownerStage) {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("stack-pane");
        overlay.getChildren().add(modalLoader);

        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setResizable(false);
        modal.setMaximized(true);
        modal.initStyle(StageStyle.TRANSPARENT);
        modal.initOwner(ownerStage);

        Scene modalScene = new Scene(overlay);
        modalScene.setFill(Color.TRANSPARENT);
        modalScene.getStylesheets().add(
                Objects.requireNonNull(App.class.getResource("/com/enrollmentsystem/styles/shared/modal.css")).toExternalForm()
        );

        modal.setScene(modalScene);
        popIn(modal, overlay, modalLoader);
        modal.showAndWait();
    }

    public static void showConfirmModal(Stage owner, ModalConfig config) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/shared/ConfirmModal.fxml"));
            Parent content = loader.load();
            content.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource("/com/enrollmentsystem/styles/shared/confirm-modal.css")).toExternalForm()
            );

            ConfirmationModalController controller = loader.getController();
            controller.setup(config);

            StackPane overlay = new StackPane();
            overlay.getStyleClass().add("stack-pane");
            overlay.getChildren().add(content);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setResizable(false);
            modal.setMaximized(true);
            modal.initStyle(StageStyle.TRANSPARENT);
            modal.initOwner(owner);

            Scene modalContent = new Scene(overlay);
            modalContent.setFill(Color.TRANSPARENT);
            modalContent.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource("/com/enrollmentsystem/styles/shared/modal.css")).toExternalForm()
            );

            modal.setScene(modalContent);
            popIn(modal, overlay, content);
            modal.showAndWait();

        } catch (IOException e) {
            System.out.println("Failed to load delete modal: " + e.getMessage());
        }
    }

    // Fades the dimmed background and the popup in together, while the popup grows slightly into place
    private static void popIn(Stage modal, StackPane overlay, Parent popup) {
        overlay.setOpacity(0);

        FadeTransition fade = new FadeTransition(Duration.millis(200), overlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition grow = new ScaleTransition(Duration.millis(200), popup);
        grow.setFromX(0.95);
        grow.setFromY(0.95);
        grow.setToX(1);
        grow.setToY(1);
        grow.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition fadeAndGrow = new ParallelTransition(fade, grow);
        // Start once the popup window is on screen, so no part of the animation is missed
        modal.setOnShown(e -> fadeAndGrow.play());
    }
}
