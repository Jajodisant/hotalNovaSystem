package org.hotelnova.dao.impl;

import org.hotelnova.dao.RoomDAO;
import org.hotelnova.exception.RoomAlreadyExistsException;
import org.hotelnova.model.Room;
import org.hotelnova.util.ConnectionDB;

import java.io.IOException;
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
                insertStmt.setTimestamp(7, Timestamp.valueOf(room.getCreatedAT()));
                insertStmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error saving room: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Room entity) {
        // TODO: Implement update
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Optional<Room> findById(Integer id) {
        // TODO: Implement findById
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Room> findAll() {
        String sql = "SELECT room_id, number_room, type_room, capacity, price_per_night, status, is_active, created_at FROM \"hotelNova\".rooms";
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
        String sql = "SELECT room_id, number_room, type_room, capacity, price_per_night, status, is_active, created_at FROM \"hotelNova\".rooms WHERE number_room = ?";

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
        StringBuilder sql = new StringBuilder("SELECT room_id, number_room, type_room, capacity, price_per_night, status, is_active, created_at FROM \"hotelNova\".rooms");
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

    private Room mapRowToRoom(ResultSet rs) throws SQLException {
        return new Room(
            rs.getInt("room_id"),
            rs.getInt("number_room"),
            rs.getString("type_room"),
            rs.getBigDecimal("price_per_night"),
            rs.getString("status"),
            rs.getBoolean("is_active"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getInt("capacity")
        );
    }
}