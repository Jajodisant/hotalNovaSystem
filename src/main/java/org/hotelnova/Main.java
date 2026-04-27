package org.hotelnova;

import org.hotelnova.controller.RoomController;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        if (!login()) {
            JOptionPane.showMessageDialog(null, "Login failed. Exiting.", "Login", JOptionPane.ERROR_MESSAGE);
            return;
        }

        RoomController roomController = new RoomController();

        while (true) {
            String[] options = {
                "1. List Rooms",
                "2. Create Room",
                "3. Export Rooms to CSV",
                "4. Exit"
            };

            String choice = (String) JOptionPane.showInputDialog(
                null,
                "Select an option:",
                "HotelNova - Main Menu",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == null || choice.contains("4. Exit")) {
                JOptionPane.showMessageDialog(null, "Goodbye!", "Exit", JOptionPane.INFORMATION_MESSAGE);
                break;
            }

            switch (choice) {
                case "1. List Rooms":
                    roomController.showAllRooms();
                    break;
                case "2. Create Room":
                    roomController.createRoom();
                    break;
                case "3. Export Rooms to CSV":
                    roomController.exportRoomsToCSV();
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Invalid option.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static boolean login() {
        String username = JOptionPane.showInputDialog(null, "Username:", "Login", JOptionPane.QUESTION_MESSAGE);
        if (username == null) return false;

        String password = JOptionPane.showInputDialog(null, "Password:", "Login", JOptionPane.QUESTION_MESSAGE);
        if (password == null) return false;

        // Simple hardcoded login
        if ("jainer".equals(username) && "jainer123".equals(password)) {
            JOptionPane.showMessageDialog(null, "Login successful!", "Login", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else {
            return false;
        }
    }
}
