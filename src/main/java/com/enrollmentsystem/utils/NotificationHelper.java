package com.enrollmentsystem.utils;

import com.enrollmentsystem.App;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;

import java.util.Objects;

public class NotificationHelper {
    public static void showToast(Window owner, String message, String type) {
        Notifications toast = Notifications.create()
                .owner(owner)
                .styleClass(type)
                .text(message)
                .position(Pos.TOP_RIGHT);

        if (type.equals("success")) {
            toast.graphic(createIcon("success-icon.png"));
        } else if (type.equals("error")) {
            toast.graphic(createIcon("error-icon.png"));
        }

        toast.show();
    }

    private static ImageView createIcon(String fileName) {
        ImageView icon = new ImageView(
                new Image(
                        Objects.requireNonNull(App.class.getResourceAsStream("/com/enrollmentsystem/assets/icons/" + fileName))
                )
        );
        icon.setFitWidth(20);
        icon.setFitHeight(20);
        icon.setPreserveRatio(true);
        icon.getStyleClass().add("notification-icon");
        return icon;
    }
}
