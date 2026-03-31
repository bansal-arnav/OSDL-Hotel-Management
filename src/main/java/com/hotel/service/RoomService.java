package com.hotel.service;

import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;
import java.util.List;

/**
 * Business logic for Room management.
 * Author: Arnav Bansal
 */
public class RoomService {

    private final RoomDAO roomDAO = new RoomDAO();

    public List<Room> getAllRooms() {
        return roomDAO.getAllRooms();
    }

    public List<Room> getAvailableRooms() {
        return roomDAO.getAvailableRooms();
    }

    public void addRoom(Room room) {
        if (room.getRoomNumber() == null || room.getRoomNumber().isBlank())
            throw new IllegalArgumentException("Room number cannot be empty.");
        if (room.getPricePerNight() <= 0)
            throw new IllegalArgumentException("Price must be greater than zero.");
        roomDAO.addRoom(room);
    }

    public void updateRoomStatus(int roomId, String status) {
        roomDAO.updateRoomStatus(roomId, status);
    }

    public int countAvailable() { return roomDAO.countByStatus("Available"); }
    public int countOccupied()  { return roomDAO.countByStatus("Occupied"); }
    public int countAll()       { return roomDAO.countAll(); }
}
