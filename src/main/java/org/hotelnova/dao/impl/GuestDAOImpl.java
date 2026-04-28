package org.hotelnova.dao.impl;

import org.hotelnova.dao.GuestDAO;
import org.hotelnova.model.Guest;
import org.hotelnova.util.ConnectionDB;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GuestDAOImpl implements GuestDAO {

    @Override
    public void save(Guest guest) {
        String sql = "INSERT INTO \"hotelNova\".guests (name, last_name, email, phone_number, address) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, guest.getName());
            stmt.setString(2, guest.getLastName());
            stmt.setString(3, guest.getEmail());
            stmt.setString(4, guest.getPhoneNumber());
            stmt.setString(5, guest.getAddress());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    guest.setIdPerson(keys.getInt(1));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error saving guest: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Guest guest) {
        String sql = "UPDATE \"hotelNova\".guests SET name = ?, last_name = ?, email = ?, phone_number = ?, address = ? WHERE id_person = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, guest.getName());
            stmt.setString(2, guest.getLastName());
            stmt.setString(3, guest.getEmail());
            stmt.setString(4, guest.getPhoneNumber());
            stmt.setString(5, guest.getAddress());
            stmt.setInt(6, guest.getIdPerson());
            stmt.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error updating guest: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Guest> findById(Integer id) {
        String sql = "SELECT id_person, name, last_name, email, phone_number, address FROM \"hotelNova\".guests WHERE id_person = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToGuest(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding guest by id: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Guest> findByEmail(String email) {
        String sql = "SELECT id_person, name, last_name, email, phone_number, address FROM \"hotelNova\".guests WHERE email = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToGuest(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding guest by email: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Guest> findAll() {
        String sql = "SELECT id_person, name, last_name, email, phone_number, address FROM \"hotelNova\".guests ORDER BY name, last_name";
        List<Guest> guests = new ArrayList<>();

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                guests.add(mapRowToGuest(rs));
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding all guests: " + e.getMessage(), e);
        }

        return guests;
    }

    private Guest mapRowToGuest(ResultSet rs) throws SQLException {
        return new Guest(
            rs.getInt("id_person"),
            rs.getString("name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getString("phone_number"),
            rs.getString("address")
        );
    }
}
