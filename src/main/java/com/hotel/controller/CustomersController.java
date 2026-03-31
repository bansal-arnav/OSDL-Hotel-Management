package com.hotel.controller;

import com.hotel.model.Customer;
import com.hotel.service.CustomerService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Customers management view.
 * Author: Arnav Bansal
 */
public class CustomersController implements Initializable {

    @FXML private TableView<Customer>           customersTable;
    @FXML private TableColumn<Customer,Integer> colId;
    @FXML private TableColumn<Customer,String>  colName;
    @FXML private TableColumn<Customer,String>  colPhone;
    @FXML private TableColumn<Customer,String>  colEmail;
    @FXML private TableColumn<Customer,String>  colAddress;
    @FXML private TableColumn<Customer,String>  colIdProof;

    @FXML private TextField tfName;
    @FXML private TextField tfPhone;
    @FXML private TextField tfEmail;
    @FXML private TextField tfAddress;
    @FXML private TextField tfIdProof;
    @FXML private TextField tfSearch;
    @FXML private Label     lblMessage;

    private final CustomerService customerService = new CustomerService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colIdProof.setCellValueFactory(new PropertyValueFactory<>("idProof"));

        tfSearch.textProperty().addListener((obs, o, n) -> handleSearch());
        refreshTable();
    }

    @FXML
    private void handleRegisterCustomer() {
        try {
            Customer c = new Customer();
            c.setName(tfName.getText().trim());
            c.setPhone(tfPhone.getText().trim());
            c.setEmail(tfEmail.getText().trim());
            c.setAddress(tfAddress.getText().trim());
            c.setIdProof(tfIdProof.getText().trim());
            customerService.registerCustomer(c);
            showMessage("Customer registered successfully.", false);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), true);
        }
    }

    @FXML
    private void handleSearch() {
        String q = tfSearch.getText().trim();
        var list = q.isEmpty()
            ? customerService.getAllCustomers()
            : customerService.searchCustomers(q);
        customersTable.setItems(FXCollections.observableArrayList(list));
    }

    @FXML
    private void handleRefresh() {
        tfSearch.clear();
        refreshTable();
    }

    private void refreshTable() {
        customersTable.setItems(
            FXCollections.observableArrayList(customerService.getAllCustomers())
        );
    }

    private void clearForm() {
        tfName.clear(); tfPhone.clear(); tfEmail.clear();
        tfAddress.clear(); tfIdProof.clear();
    }

    private void showMessage(String msg, boolean error) {
        lblMessage.setText(msg);
        lblMessage.setStyle(error ? "-fx-text-fill: #f87171;" : "-fx-text-fill: #4ade80;");
    }
}
