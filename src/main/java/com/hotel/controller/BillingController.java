package com.hotel.controller;

import com.hotel.model.Invoice;
import com.hotel.service.BookingService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for Billing / Invoices view.
 * Author: Arnav Bansal
 */
public class BillingController implements Initializable {

    @FXML private TableView<Invoice>           invoicesTable;
    @FXML private TableColumn<Invoice,Integer> colId;
    @FXML private TableColumn<Invoice,String>  colCustomer;
    @FXML private TableColumn<Invoice,String>  colRoom;
    @FXML private TableColumn<Invoice,String>  colCheckIn;
    @FXML private TableColumn<Invoice,String>  colCheckOut;
    @FXML private TableColumn<Invoice,Integer> colNights;
    @FXML private TableColumn<Invoice,Double>  colBase;
    @FXML private TableColumn<Invoice,Double>  colGst;
    @FXML private TableColumn<Invoice,Double>  colTotal;
    @FXML private TableColumn<Invoice,String>  colDate;

    @FXML private Label lblMessage;
    @FXML private Label lblTotalRevenue;

    private final BookingService bookingService = new BookingService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        colNights.setCellValueFactory(new PropertyValueFactory<>("nights"));
        colBase.setCellValueFactory(new PropertyValueFactory<>("baseAmount"));
        colGst.setCellValueFactory(new PropertyValueFactory<>("gst"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("invoiceDate"));

        refreshTable();
    }

    @FXML
    private void handleRefresh() { refreshTable(); }

    @FXML
    private void handlePrintReceipt() {
        Invoice selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select an invoice to print.", true);
            return;
        }

        String receipt = buildReceiptText(selected);

        // 1. Show invoice in a popup dialog
        showInvoiceDialog(selected, receipt);

        // 2. Also save to file
        String fileName = System.getProperty("user.home") + File.separator
            + "Invoice_" + selected.getId() + "_"
            + selected.getCustomerName().replaceAll("\\s+", "_") + ".txt";
        try {
            Files.writeString(Path.of(fileName), receipt);
            showMessage("Invoice displayed and saved to: " + fileName, false);
        } catch (IOException e) {
            showMessage("Invoice shown, but file save failed: " + e.getMessage(), true);
        }
    }

    /**
     * Displays the full invoice in a styled popup with a monospaced TextArea.
     * Author: Arnav Bansal
     */
    private void showInvoiceDialog(Invoice inv, String receiptText) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Invoice #" + inv.getId() + " — " + inv.getCustomerName());
        alert.setHeaderText("🧾  Invoice Preview — Manipal Hotel");

        TextArea ta = new TextArea(receiptText);
        ta.setEditable(false);
        ta.setWrapText(false);
        ta.setStyle(
            "-fx-font-family: 'Courier New', monospace;" +
            "-fx-font-size: 13px;" +
            "-fx-background-color: #0f172a;" +
            "-fx-text-fill: #e2e8f0;" +
            "-fx-control-inner-background: #0f172a;"
        );
        ta.setPrefSize(500, 390);

        alert.getDialogPane().setContent(ta);
        alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        try {
            alert.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/hotel/css/styles.css").toExternalForm()
            );
        } catch (Exception ignored) {}
        alert.showAndWait();
    }

    @FXML
    private void handleExportCsv() {
        List<Invoice> invoices = bookingService.getAllInvoices();
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Invoices to CSV");
        chooser.setInitialFileName("Manipal_Hotel_Invoices_Export.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = chooser.showSaveDialog(invoicesTable.getScene().getWindow());
        if (file == null) return;

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("ID,Customer,Room,CheckIn,CheckOut,Nights,BaseAmount,GST,Total,Date");
            for (Invoice inv : invoices) {
                pw.printf("%d,%s,%s,%s,%s,%d,%.2f,%.2f,%.2f,%s%n",
                    inv.getId(), inv.getCustomerName(), inv.getRoomNumber(),
                    inv.getCheckIn(), inv.getCheckOut(), inv.getNights(),
                    inv.getBaseAmount(), inv.getGst(), inv.getTotalAmount(),
                    inv.getInvoiceDate());
            }
            showMessage("Exported " + invoices.size() + " invoices to " + file.getName(), false);
        } catch (IOException e) {
            showMessage("Export failed: " + e.getMessage(), true);
        }
    }

    private void refreshTable() {
        List<Invoice> invoices = bookingService.getAllInvoices();
        invoicesTable.setItems(FXCollections.observableArrayList(invoices));
        double revenue = invoices.stream().mapToDouble(Invoice::getTotalAmount).sum();
        lblTotalRevenue.setText(String.format("Total Revenue: ₹ %.2f", revenue));
    }

    private String buildReceiptText(Invoice inv) {
        return String.format(
            "╔══════════════════════════════════════╗\n" +
            "║          MANIPAL HOTEL               ║\n" +
            "║           Arnav Bansal               ║\n" +
            "╚══════════════════════════════════════╝\n" +
            "Invoice No : %d\n" +
            "Date       : %s\n" +
            "─────────────────────────────────────────\n" +
            "Customer   : %s\n" +
            "Room       : %s\n" +
            "Check-In   : %s\n" +
            "Check-Out  : %s\n" +
            "Nights     : %d\n" +
            "─────────────────────────────────────────\n" +
            "Base Amount: \u20b9 %.2f\n" +
            "GST (18%%)  : \u20b9 %.2f\n" +
            "─────────────────────────────────────────\n" +
            "TOTAL      : \u20b9 %.2f\n" +
            "═════════════════════════════════════════\n" +
            "       Thank you for your stay!\n",
            inv.getId(), inv.getInvoiceDate(),
            inv.getCustomerName(), inv.getRoomNumber(),
            inv.getCheckIn(), inv.getCheckOut(), inv.getNights(),
            inv.getBaseAmount(), inv.getGst(), inv.getTotalAmount()
        );
    }

    private void showMessage(String msg, boolean error) {
        lblMessage.setText(msg);
        lblMessage.setStyle(error ? "-fx-text-fill: #f87171;" : "-fx-text-fill: #4ade80;");
    }
}
