# Screen test with TestFX

A screen test loads one screen on its own, in an invisible window, and clicks it. The setup is in `pom.xml`. For a finished test with assertions, see `src/test/java/com/enrollmentsystem/controllers/login/LoginScreenTest.java`.

## Look at a screen

Temporary test: prints the screen as text and saves a picture to `target/screens/screen.png`. Change the FXML and stylesheet for the screen being checked. Click with `robot` before printing to reach the state to check.

```java
package com.enrollmentsystem;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

// Temporary: prints one screen as text and saves a picture of it. Delete after the check.
@ExtendWith(ApplicationExtension.class)
class ScreenLookTest {
    private Stage stage;
    private WritableImage picture;

    @Start
    void start(Stage stage) throws Exception {
        this.stage = stage;
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/login/Login.fxml"));
        Scene scene = new Scene(loader.load(), 1280, 720);
        scene.getStylesheets().add(App.class.getResource("styles/login/login.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    @Test
    void lookAtTheScreen(FxRobot robot) throws IOException {
        robot.interact(() -> printScreen(stage.getScene().getRoot(), ""));
        robot.interact(() -> picture = stage.getScene().snapshot(null));
        savePicture(new File("target/screens/screen.png"));
    }

    // One line per visible item: type, id, words, place and size.
    private void printScreen(Node node, String indent) {
        if (!node.isVisible()) {
            return;
        }

        String line = indent + node.getClass().getSimpleName();
        if (node.getId() != null) {
            line += " #" + node.getId();
        }
        if (node instanceof Labeled labeled && labeled.getText() != null) {
            line += " \"" + labeled.getText() + "\"";
        }
        if (node instanceof TextInputControl input) {
            line += " (hint: " + input.getPromptText() + ")";
        }
        Bounds place = node.localToScene(node.getBoundsInLocal());
        line += " at " + (int) place.getMinX() + "," + (int) place.getMinY();
        line += " size " + (int) place.getWidth() + "x" + (int) place.getHeight();
        System.out.println(line);

        // The insides of buttons, labels and text boxes repeat the line above
        if (node instanceof Labeled || node instanceof TextInputControl) {
            return;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                printScreen(child, indent + "  ");
            }
        }
    }

    private void savePicture(File file) throws IOException {
        int width = (int) picture.getWidth();
        int height = (int) picture.getHeight();
        BufferedImage png = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader pixels = picture.getPixelReader();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                png.setRGB(x, y, pixels.getArgb(x, y));
            }
        }

        file.getParentFile().mkdirs();
        ImageIO.write(png, "png", file);
    }
}
```

```bash
./mvnw.cmd test -Dtest=ScreenLookTest
```

## Gotchas

- Keep the scene at most 1280 wide and 800 high. A bigger one fails the picture with `BufferOverflowException`.
- Login screens use `styles/login/login.css`; dashboard screens use `styles/core/main.css`.

## Screens that load data

Not yet tried. If the test cannot run the screen, use the running app instead and tell the user why.

- In `start`, before loading the screen, call `DatabaseConnection.validate()` (it creates the connection pool) and give `UserSession.login` a made-up Admin user.
- The folder needs `database.properties` and XAMPP MySQL running.
- Rows arrive after the screen opens: wait with `WaitForAsyncUtils.waitFor(10, TimeUnit.SECONDS, ...)` before reading them.
- Read only. A click that saves writes to the database for real; check those in the running app.
- The printout and picture can hold student names. Run `./mvnw.cmd clean` after reading them.
