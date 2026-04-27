package org.hotelnova.controller;

import org.hotelnova.exception.InvalidRoomDataException;
import org.hotelnova.exception.RoomAlreadyExistsException;
import org.hotelnova.model.Room;
import org.hotelnova.service.RoomService;
import org.hotelnova.util.CSVExporter;

import javax.swing.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class RoomController {

    private final RoomService roomService;

    public RoomController() {
        this.roomService = new RoomService();
    }

    public void showAllRooms() {
        try {
            List<Room> rooms = roomService.getAllRooms();

        if (rooms.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No rooms found.", "Rooms", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder table = new StringBuilder();
        table.append(String.format("%-5s | %-8s | %-10s | %-8s | %-10s | %-8s | %-6s%n", "ID", "NUMBER", "TYPE", "PRICE", "STATUS", "CAPACITY", "ACTIVE"));
        table.append("------------------------------------------------------------------\n");

        for (Room room : rooms) {
            table.append(String.format("%-5d | %-8d | %-10s | %-8.2f | %-10s | %-8d | %-6s%n",
                room.getRoomId(),
                room.getNumberRoom(),
                room.getTypeRoom() != null ? room.getTypeRoom() : "N/A",
                room.getPricePerNight().doubleValue(),
                room.getStatus(),
                room.getCapacity(),
                room.isActive() ? "YES" : "NO"
            ));
        }

        JOptionPane.showMessageDialog(null, table.toString(), "Room List", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error loading rooms: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void createRoom() {
        try {
            // Input dialogs
            String numberStr = JOptionPane.showInputDialog(null, "Enter room number:", "Create Room", JOptionPane.QUESTION_MESSAGE);
            if (numberStr == null) return; // Cancelled

            String type = JOptionPane.showInputDialog(null, "Enter room type:", "Create Room", JOptionPane.QUESTION_MESSAGE);
            if (type == null) return;

            String priceStr = JOptionPane.showInputDialog(null, "Enter price per night:", "Create Room", JOptionPane.QUESTION_MESSAGE);
            if (priceStr == null) return;

            String capacityStr = JOptionPane.showInputDialog(null, "Enter capacity:", "Create Room", JOptionPane.QUESTION_MESSAGE);
            if (capacityStr == null) return;

            String status = JOptionPane.showInputDialog(null, "Enter status (AVAILABLE/OCCUPIED/MAINTENANCE/RESERVED):", "Create Room", JOptionPane.QUESTION_MESSAGE);
            if (status == null) return;

            // Parse inputs
            int number = Integer.parseInt(numberStr.trim());
            BigDecimal price = new BigDecimal(priceStr.trim());
            int capacity = Integer.parseInt(capacityStr.trim());

            // Create Room object
            Room room = new Room(null, number, type.trim(), price, status.trim().toUpperCase(), true, LocalDateTime.now(), capacity);

            // Save via service
            roomService.saveRoom(room);

            JOptionPane.showMessageDialog(null, "Room created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number format: " + e.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidRoomDataException | RoomAlreadyExistsException e) {
            JOptionPane.showMessageDialog(null, "Validation error: " + e.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unexpected error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void exportRoomsToCSV() {
        try {
            List<Room> rooms = roomService.getAllRooms();
            if (rooms.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No rooms to export.", "Export", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            CSVExporter.exportRooms(rooms, "habitaciones_export.csv");
            JOptionPane.showMessageDialog(null, "Rooms exported to habitaciones_export.csv", "Export Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error exporting to CSV: " + e.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unexpected error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}