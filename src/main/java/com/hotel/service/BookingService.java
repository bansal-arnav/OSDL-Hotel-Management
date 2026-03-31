package com.hotel.service;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Invoice;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Business logic for Booking management.
 * Author: Arnav Bansal
 */
public class BookingService {

    private static final double GST_RATE = 0.18;

    private final BookingDAO bookingDAO = new BookingDAO();
    private final RoomDAO    roomDAO    = new RoomDAO();

    public List<Booking> getAllBookings()    { return bookingDAO.getAllBookings(); }
    public List<Booking> getActiveBookings() { return bookingDAO.getActiveBookings(); }

    /**
     * Creates a booking after validating dates and room availability.
     */
    public int createBooking(int customerId, int roomId,
                             LocalDate checkIn, LocalDate checkOut,
                             double pricePerNight) {
        if (!checkOut.isAfter(checkIn))
            throw new IllegalArgumentException("Check-out must be after check-in.");
        if (!bookingDAO.isRoomAvailable(roomId, checkIn, checkOut))
            throw new IllegalStateException("Room is not available for the selected dates.");

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double base  = nights * pricePerNight;
        double gst   = base * GST_RATE;
        double total = base + gst;

        Booking b = new Booking();
        b.setCustomerId(customerId);
        b.setRoomId(roomId);
        b.setCheckIn(checkIn);
        b.setCheckOut(checkOut);
        b.setTotalAmount(total);

        int bookingId = bookingDAO.createBooking(b);
        roomDAO.updateRoomStatus(roomId, "Occupied");
        return bookingId;
    }

    /**
     * Checks out a booking and creates an invoice.
     * Returns the generated Invoice object.
     */
    public Invoice checkout(Booking booking) {
        bookingDAO.checkoutBooking(booking.getId());
        roomDAO.updateRoomStatus(booking.getRoomId(), "Available");

        long nights   = ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut());
        double base   = booking.getTotalAmount() / (1 + GST_RATE);
        double gst    = booking.getTotalAmount() - base;

        Invoice inv = new Invoice();
        inv.setBookingId(booking.getId());
        inv.setCustomerId(booking.getCustomerId());
        inv.setCustomerName(booking.getCustomerName());
        inv.setRoomNumber(booking.getRoomNumber());
        inv.setCheckIn(booking.getCheckIn());
        inv.setCheckOut(booking.getCheckOut());
        inv.setNights((int) nights);
        inv.setBaseAmount(Math.round(base * 100.0) / 100.0);
        inv.setGst(Math.round(gst * 100.0) / 100.0);
        inv.setTotalAmount(booking.getTotalAmount());
        inv.setInvoiceDate(LocalDate.now());

        int invId = bookingDAO.createInvoice(inv);
        inv.setId(invId);
        return inv;
    }

    public double calculateCost(double pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) return 0;
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return nights * pricePerNight * (1 + GST_RATE);
    }

    public int countActive()  { return bookingDAO.countActiveBookings(); }
    public int countAll()     { return bookingDAO.countAllBookings(); }

    public List<Invoice> getAllInvoices() { return bookingDAO.getAllInvoices(); }
}
