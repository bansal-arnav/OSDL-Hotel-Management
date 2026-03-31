package com.hotel.model;

/**
 * Model class representing a Hotel Customer.
 * Author: Arnav Bansal
 */
public class Customer {

    private int id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String idProof;

    public Customer() {}

    public Customer(int id, String name, String phone, String email, String address, String idProof) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.idProof = idProof;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getIdProof() { return idProof; }
    public void setIdProof(String idProof) { this.idProof = idProof; }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
