package com.hotel.service;

import com.hotel.dao.CustomerDAO;
import com.hotel.model.Customer;
import java.util.List;

/**
 * Business logic for Customer management.
 * Author: Arnav Bansal
 */
public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public List<Customer> getAllCustomers() {
        return customerDAO.getAllCustomers();
    }

    public List<Customer> searchCustomers(String query) {
        return customerDAO.searchCustomers(query);
    }

    public int registerCustomer(Customer c) {
        if (c.getName() == null || c.getName().isBlank())
            throw new IllegalArgumentException("Customer name cannot be empty.");
        if (c.getPhone() == null || c.getPhone().isBlank())
            throw new IllegalArgumentException("Phone number cannot be empty.");
        return customerDAO.addCustomer(c);
    }

    public int countAll() {
        return customerDAO.countAll();
    }
}
