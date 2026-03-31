package com.hotel.controller;

import com.hotel.model.Room;
import com.hotel.service.RoomService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Rooms management view.
 * Author: Arnav Bansal
 */
public class RoomsController implements Initializable {

    @FXML private TableView<Room>          roomsTable;
    @FXML private TableColumn<Room,Integer> colId;
    @FXML private TableColumn<Room,String>  colNumber;
    @FXML private TableColumn<Room,String>  colType;
    @FXML private TableColumn<Room,Double>  colPrice;
    @FXML private TableColumn<Room,String>  colStatus;

    @FXML private TextField   tfRoomNumber;
    @FXML private ComboBox<String> cbType;
    @FXML private TextField   tfPrice;
    @FXML private Label       lblMessage;
    @FXML private ToggleButton tgShowAvailable;

    private final RoomService roomService = new RoomService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Colour-code status column
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                if ("Available".equals(item)) {
                    setStyle("-fx-text-fill: #4ade80; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #f87171; -fx-font-weight: bold;");
                }
            }
        });

        cbType.setItems(FXCollections.observableArrayList("Single", "Double", "Deluxe", "Suite"));
        cbType.getSelectionModel().selectFirst();

        refreshTable();
    }

    @FXML
    private void handleAddRoom() {
        try {
            Room room = new Room();
            room.setRoomNumber(tfRoomNumber.getText().trim());
            room.setType(cbType.getValue());
            room.setPricePerNight(Double.parseDouble(tfPrice.getText().trim()));
            roomService.addRoom(room);
            showMessage("Room added successfully.", false);
            clearForm();
            refreshTable();
        } catch (NumberFormatException e) {
            showMessage("Invalid price. Please enter a valid number.", true);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), true);
        }
    }

    @FXML
    private void handleToggleFilter() {
        refreshTable();
    }

    @FXML
    private void handleRefresh() {
        refreshTable();
    }

    private void refreshTable() {
        var rooms = tgShowAvailable != null && tgShowAvailable.isSelected()
            ? roomService.getAvailableRooms()
            : roomService.getAllRooms();
        roomsTable.setItems(FXCollections.observableArrayList(rooms));
    }

    private void clearForm() {
        tfRoomNumber.clear();
        tfPrice.clear();
        cbType.getSelectionModel().selectFirst();
    }

    private void showMessage(String msg, boolean error) {
        lblMessage.setText(msg);
        lblMessage.setStyle(error ? "-fx-text-fill: #f87171;" : "-fx-text-fill: #4ade80;");
    }
}
