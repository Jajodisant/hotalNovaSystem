package org.hotelnova;

import org.hotelnova.controller.ReservationController;
import org.hotelnova.controller.RoomController;
import org.hotelnova.exception.AuthenticationException;
import org.hotelnova.model.User;
import org.hotelnova.service.AuthService;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        RoomController roomController = new RoomController();
        ReservationController reservationController = new ReservationController();

        User currentUser = login(authService);
        if (currentUser == null) {
            JOptionPane.showMessageDialog(null, "Login failed. Exiting.", "Login", JOptionPane.ERROR_MESSAGE);
            return;
        }

        openRoleMenu(currentUser, roomController, reservationController);
    }

    private static User login(AuthService authService) {
        try {
            authService.ensureDefaultUsers();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unable to initialize users: " + e.getMessage(), "Login", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        while (true) {
            String username = JOptionPane.showInputDialog(
                null,
                "Username:\nDefault users: jainer / recepcion / cliente",
                "Login",
                JOptionPane.QUESTION_MESSAGE
            );
            if (username == null) {
                return null;
            }

            String password = JOptionPane.showInputDialog(
                null,
                "Password:\nExamples: jainer123 / recepcion123 / cliente123",
                "Login",
                JOptionPane.QUESTION_MESSAGE
            );
            if (password == null) {
                return null;
            }

            try {
                User authenticatedUser = authService.authenticate(username, password);
                JOptionPane.showMessageDialog(
                    null,
                    "Login successful! Role: " + authenticatedUser.getAccountType(),
                    "Login",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return authenticatedUser;
            } catch (AuthenticationException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Login", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void openRoleMenu(User user, RoomController roomController, ReservationController reservationController) {
        switch (user.getAccountType()) {
            case "OWNER" -> openOwnerMenu(roomController, reservationController);
            case "RECEPTIONIST" -> openReceptionistMenu(roomController, reservationController);
            case "CUSTOMER" -> openCustomerMenu(roomController, reservationController);
            default -> JOptionPane.showMessageDialog(null, "Unsupported role: " + user.getAccountType(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void openOwnerMenu(RoomController roomController, ReservationController reservationController) {
        while (true) {
            String[] options = {
                "1. List Rooms",
                "2. Search Rooms",
                "3. Create Room",
                "4. Change Room Status",
                "5. Delete Room",
                "6. Create Reservation",
                "7. Edit Reservation",
                "8. Search Reservation",
                "9. Export Rooms to CSV",
                "10. Exit"
            };

            String choice = promptMenu("HotelNova - Owner Menu", options);
            if (choice == null || choice.contains("10. Exit")) {
                JOptionPane.showMessageDialog(null, "Goodbye!", "Exit", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            switch (choice) {
                case "1. List Rooms" -> roomController.showAllRooms();
                case "2. Search Rooms" -> roomController.searchRooms();
                case "3. Create Room" -> roomController.createRoom();
                case "4. Change Room Status" -> roomController.changeRoomStatus();
                case "5. Delete Room" -> roomController.deleteRoom();
                case "6. Create Reservation" -> reservationController.createReservation();
                case "7. Edit Reservation" -> reservationController.editReservation();
                case "8. Search Reservation" -> reservationController.searchReservation();
                case "9. Export Rooms to CSV" -> roomController.exportRoomsToCSV();
                default -> JOptionPane.showMessageDialog(null, "Invalid option.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void openReceptionistMenu(RoomController roomController, ReservationController reservationController) {
        while (true) {
            String[] options = {
                "1. List Rooms",
                "2. Search Rooms",
                "3. Change Room Status",
                "4. Create Reservation",
                "5. Edit Reservation",
                "6. Search Reservation",
                "7. Exit"
            };

            String choice = promptMenu("HotelNova - Receptionist Menu", options);
            if (choice == null || choice.contains("7. Exit")) {
                JOptionPane.showMessageDialog(null, "Goodbye!", "Exit", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            switch (choice) {
                case "1. List Rooms" -> roomController.showAllRooms();
                case "2. Search Rooms" -> roomController.searchRooms();
                case "3. Change Room Status" -> roomController.changeRoomStatus();
                case "4. Create Reservation" -> reservationController.createReservation();
                case "5. Edit Reservation" -> reservationController.editReservation();
                case "6. Search Reservation" -> reservationController.searchReservation();
                default -> JOptionPane.showMessageDialog(null, "Invalid option.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void openCustomerMenu(RoomController roomController, ReservationController reservationController) {
        while (true) {
            String[] options = {
                "1. List Rooms",
                "2. Search Rooms",
                "3. Create Reservation",
                "4. Search Reservation",
                "5. Exit"
            };

            String choice = promptMenu("HotelNova - Customer Menu", options);
            if (choice == null || choice.contains("5. Exit")) {
                JOptionPane.showMessageDialog(null, "Goodbye!", "Exit", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            switch (choice) {
                case "1. List Rooms" -> roomController.showAllRooms();
                case "2. Search Rooms" -> roomController.searchRooms();
                case "3. Create Reservation" -> reservationController.createReservation();
                case "4. Search Reservation" -> reservationController.searchReservation();
                default -> JOptionPane.showMessageDialog(null, "Invalid option.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static String promptMenu(String title, String[] options) {
        return (String) JOptionPane.showInputDialog(
            null,
            "Select an option:",
            title,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );
    }
}
