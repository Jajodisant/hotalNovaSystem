package org.hotelnova.dao.impl;

import org.hotelnova.dao.ReservationDAO;
import org.hotelnova.model.Guest;
import org.hotelnova.model.Reservation;
import org.hotelnova.model.Room;
import org.hotelnova.util.ConnectionDB;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservationDAOImpl implements ReservationDAO {

    @Override
    public void save(Reservation reservation) {
        String sql = "INSERT INTO \"hotelNova\".reservations (guest_id, room_id, check_in_date, check_out_date, total_amount) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, reservation.getGuest().getIdPerson());
            stmt.setInt(2, reservation.getRoom().getRoomId());
            stmt.setDate(3, Date.valueOf(reservation.getCheckInDate().toLocalDate()));
            stmt.setDate(4, Date.valueOf(reservation.getCheckOutDate().toLocalDate()));
            stmt.setBigDecimal(5, reservation.getTotalAmount());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    reservation.setReservationId(keys.getInt(1));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error saving reservation: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Reservation reservation) {
        String sql = "UPDATE \"hotelNova\".reservations SET guest_id = ?, room_id = ?, check_in_date = ?, check_out_date = ?, total_amount = ? WHERE reservation_id = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reservation.getGuest().getIdPerson());
            stmt.setInt(2, reservation.getRoom().getRoomId());
            stmt.setDate(3, Date.valueOf(reservation.getCheckInDate().toLocalDate()));
            stmt.setDate(4, Date.valueOf(reservation.getCheckOutDate().toLocalDate()));
            stmt.setBigDecimal(5, reservation.getTotalAmount());
            stmt.setInt(6, reservation.getReservationId());
            stmt.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error updating reservation: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Reservation> findById(Integer id) {
        String sql = baseReservationQuery() + " WHERE res.reservation_id = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToReservation(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding reservation by id: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Reservation> findAll() {
        String sql = baseReservationQuery() + " ORDER BY res.check_in_date DESC, res.reservation_id DESC";
        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reservations.add(mapRowToReservation(rs));
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding all reservations: " + e.getMessage(), e);
        }

        return reservations;
    }

    @Override
    public List<Reservation> findByRoomNumber(Integer roomNumber) {
        String sql = baseReservationQuery() + " WHERE r.number_room = ? ORDER BY res.check_in_date DESC, res.reservation_id DESC";
        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapRowToReservation(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding reservations by room: " + e.getMessage(), e);
        }

        return reservations;
    }

    @Override
    public boolean hasOverlappingReservation(Integer roomId, LocalDate checkIn, LocalDate checkOut, Integer excludeReservationId) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM \"hotelNova\".reservations " +
            "WHERE room_id = ? AND ? < check_out_date AND ? > check_in_date"
        );

        if (excludeReservationId != null) {
            sql.append(" AND reservation_id <> ?");
        }

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            stmt.setInt(1, roomId);
            stmt.setDate(2, Date.valueOf(checkIn));
            stmt.setDate(3, Date.valueOf(checkOut));

            if (excludeReservationId != null) {
                stmt.setInt(4, excludeReservationId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error checking reservation overlap: " + e.getMessage(), e);
        }
    }

    private String baseReservationQuery() {
        return "SELECT " +
            "res.reservation_id, res.check_in_date, res.check_out_date, res.total_amount, res.created_at AS reservation_created_at, " +
            "g.id_person AS guest_id, g.name AS guest_name, g.last_name AS guest_last_name, g.email AS guest_email, g.phone_number AS guest_phone, g.address AS guest_address, " +
            "r.room_id, r.number_room, r.type_room, r.capacity, r.price_per_night, r.status, r.is_active, r.created_at AS room_created_at " +
            "FROM \"hotelNova\".reservations res " +
            "INNER JOIN \"hotelNova\".guests g ON g.id_person = res.guest_id " +
            "INNER JOIN \"hotelNova\".rooms r ON r.room_id = res.room_id";
    }

    private Reservation mapRowToReservation(ResultSet rs) throws SQLException {
        Guest guest = new Guest(
            rs.getInt("guest_id"),
            rs.getString("guest_name"),
            rs.getString("guest_last_name"),
            rs.getString("guest_email"),
            rs.getString("guest_phone"),
            rs.getString("guest_address")
        );

        Room room = new Room(
            rs.getInt("room_id"),
            rs.getInt("number_room"),
            rs.getString("type_room"),
            rs.getBigDecimal("price_per_night"),
            rs.getString("status"),
            rs.getBoolean("is_active"),
            rs.getTimestamp("room_created_at").toLocalDateTime(),
            rs.getInt("capacity")
        );

        Timestamp createdAt = rs.getTimestamp("reservation_created_at");

        return new Reservation(
            rs.getInt("reservation_id"),
            guest,
            room,
            rs.getDate("check_in_date").toLocalDate().atStartOfDay(),
            rs.getDate("check_out_date").toLocalDate().atStartOfDay(),
            rs.getBigDecimal("total_amount"),
            createdAt != null ? createdAt.toLocalDateTime() : null
        );
    }
}
