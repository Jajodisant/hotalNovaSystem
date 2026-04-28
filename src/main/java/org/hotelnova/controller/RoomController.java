package org.hotelnova.controller;

import org.hotelnova.exception.InvalidRoomDataException;
import org.hotelnova.exception.RoomAlreadyExistsException;
import org.hotelnova.model.Room;
import org.hotelnova.service.RoomService;
import org.hotelnova.util.CSVExporter;

import javax.swing.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class RoomController {

    private final RoomService roomService;

    public RoomController() {
        this.roomService = new RoomService();
    }

    public void showAllRooms() {
        try {
            List<Room> rooms = roomService.getAllRooms();
            showRooms(rooms, "Room List");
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
            Room room = new Room(null, number, type.trim(), price, status.trim().toUpperCase(), true, null, capacity);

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

    public void searchRooms() {
        try {
            String[] options = {"Search by number", "Search by filters"};
            String choice = (String) JOptionPane.showInputDialog(
                null,
                "Choose a search option:",
                "Search Rooms",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == null) {
                return;
            }

            if ("Search by number".equals(choice)) {
                String numberStr = JOptionPane.showInputDialog(null, "Enter room number:", "Search Rooms", JOptionPane.QUESTION_MESSAGE);
                if (numberStr == null) {
                    return;
                }

                Room room = roomService.findByNumber(Integer.parseInt(numberStr.trim()))
                    .orElseThrow(() -> new IllegalArgumentException("Room not found"));

                showRooms(List.of(room), "Room Search");
                return;
            }

            String type = JOptionPane.showInputDialog(null, "Enter room type (optional):", "Search Rooms", JOptionPane.QUESTION_MESSAGE);
            if (type == null) {
                return;
            }

            String status = JOptionPane.showInputDialog(null, "Enter status (optional):", "Search Rooms", JOptionPane.QUESTION_MESSAGE);
            if (status == null) {
                return;
            }

            List<Room> rooms = roomService.filterRooms(type.trim().toUpperCase(), status.trim().toUpperCase());
            showRooms(rooms, "Room Search");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid room number format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error searching rooms: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void changeRoomStatus() {
        try {
            String numberStr = JOptionPane.showInputDialog(null, "Enter room number:", "Change Status", JOptionPane.QUESTION_MESSAGE);
            if (numberStr == null) {
                return;
            }

            String status = JOptionPane.showInputDialog(
                null,
                "Enter new status (AVAILABLE/OCCUPIED/MAINTENANCE/RESERVED):",
                "Change Status",
                JOptionPane.QUESTION_MESSAGE
            );
            if (status == null) {
                return;
            }

            roomService.updateRoomStatus(Integer.parseInt(numberStr.trim()), status.trim().toUpperCase());
            JOptionPane.showMessageDialog(null, "Room status updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid room number format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidRoomDataException e) {
            JOptionPane.showMessageDialog(null, "Validation error: " + e.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error updating room status: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void deleteRoom() {
        try {
            String numberStr = JOptionPane.showInputDialog(null, "Enter room number to delete:", "Delete Room", JOptionPane.QUESTION_MESSAGE);
            if (numberStr == null) {
                return;
            }

            int roomNumber = Integer.parseInt(numberStr.trim());
            int confirmation = JOptionPane.showConfirmDialog(
                null,
                "Are you sure you want to delete room " + roomNumber + "?",
                "Delete Room",
                JOptionPane.YES_NO_OPTION
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            roomService.deleteRoom(roomNumber);
            JOptionPane.showMessageDialog(null, "Room deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid room number format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidRoomDataException e) {
            JOptionPane.showMessageDialog(null, "Validation error: " + e.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error deleting room: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private void showRooms(List<Room> rooms, String title) {
        if (rooms == null || rooms.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No rooms found.", title, JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder table = new StringBuilder();
        table.append(String.format("%-5s | %-8s | %-10s | %-8s | %-12s | %-8s | %-6s%n", "ID", "NUMBER", "TYPE", "PRICE", "STATUS", "CAPACITY", "ACTIVE"));
        table.append("------------------------------------------------------------------------\n");

        for (Room room : rooms) {
            table.append(String.format("%-5d | %-8d | %-10s | %-8.2f | %-12s | %-8d | %-6s%n",
                room.getRoomId(),
                room.getNumberRoom(),
                room.getTypeRoom() != null ? room.getTypeRoom() : "N/A",
                room.getPricePerNight().doubleValue(),
                room.getStatus(),
                room.getCapacity(),
                room.isActive() ? "YES" : "NO"
            ));
        }

        JOptionPane.showMessageDialog(null, table.toString(), title, JOptionPane.INFORMATION_MESSAGE);
    }
}
