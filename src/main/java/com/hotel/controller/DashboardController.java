package com.hotel.controller;

import com.hotel.service.BookingService;
import com.hotel.service.CustomerService;
import com.hotel.service.RoomService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Dashboard controller — shows live summary statistics.
 * Author: Arnav Bansal
 */
public class DashboardController implements Initializable {

    @FXML private Label lblTotalRooms;
    @FXML private Label lblAvailableRooms;
    @FXML private Label lblOccupiedRooms;
    @FXML private Label lblTotalCustomers;
    @FXML private Label lblActiveBookings;
    @FXML private Label lblTotalBookings;
    @FXML private Label lblDate;
    @FXML private Label lblWelcome;

    private final RoomService     roomService     = new RoomService();
    private final CustomerService customerService = new CustomerService();
    private final BookingService  bookingService  = new BookingService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblWelcome.setText("Welcome back, Arnav Bansal 👋");
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));

        refreshStats();
    }

    @FXML
    private void refreshStats() {
        lblTotalRooms.setText(String.valueOf(roomService.countAll()));
        lblAvailableRooms.setText(String.valueOf(roomService.countAvailable()));
        lblOccupiedRooms.setText(String.valueOf(roomService.countOccupied()));
        lblTotalCustomers.setText(String.valueOf(customerService.countAll()));
        lblActiveBookings.setText(String.valueOf(bookingService.countActive()));
        lblTotalBookings.setText(String.valueOf(bookingService.countAll()));
    }
}
