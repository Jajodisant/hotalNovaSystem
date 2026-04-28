package org.hotelnova.controller;

import org.hotelnova.exception.InvalidReservationDataException;
import org.hotelnova.exception.ReservationConflictException;
import org.hotelnova.model.Guest;
import org.hotelnova.model.Reservation;
import org.hotelnova.model.Room;
import org.hotelnova.service.ReservationService;

import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController() {
        this.reservationService = new ReservationService();
    }

    public void createReservation() {
        try {
            ReservationRequest request = promptReservationRequest(null);
            if (request == null) {
                return;
            }

            Reservation reservation = reservationService.createReservation(
                request.guest(),
                request.room().getNumberRoom(),
                request.guestCount(),
                request.checkIn(),
                request.checkOut()
            );

            JOptionPane.showMessageDialog(
                null,
                "Reservation created successfully!\nReservation ID: " + reservation.getReservationId(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (InvalidReservationDataException | ReservationConflictException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Reservation Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(null, "Invalid date format. Use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unexpected error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void editReservation() {
        try {
            String reservationIdStr = JOptionPane.showInputDialog(null, "Enter reservation ID:", "Edit Reservation", JOptionPane.QUESTION_MESSAGE);
            if (reservationIdStr == null) {
                return;
            }

            int reservationId = Integer.parseInt(reservationIdStr.trim());
            Reservation existingReservation = reservationService.findReservationById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));

            ReservationRequest request = promptReservationRequest(existingReservation);
            if (request == null) {
                return;
            }

            reservationService.updateReservation(
                reservationId,
                request.guest(),
                request.room().getNumberRoom(),
                request.guestCount(),
                request.checkIn(),
                request.checkOut()
            );

            JOptionPane.showMessageDialog(null, "Reservation updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid reservation ID format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidReservationDataException | ReservationConflictException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Reservation Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(null, "Invalid date format. Use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unexpected error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void searchReservation() {
        try {
            String[] options = {"Search by reservation ID", "Search by room number"};
            String choice = (String) JOptionPane.showInputDialog(
                null,
                "Choose a search option:",
                "Search Reservations",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == null) {
                return;
            }

            if ("Search by reservation ID".equals(choice)) {
                String reservationIdStr = JOptionPane.showInputDialog(null, "Enter reservation ID:", "Search Reservations", JOptionPane.QUESTION_MESSAGE);
                if (reservationIdStr == null) {
                    return;
                }

                Optional<Reservation> reservation = reservationService.findReservationById(Integer.parseInt(reservationIdStr.trim()));
                if (reservation.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Reservation not found.", "Search Reservations", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                showReservations(List.of(reservation.get()), "Reservation Search");
                return;
            }

            String roomNumberStr = JOptionPane.showInputDialog(null, "Enter room number:", "Search Reservations", JOptionPane.QUESTION_MESSAGE);
            if (roomNumberStr == null) {
                return;
            }

            List<Reservation> reservations = reservationService.findReservationsByRoomNumber(Integer.parseInt(roomNumberStr.trim()));
            showReservations(reservations, "Reservation Search");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error searching reservations: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ReservationRequest promptReservationRequest(Reservation existingReservation) throws InvalidReservationDataException {
        String defaultType = existingReservation != null ? existingReservation.getRoom().getTypeRoom() : "";
        String type = JOptionPane.showInputDialog(null, "Enter room type (optional):", defaultType);
        if (type == null) {
            return null;
        }

        int defaultGuestCount = existingReservation != null ? existingReservation.getRoom().getCapacity() : 1;
        String guestCountStr = JOptionPane.showInputDialog(null, "Enter number of guests:", defaultGuestCount);
        if (guestCountStr == null) {
            return null;
        }

        LocalDate defaultCheckIn = existingReservation != null ? existingReservation.getCheckInDate().toLocalDate() : LocalDate.now().plusDays(1);
        String checkInStr = JOptionPane.showInputDialog(null, "Enter check-in date (YYYY-MM-DD):", defaultCheckIn);
        if (checkInStr == null) {
            return null;
        }

        LocalDate defaultCheckOut = existingReservation != null ? existingReservation.getCheckOutDate().toLocalDate() : LocalDate.now().plusDays(2);
        String checkOutStr = JOptionPane.showInputDialog(null, "Enter check-out date (YYYY-MM-DD):", defaultCheckOut);
        if (checkOutStr == null) {
            return null;
        }

        int guestCount = Integer.parseInt(guestCountStr.trim());
        LocalDate checkIn = LocalDate.parse(checkInStr.trim());
        LocalDate checkOut = LocalDate.parse(checkOutStr.trim());

        String normalizedType = type.trim().isEmpty() ? null : type.trim().toUpperCase();

        List<Room> availableRooms = reservationService.findAvailableRooms(
            normalizedType,
            guestCount,
            checkIn,
            checkOut,
            existingReservation != null ? existingReservation.getReservationId() : null
        );

        if (availableRooms.isEmpty()) {
            throw new InvalidReservationDataException("No rooms available for the selected criteria");
        }

        Room selectedRoom = promptRoomSelection(availableRooms);
        if (selectedRoom == null) {
            return null;
        }

        Guest guest = promptGuest(existingReservation != null ? existingReservation.getGuest() : null);
        if (guest == null) {
            return null;
        }

        return new ReservationRequest(guest, selectedRoom, guestCount, checkIn, checkOut);
    }

    private Room promptRoomSelection(List<Room> rooms) {
        String[] options = rooms.stream()
            .map(room -> room.getNumberRoom() + " | " + room.getTypeRoom() + " | cap " + room.getCapacity() + " | $" + room.getPricePerNight())
            .toArray(String[]::new);

        String selectedOption = (String) JOptionPane.showInputDialog(
            null,
            "Select an available room:",
            "Available Rooms",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (selectedOption == null) {
            return null;
        }

        int roomNumber = Integer.parseInt(selectedOption.split("\\|")[0].trim());
        return rooms.stream()
            .filter(room -> room.getNumberRoom().equals(roomNumber))
            .findFirst()
            .orElse(null);
    }

    private Guest promptGuest(Guest existingGuest) {
        String defaultName = existingGuest != null ? existingGuest.getName() : "";
        String name = JOptionPane.showInputDialog(null, "Guest name:", defaultName);
        if (name == null) {
            return null;
        }

        String defaultLastName = existingGuest != null ? existingGuest.getLastName() : "";
        String lastName = JOptionPane.showInputDialog(null, "Guest last name:", defaultLastName);
        if (lastName == null) {
            return null;
        }

        String defaultEmail = existingGuest != null ? existingGuest.getEmail() : "";
        String email = JOptionPane.showInputDialog(null, "Guest email:", defaultEmail);
        if (email == null) {
            return null;
        }

        String defaultPhone = existingGuest != null && existingGuest.getPhoneNumber() != null ? existingGuest.getPhoneNumber() : "";
        String phone = JOptionPane.showInputDialog(null, "Guest phone (optional):", defaultPhone);
        if (phone == null) {
            return null;
        }

        String defaultAddress = existingGuest != null && existingGuest.getAddress() != null ? existingGuest.getAddress() : "";
        String address = JOptionPane.showInputDialog(null, "Guest address (optional):", defaultAddress);
        if (address == null) {
            return null;
        }

        return new Guest(
            existingGuest != null ? existingGuest.getIdPerson() : null,
            name.trim(),
            lastName.trim(),
            email.trim(),
            phone.trim().isEmpty() ? null : phone.trim(),
            address.trim().isEmpty() ? null : address.trim()
        );
    }

    private void showReservations(List<Reservation> reservations, String title) {
        if (reservations == null || reservations.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No reservations found.", title, JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder table = new StringBuilder();
        table.append(String.format("%-5s | %-8s | %-20s | %-10s | %-10s | %-10s%n", "ID", "ROOM", "GUEST", "CHECK-IN", "CHECK-OUT", "TOTAL"));
        table.append("--------------------------------------------------------------------------------\n");

        for (Reservation reservation : reservations) {
            table.append(String.format("%-5d | %-8d | %-20s | %-10s | %-10s | %-10.2f%n",
                reservation.getReservationId(),
                reservation.getRoom().getNumberRoom(),
                reservation.getGuest().getName() + " " + reservation.getGuest().getLastName(),
                reservation.getCheckInDate().toLocalDate(),
                reservation.getCheckOutDate().toLocalDate(),
                reservation.getTotalAmount().doubleValue()
            ));
        }

        JOptionPane.showMessageDialog(null, table.toString(), title, JOptionPane.INFORMATION_MESSAGE);
    }

    private record ReservationRequest(Guest guest, Room room, int guestCount, LocalDate checkIn, LocalDate checkOut) {
    }
}
