package com.enrollmentsystem;

import com.enrollmentsystem.utils.DatabaseConnection;
import com.enrollmentsystem.utils.ViewNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

import java.awt.*;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        DatabaseConnection.validate();
        ViewNavigator.loadLogin(stage);
    }

    public static void main(String[] args) {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            System.out.println(e.getMessage());
        }
        launch();
    }
}