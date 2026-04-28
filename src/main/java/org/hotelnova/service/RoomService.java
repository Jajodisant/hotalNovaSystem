package org.hotelnova.service;

import org.hotelnova.dao.RoomDAO;
import org.hotelnova.dao.impl.RoomDAOImpl;
import org.hotelnova.exception.InvalidRoomDataException;
import org.hotelnova.exception.RoomAlreadyExistsException;
import org.hotelnova.model.Room;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RoomService {

    private final RoomDAO roomDAO;
    private static final Logger LOGGER = Logger.getLogger(RoomService.class.getName());

    public RoomService() {
        this.roomDAO = new RoomDAOImpl();
    }

    public void saveRoom(Room room) throws InvalidRoomDataException, RoomAlreadyExistsException {
        // Business validations
        validateRoom(room);

        // Check uniqueness
        if (findByNumber(room.getNumberRoom()).isPresent()) {
            LOGGER.log(Level.WARNING, "Attempted to create room with existing number: {0}", room.getNumberRoom());
            throw new InvalidRoomDataException("Room number " + room.getNumberRoom() + " already exists");
        }

        // Save via DAO
        roomDAO.save(room);
        LOGGER.log(Level.INFO, "Room created successfully: number={0}, type={1}", new Object[]{room.getNumberRoom(), room.getTypeRoom()});
    }

    public List<Room> getAllRooms() {
        return roomDAO.findAll();
    }

    public Optional<Room> findByNumber(int number) {
        return roomDAO.findByNumberRoom(number);
    }

    public List<Room> filterRooms(String type, String status) {
        return roomDAO.findByFilter(type, status);
    }

    public List<Room> findAvailableRooms(String type, int minimumCapacity, LocalDate checkIn, LocalDate checkOut, Integer excludeReservationId)
        throws InvalidRoomDataException {
        if (minimumCapacity <= 0) {
            throw new InvalidRoomDataException("Capacity must be positive");
        }
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new InvalidRoomDataException("Invalid check-in/check-out dates");
        }
        return roomDAO.findAvailableRooms(type, minimumCapacity, checkIn, checkOut, excludeReservationId);
    }

    public void updateRoomStatus(int roomNumber, String status) throws InvalidRoomDataException {
        Optional<Room> room = findByNumber(roomNumber);
        if (room.isEmpty()) {
            throw new InvalidRoomDataException("Room number " + roomNumber + " does not exist");
        }
        validateStatus(status, roomNumber);
        roomDAO.updateStatus(roomNumber, status.trim().toUpperCase());
        LOGGER.log(Level.INFO, "Room status updated successfully: number={0}, status={1}", new Object[]{roomNumber, status});
    }

    public void deleteRoom(int roomNumber) throws InvalidRoomDataException {
        Optional<Room> room = findByNumber(roomNumber);
        if (room.isEmpty()) {
            throw new InvalidRoomDataException("Room number " + roomNumber + " does not exist");
        }
        roomDAO.deleteByNumberRoom(roomNumber);
        LOGGER.log(Level.INFO, "Room deleted successfully: number={0}", roomNumber);
    }

    private void validateRoom(Room room) throws InvalidRoomDataException {
        if (room.getNumberRoom() <= 0) {
            LOGGER.log(Level.WARNING, "Invalid room number: {0}", room.getNumberRoom());
            throw new InvalidRoomDataException("Room number must be positive");
        }
        if (room.getTypeRoom() == null || room.getTypeRoom().trim().isEmpty()) {
            LOGGER.log(Level.WARNING, "Empty room type for room number: {0}", room.getNumberRoom());
            throw new InvalidRoomDataException("Room type cannot be empty");
        }
        if (room.getPricePerNight() == null || room.getPricePerNight().compareTo(BigDecimal.ZERO) <= 0) {
            LOGGER.log(Level.WARNING, "Invalid price for room number: {0}", room.getNumberRoom());
            throw new InvalidRoomDataException("Room price must be greater than 0");
        }
        if (room.getCapacity() == null || room.getCapacity() <= 0) {
            LOGGER.log(Level.WARNING, "Invalid capacity for room number: {0}", room.getNumberRoom());
            throw new InvalidRoomDataException("Room capacity must be positive");
        }
        if (room.getStatus() == null || room.getStatus().trim().isEmpty()) {
            LOGGER.log(Level.WARNING, "Empty status for room number: {0}", room.getNumberRoom());
            throw new InvalidRoomDataException("Room status cannot be empty");
        }
        validateStatus(room.getStatus(), room.getNumberRoom());
    }

    private void validateStatus(String rawStatus, int roomNumber) throws InvalidRoomDataException {
        String status = rawStatus.toUpperCase();
        if (!status.equals("AVAILABLE") && !status.equals("OCCUPIED") && !status.equals("MAINTENANCE") && !status.equals("RESERVED")) {
            LOGGER.log(Level.WARNING, "Invalid status: {0} for room number: {1}", new Object[]{status, roomNumber});
            throw new InvalidRoomDataException("Room status must be one of: AVAILABLE, OCCUPIED, MAINTENANCE, RESERVED");
        }
    }
}
