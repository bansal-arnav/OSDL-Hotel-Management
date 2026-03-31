package com.hotel.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite database connection and schema initialisation.
 * Author: Arnav Bansal
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";
    private static DatabaseManager instance;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void initDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            // Rooms table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS rooms (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    room_number TEXT NOT NULL UNIQUE,
                    type TEXT NOT NULL,
                    price_per_night REAL NOT NULL,
                    status TEXT NOT NULL DEFAULT 'Available'
                )
            """);

            // Customers table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    phone TEXT NOT NULL,
                    email TEXT,
                    address TEXT,
                    id_proof TEXT
                )
            """);

            // Bookings table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bookings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    customer_id INTEGER NOT NULL,
                    room_id INTEGER NOT NULL,
                    check_in TEXT NOT NULL,
                    check_out TEXT NOT NULL,
                    total_amount REAL NOT NULL,
                    status TEXT NOT NULL DEFAULT 'Active',
                    FOREIGN KEY (customer_id) REFERENCES customers(id),
                    FOREIGN KEY (room_id) REFERENCES rooms(id)
                )
            """);

            // Invoices table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS invoices (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    booking_id INTEGER NOT NULL,
                    customer_id INTEGER NOT NULL,
                    customer_name TEXT NOT NULL,
                    room_number TEXT NOT NULL,
                    check_in TEXT NOT NULL,
                    check_out TEXT NOT NULL,
                    nights INTEGER NOT NULL,
                    base_amount REAL NOT NULL,
                    gst REAL NOT NULL,
                    total_amount REAL NOT NULL,
                    invoice_date TEXT NOT NULL,
                    FOREIGN KEY (booking_id) REFERENCES bookings(id)
                )
            """);

            // Seed default rooms if none exist
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM rooms");
            if (rs.getInt(1) == 0) {
                seedRooms(conn);
            }

        } catch (SQLException e) {
            System.err.println("Database init error: " + e.getMessage());
        }
    }

    private void seedRooms(Connection conn) throws SQLException {
        String[][] rooms = {
            {"101", "Single",  "1500"},
            {"102", "Single",  "1500"},
            {"103", "Single",  "1800"},
            {"201", "Double",  "2500"},
            {"202", "Double",  "2500"},
            {"203", "Double",  "2800"},
            {"301", "Deluxe",  "4000"},
            {"302", "Deluxe",  "4000"},
            {"303", "Deluxe",  "4500"},
            {"401", "Suite",   "7000"}
        };
        try (var ps = conn.prepareStatement(
                "INSERT INTO rooms (room_number, type, price_per_night, status) VALUES (?,?,?,'Available')")) {
            for (String[] r : rooms) {
                ps.setString(1, r[0]);
                ps.setString(2, r[1]);
                ps.setDouble(3, Double.parseDouble(r[2]));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
