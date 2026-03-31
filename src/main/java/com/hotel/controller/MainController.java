package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.Scene;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Main controller — manages navigation sidebar and dark-mode toggle.
 * Author: Arnav Bansal
 */
public class MainController implements Initializable {

    @FXML private BorderPane rootPane;
    @FXML private StackPane  contentArea;
    @FXML private ToggleButton darkModeToggle;

    private boolean darkMode = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadView("DashboardView");
    }

    @FXML private void showDashboard()  { loadView("DashboardView"); }
    @FXML private void showRooms()      { loadView("RoomsView"); }
    @FXML private void showCustomers()  { loadView("CustomersView"); }
    @FXML private void showBookings()   { loadView("BookingsView"); }
    @FXML private void showBilling()    { loadView("BillingView"); }

    @FXML
    private void toggleDarkMode() {
        darkMode = darkModeToggle.isSelected();
        Scene scene = rootPane.getScene();
        if (scene == null) return;
        var sheets = scene.getStylesheets();
        String darkCss = getClass().getResource("/com/hotel/css/dark.css").toExternalForm();
        if (darkMode) {
            if (!sheets.contains(darkCss)) sheets.add(darkCss);
        } else {
            sheets.remove(darkCss);
        }
    }

    private void loadView(String viewName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/hotel/fxml/" + viewName + ".fxml")
            );
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
