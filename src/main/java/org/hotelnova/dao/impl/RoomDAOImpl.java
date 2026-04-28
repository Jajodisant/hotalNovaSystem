package org.hotelnova.dao.impl;

import org.hotelnova.dao.RoomDAO;
import org.hotelnova.exception.RoomAlreadyExistsException;
import org.hotelnova.model.Room;
import org.hotelnova.util.ConnectionDB;

import java.io.IOException;
import java.time.LocalDate;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoomDAOImpl implements RoomDAO {

    @Override
    public void save(Room room) throws RoomAlreadyExistsException {
        String checkSql = "SELECT COUNT(*) FROM \"hotelNova\".rooms WHERE number_room = ?";
        String insertSql = "INSERT INTO \"hotelNova\".rooms (number_room, type_room, capacity, price_per_night, status, is_active) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionDB.getConnection()) {
            // First, check if room number already exists
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, room.getNumberRoom());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new RoomAlreadyExistsException("Room number " + room.getNumberRoom() + " already exists");
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            // If not exists, insert the room
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, room.getNumberRoom());
                insertStmt.setString(2, room.getTypeRoom());
                insertStmt.setInt(3, room.getCapacity());
                insertStmt.setBigDecimal(4, room.getPricePerNight());
                insertStmt.setString(5, room.getStatus());
                insertStmt.setBoolean(6, room.isActive());
                insertStmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error saving room: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Room entity) {
        String sql = "UPDATE \"hotelNova\".rooms SET number_room = ?, type_room = ?, capacity = ?, price_per_night = ?, status = ?, is_active = ? WHERE room_id = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, entity.getNumberRoom());
            stmt.setString(2, entity.getTypeRoom());
            stmt.setInt(3, entity.getCapacity());
            stmt.setBigDecimal(4, entity.getPricePerNight());
            stmt.setString(5, entity.getStatus());
            stmt.setBoolean(6, entity.isActive());
            stmt.setInt(7, entity.getRoomId());
            stmt.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error updating room: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Room> findById(Integer id) {
        String sql = baseRoomQuery() + " WHERE room_id = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToRoom(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding room by id: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Room> findAll() {
        String sql = baseRoomQuery() + " ORDER BY number_room";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapRowToRoom(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all rooms: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return rooms;
    }

    @Override
    public Optional<Room> findByNumberRoom(Integer numberRoom) {
        String sql = baseRoomQuery() + " WHERE number_room = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, numberRoom);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToRoom(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding room by number: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Room> findByFilter(String type, String status) {
        StringBuilder sql = new StringBuilder(baseRoomQuery());
        List<String> params = new ArrayList<>();

        boolean hasWhere = false; 

        if (type != null && !type.trim().isEmpty()) {
            sql.append(" WHERE type_room = ?");
            params.add(type);
            hasWhere = true;
        }

        if (status != null && !status.trim().isEmpty()) {
            if (hasWhere) {
                sql.append(" AND status = ?");
            } else {
                sql.append(" WHERE status = ?");
            }
            params.add(status);
        }

        List<Room> rooms = new ArrayList<>();

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            // Set parameters
            for (int i = 0; i < params.size(); i++) {
                stmt.setString(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapRowToRoom(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding rooms by filter: " + e.getMessage(), e);
        }

        return rooms;
    }

    @Override
    public List<Room> findAvailableRooms(String type, Integer minimumCapacity, LocalDate checkIn, LocalDate checkOut, Integer excludeReservationId) {
        StringBuilder sql = new StringBuilder(
            baseRoomQuery() +
            " WHERE is_active = TRUE AND status <> 'MAINTENANCE'"
        );
        List<Object> params = new ArrayList<>();

        if (type != null && !type.trim().isEmpty()) {
            sql.append(" AND UPPER(type_room) = ?");
            params.add(type.trim().toUpperCase());
        }

        if (minimumCapacity != null) {
            sql.append(" AND capacity >= ?");
            params.add(minimumCapacity);
        }

        if (checkIn != null && checkOut != null) {
            sql.append(
                " AND NOT EXISTS (" +
                "SELECT 1 FROM \"hotelNova\".reservations res " +
                "WHERE res.room_id = room_base.room_id " +
                "AND ? < res.check_out_date AND ? > res.check_in_date"
            );
            params.add(Date.valueOf(checkIn));
            params.add(Date.valueOf(checkOut));

            if (excludeReservationId != null) {
                sql.append(" AND res.reservation_id <> ?");
                params.add(excludeReservationId);
            }

            sql.append(")");
        }

        sql.append(" ORDER BY price_per_night, number_room");

        List<Room> rooms = new ArrayList<>();

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);
                if (value instanceof String stringValue) {
                    stmt.setString(i + 1, stringValue);
                } else if (value instanceof Integer integerValue) {
                    stmt.setInt(i + 1, integerValue);
                } else if (value instanceof Date dateValue) {
                    stmt.setDate(i + 1, dateValue);
                }
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapRowToRoom(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding available rooms: " + e.getMessage(), e);
        }

        return rooms;
    }

    @Override
    public void updateStatus(Integer roomNumber, String status) {
        String sql = "UPDATE \"hotelNova\".rooms SET status = ? WHERE number_room = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, roomNumber);
            stmt.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error updating room status: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteByNumberRoom(Integer roomNumber) {
        String sql = "DELETE FROM \"hotelNova\".rooms WHERE number_room = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomNumber);
            stmt.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error deleting room: " + e.getMessage(), e);
        }
    }

    private String baseRoomQuery() {
        return "SELECT room_id, number_room, type_room, capacity, price_per_night, status, is_active, created_at FROM \"hotelNova\".rooms room_base";
    }

    private Room mapRowToRoom(ResultSet rs) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new Room(
            rs.getInt("room_id"),
            rs.getInt("number_room"),
            rs.getString("type_room"),
            rs.getBigDecimal("price_per_night"),
            rs.getString("status"),
            rs.getBoolean("is_active"),
            createdAt != null ? createdAt.toLocalDateTime() : null,
            rs.getInt("capacity")
        );
    }
}
