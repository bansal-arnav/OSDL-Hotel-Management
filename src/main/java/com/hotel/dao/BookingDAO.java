package com.hotel.dao;

import com.hotel.model.Booking;
import com.hotel.model.Invoice;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Booking and Invoice operations.
 * Author: Arnav Bansal
 */
public class BookingDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = """
            SELECT b.*, c.name AS customer_name, r.room_number
            FROM bookings b
            JOIN customers c ON b.customer_id = c.id
            JOIN rooms r ON b.room_id = r.id
            ORDER BY b.id DESC
        """;
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Booking bk = mapRow(rs);
                bk.setCustomerName(rs.getString("customer_name"));
                bk.setRoomNumber(rs.getString("room_number"));
                list.add(bk);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Booking> getActiveBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = """
            SELECT b.*, c.name AS customer_name, r.room_number
            FROM bookings b
            JOIN customers c ON b.customer_id = c.id
            JOIN rooms r ON b.room_id = r.id
            WHERE b.status = 'Active'
            ORDER BY b.check_in
        """;
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Booking bk = mapRow(rs);
                bk.setCustomerName(rs.getString("customer_name"));
                bk.setRoomNumber(rs.getString("room_number"));
                list.add(bk);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (customer_id, room_id, check_in, check_out, total_amount, status) VALUES (?,?,?,?,?,'Active')";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, booking.getCustomerId());
            ps.setInt(2, booking.getRoomId());
            ps.setString(3, booking.getCheckIn().toString());
            ps.setString(4, booking.getCheckOut().toString());
            ps.setDouble(5, booking.getTotalAmount());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean isRoomAvailable(int roomId, LocalDate checkIn, LocalDate checkOut) {
        String sql = """
            SELECT COUNT(*) FROM bookings
            WHERE room_id = ? AND status = 'Active'
            AND NOT (check_out <= ? OR check_in >= ?)
        """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setString(2, checkIn.toString());
            ps.setString(3, checkOut.toString());
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1) == 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public void checkoutBooking(int bookingId) {
        String sql = "UPDATE bookings SET status = 'CheckedOut' WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int countActiveBookings() {
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM bookings WHERE status='Active'")) {
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countAllBookings() {
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM bookings")) {
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ─── Invoice methods ────────────────────────────────────────────────────────

    public int createInvoice(Invoice inv) {
        String sql = """
            INSERT INTO invoices
            (booking_id,customer_id,customer_name,room_number,check_in,check_out,
             nights,base_amount,gst,total_amount,invoice_date)
            VALUES (?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, inv.getBookingId());
            ps.setInt(2, inv.getCustomerId());
            ps.setString(3, inv.getCustomerName());
            ps.setString(4, inv.getRoomNumber());
            ps.setString(5, inv.getCheckIn().toString());
            ps.setString(6, inv.getCheckOut().toString());
            ps.setInt(7, inv.getNights());
            ps.setDouble(8, inv.getBaseAmount());
            ps.setDouble(9, inv.getGst());
            ps.setDouble(10, inv.getTotalAmount());
            ps.setString(11, inv.getInvoiceDate().toString());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public List<Invoice> getAllInvoices() {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT * FROM invoices ORDER BY id DESC";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapInvoiceRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setCustomerId(rs.getInt("customer_id"));
        b.setRoomId(rs.getInt("room_id"));
        b.setCheckIn(LocalDate.parse(rs.getString("check_in")));
        b.setCheckOut(LocalDate.parse(rs.getString("check_out")));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setStatus(rs.getString("status"));
        return b;
    }

    private Invoice mapInvoiceRow(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setId(rs.getInt("id"));
        inv.setBookingId(rs.getInt("booking_id"));
        inv.setCustomerId(rs.getInt("customer_id"));
        inv.setCustomerName(rs.getString("customer_name"));
        inv.setRoomNumber(rs.getString("room_number"));
        inv.setCheckIn(LocalDate.parse(rs.getString("check_in")));
        inv.setCheckOut(LocalDate.parse(rs.getString("check_out")));
        inv.setNights(rs.getInt("nights"));
        inv.setBaseAmount(rs.getDouble("base_amount"));
        inv.setGst(rs.getDouble("gst"));
        inv.setTotalAmount(rs.getDouble("total_amount"));
        inv.setInvoiceDate(LocalDate.parse(rs.getString("invoice_date")));
        return inv;
    }
}
