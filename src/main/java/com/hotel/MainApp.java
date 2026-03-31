package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import com.hotel.dao.DatabaseManager;

/**
 * Hotel Management System
 * Author: Arnav Bansal
 * Main JavaFX Application Entry Point
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialise database
        DatabaseManager.getInstance().initDatabase();

        // Show welcome popup
        showWelcomeDialog();

        // Load main view
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/hotel/fxml/MainView.fxml")
        );
        Scene scene = new Scene(loader.load(), 1200, 750);
        scene.getStylesheets().add(
            getClass().getResource("/com/hotel/css/styles.css").toExternalForm()
        );

        primaryStage.setTitle("🏨 Manipal Hotel Management System — Arnav Bansal");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);
        primaryStage.show();
    }

    /**
     * Shows a welcome dialog on application start.
     * Unique feature added by Arnav Bansal.
     */
    private void showWelcomeDialog() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Welcome");
        alert.setHeaderText("Welcome, Arnav Bansal 👋");
        alert.setContentText(
            "Manipal Hotel Management System\n" +
            "Version 1.0.0\n\n" +
            "Manage rooms, customers, bookings and billing\n" +
            "all from one place. Have a great session!"
        );
        alert.getDialogPane().getStylesheets().add(
            getClass().getResource("/com/hotel/css/styles.css").toExternalForm()
        );
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
