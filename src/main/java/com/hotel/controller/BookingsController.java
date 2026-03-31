package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.Invoice;
import com.hotel.model.Room;
import com.hotel.service.BookingService;
import com.hotel.service.CustomerService;
import com.hotel.service.RoomService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Bookings management view.
 * Author: Arnav Bansal
 */
public class BookingsController implements Initializable {

    // ── Booking form ────────────────────────────────────────────────────────────
    @FXML private ComboBox<Customer>   cbCustomer;
    @FXML private ComboBox<Room>       cbRoom;
    @FXML private DatePicker           dpCheckIn;
    @FXML private DatePicker           dpCheckOut;
    @FXML private Label                lblCostPreview;
    @FXML private Label                lblMessage;

    // ── Active bookings table ────────────────────────────────────────────────────
    @FXML private TableView<Booking>           bookingsTable;
    @FXML private TableColumn<Booking,Integer> colId;
    @FXML private TableColumn<Booking,String>  colCustomer;
    @FXML private TableColumn<Booking,String>  colRoom;
    @FXML private TableColumn<Booking,String>  colCheckIn;
    @FXML private TableColumn<Booking,String>  colCheckOut;
    @FXML private TableColumn<Booking,Double>  colTotal;
    @FXML private TableColumn<Booking,String>  colStatus;

    private final BookingService  bookingService  = new BookingService();
    private final CustomerService customerService = new CustomerService();
    private final RoomService     roomService     = new RoomService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Default date pickers
        dpCheckIn.setValue(LocalDate.now());
        dpCheckOut.setValue(LocalDate.now().plusDays(1));

        // Live cost preview listeners
        dpCheckIn.valueProperty().addListener((o, ov, nv) -> updateCostPreview());
        dpCheckOut.valueProperty().addListener((o, ov, nv) -> updateCostPreview());
        cbRoom.valueProperty().addListener((o, ov, nv) -> updateCostPreview());

        loadComboBoxes();
        refreshTable();
    }

    private void loadComboBoxes() {
        cbCustomer.setItems(FXCollections.observableArrayList(customerService.getAllCustomers()));
        cbRoom.setItems(FXCollections.observableArrayList(roomService.getAvailableRooms()));
    }

    private void updateCostPreview() {
        Room room = cbRoom.getValue();
        if (room == null || dpCheckIn.getValue() == null || dpCheckOut.getValue() == null) {
            lblCostPreview.setText("₹ —");
            return;
        }
        double total = bookingService.calculateCost(
            room.getPricePerNight(), dpCheckIn.getValue(), dpCheckOut.getValue()
        );
        lblCostPreview.setText(String.format("₹ %.2f (incl. 18%% GST)", total));
    }

    @FXML
    private void handleCreateBooking() {
        Customer customer = cbCustomer.getValue();
        Room room         = cbRoom.getValue();
        LocalDate in      = dpCheckIn.getValue();
        LocalDate out     = dpCheckOut.getValue();

        if (customer == null || room == null || in == null || out == null) {
            showMessage("Please fill in all booking fields.", true);
            return;
        }

        try {
            bookingService.createBooking(
                customer.getId(), room.getId(), in, out, room.getPricePerNight()
            );
            showMessage("Booking created successfully!", false);
            loadComboBoxes();
            refreshTable();
        } catch (Exception e) {
            showMessage(e.getMessage(), true);
        }
    }

    @FXML
    private void handleCheckout() {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a booking to check out.", true);
            return;
        }
        if (!"Active".equals(selected.getStatus())) {
            showMessage("Selected booking is already checked out.", true);
            return;
        }

        Invoice inv = bookingService.checkout(selected);
        showInvoicePopup(inv);
        loadComboBoxes();
        refreshTable();
    }

    private void showInvoicePopup(Invoice inv) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Checkout Complete — Invoice");
        alert.setHeaderText("Invoice #" + inv.getId() + " — " + inv.getCustomerName());
        alert.setContentText(String.format(
            "Room       : %s%n" +
            "Check-In   : %s%n" +
            "Check-Out  : %s%n" +
            "Nights     : %d%n" +
            "Base Amount: ₹ %.2f%n" +
            "GST (18%%) : ₹ %.2f%n" +
            "─────────────────────%n" +
            "TOTAL      : ₹ %.2f%n%n" +
            "Thank you for staying with us!",
            inv.getRoomNumber(),
            inv.getCheckIn(), inv.getCheckOut(),
            inv.getNights(),
            inv.getBaseAmount(), inv.getGst(), inv.getTotalAmount()
        ));
        alert.getDialogPane().getStylesheets().add(
            getClass().getResource("/com/hotel/css/styles.css").toExternalForm()
        );
        alert.showAndWait();
    }

    @FXML
    private void handleRefresh() {
        loadComboBoxes();
        refreshTable();
    }

    private void refreshTable() {
        bookingsTable.setItems(
            FXCollections.observableArrayList(bookingService.getAllBookings())
        );
    }

    private void showMessage(String msg, boolean error) {
        lblMessage.setText(msg);
        lblMessage.setStyle(error ? "-fx-text-fill: #f87171;" : "-fx-text-fill: #4ade80;");
    }
}
