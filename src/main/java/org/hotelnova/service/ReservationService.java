package org.hotelnova.service;

import org.hotelnova.dao.GuestDAO;
import org.hotelnova.dao.ReservationDAO;
import org.hotelnova.dao.impl.GuestDAOImpl;
import org.hotelnova.dao.impl.ReservationDAOImpl;
import org.hotelnova.exception.InvalidRoomDataException;
import org.hotelnova.exception.InvalidReservationDataException;
import org.hotelnova.exception.ReservationConflictException;
import org.hotelnova.model.Guest;
import org.hotelnova.model.Reservation;
import org.hotelnova.model.Room;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReservationService {

    private static final Logger LOGGER = Logger.getLogger(ReservationService.class.getName());

    private final ReservationDAO reservationDAO;
    private final GuestDAO guestDAO;
    private final RoomService roomService;

    public ReservationService() {
        this.reservationDAO = new ReservationDAOImpl();
        this.guestDAO = new GuestDAOImpl();
        this.roomService = new RoomService();
    }

    public List<Room> findAvailableRooms(String type, int guestCount, LocalDate checkIn, LocalDate checkOut, Integer excludeReservationId)
        throws InvalidReservationDataException {
        validateSearchData(type, guestCount, checkIn, checkOut);
        try {
            return roomService.findAvailableRooms(type, guestCount, checkIn, checkOut, excludeReservationId);
        } catch (InvalidRoomDataException e) {
            throw new InvalidReservationDataException(e.getMessage());
        }
    }

    public Reservation createReservation(Guest guest, Integer roomNumber, int guestCount, LocalDate checkIn, LocalDate checkOut)
        throws InvalidReservationDataException, ReservationConflictException {
        validateSearchData("ANY", guestCount, checkIn, checkOut);
        validateGuest(guest);

        Room room = roomService.findByNumber(roomNumber)
            .orElseThrow(() -> new InvalidReservationDataException("Selected room does not exist"));

        validateRoomForReservation(room, guestCount, checkIn, checkOut, null);

        Guest persistedGuest = saveOrUpdateGuest(guest);
        Reservation reservation = new Reservation(
            null,
            persistedGuest,
            room,
            checkIn.atStartOfDay(),
            checkOut.atStartOfDay(),
            calculateTotal(room, checkIn, checkOut),
            LocalDateTime.now()
        );

        reservationDAO.save(reservation);
        LOGGER.log(Level.INFO, "Reservation created successfully: id={0}, room={1}", new Object[]{reservation.getReservationId(), roomNumber});
        return reservation;
    }

    public Reservation updateReservation(Integer reservationId, Guest guest, Integer roomNumber, int guestCount, LocalDate checkIn, LocalDate checkOut)
        throws InvalidReservationDataException, ReservationConflictException {
        Reservation existingReservation = reservationDAO.findById(reservationId)
            .orElseThrow(() -> new InvalidReservationDataException("Reservation not found"));

        validateSearchData("ANY", guestCount, checkIn, checkOut);
        validateGuest(guest);

        Room room = roomService.findByNumber(roomNumber)
            .orElseThrow(() -> new InvalidReservationDataException("Selected room does not exist"));

        validateRoomForReservation(room, guestCount, checkIn, checkOut, reservationId);

        Guest persistedGuest = saveOrUpdateGuest(guest);
        existingReservation.setGuest(persistedGuest);
        existingReservation.setRoom(room);
        existingReservation.setCheckInDate(checkIn.atStartOfDay());
        existingReservation.setCheckOutDate(checkOut.atStartOfDay());
        existingReservation.setTotalAmount(calculateTotal(room, checkIn, checkOut));

        reservationDAO.update(existingReservation);
        LOGGER.log(Level.INFO, "Reservation updated successfully: id={0}", reservationId);
        return existingReservation;
    }

    public Optional<Reservation> findReservationById(Integer reservationId) {
        return reservationDAO.findById(reservationId);
    }

    public List<Reservation> findReservationsByRoomNumber(Integer roomNumber) {
        return reservationDAO.findByRoomNumber(roomNumber);
    }

    public List<Reservation> getAllReservations() {
        return reservationDAO.findAll();
    }

    private void validateSearchData(String type, int guestCount, LocalDate checkIn, LocalDate checkOut) throws InvalidReservationDataException {
        if (guestCount <= 0) {
            throw new InvalidReservationDataException("Guest count must be greater than 0");
        }
        if (checkIn == null || checkOut == null) {
            throw new InvalidReservationDataException("Check-in and check-out dates are required");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidReservationDataException("Check-out date must be after check-in date");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new InvalidReservationDataException("Check-in date cannot be in the past");
        }
    }

    private void validateGuest(Guest guest) throws InvalidReservationDataException {
        if (guest == null) {
            throw new InvalidReservationDataException("Guest information is required");
        }
        if (isBlank(guest.getName()) || isBlank(guest.getLastName())) {
            throw new InvalidReservationDataException("Guest name and last name are required");
        }
        if (isBlank(guest.getEmail())) {
            throw new InvalidReservationDataException("Guest email is required");
        }
    }

    private void validateRoomForReservation(Room room, int guestCount, LocalDate checkIn, LocalDate checkOut, Integer excludeReservationId)
        throws InvalidReservationDataException, ReservationConflictException {
        if (!room.isActive()) {
            throw new InvalidReservationDataException("Room is inactive");
        }
        if (room.getCapacity() < guestCount) {
            throw new InvalidReservationDataException("Room capacity is lower than the number of guests");
        }
        if ("MAINTENANCE".equalsIgnoreCase(room.getStatus())) {
            throw new ReservationConflictException("Room is under maintenance");
        }
        if (reservationDAO.hasOverlappingReservation(room.getRoomId(), checkIn, checkOut, excludeReservationId)) {
            throw new ReservationConflictException("Room is not available for the selected dates");
        }
    }

    private Guest saveOrUpdateGuest(Guest guest) {
        Optional<Guest> existingGuest = guestDAO.findByEmail(guest.getEmail().trim());

        if (existingGuest.isPresent()) {
            Guest persistedGuest = existingGuest.get();
            persistedGuest.setName(guest.getName().trim());
            persistedGuest.setLastName(guest.getLastName().trim());
            persistedGuest.setPhoneNumber(guest.getPhoneNumber() != null ? guest.getPhoneNumber().trim() : null);
            persistedGuest.setAddress(guest.getAddress() != null ? guest.getAddress().trim() : null);
            guestDAO.update(persistedGuest);
            return persistedGuest;
        }

        guest.setName(guest.getName().trim());
        guest.setLastName(guest.getLastName().trim());
        guest.setEmail(guest.getEmail().trim());
        guest.setPhoneNumber(guest.getPhoneNumber() != null ? guest.getPhoneNumber().trim() : null);
        guest.setAddress(guest.getAddress() != null ? guest.getAddress().trim() : null);
        guestDAO.save(guest);
        return guest;
    }

    private BigDecimal calculateTotal(Room room, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
