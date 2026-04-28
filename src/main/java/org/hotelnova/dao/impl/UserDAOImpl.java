package org.hotelnova.dao.impl;

import org.hotelnova.dao.UserDAO;
import org.hotelnova.model.User;
import org.hotelnova.util.ConnectionDB;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    @Override
    public void save(User entity) {
        String sql = "INSERT INTO \"hotelNova\".users (user_name, pass_hash, account_type) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, entity.getUserName());
            stmt.setString(2, entity.getPassHash());
            stmt.setString(3, entity.getAccountType());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setIdPerson(keys.getInt(1));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error saving user: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(User entity) {
        String sql = "UPDATE \"hotelNova\".users SET user_name = ?, pass_hash = ?, account_type = ? WHERE user_id = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, entity.getUserName());
            stmt.setString(2, entity.getPassHash());
            stmt.setString(3, entity.getAccountType());
            stmt.setInt(4, entity.getIdPerson());
            stmt.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error updating user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(Integer id) {
        String sql = "SELECT user_id, user_name, pass_hash, account_type FROM \"hotelNova\".users WHERE user_id = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding user by id: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT user_id, user_name, pass_hash, account_type FROM \"hotelNova\".users WHERE user_name = ?";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding user by username: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT user_id, user_name, pass_hash, account_type FROM \"hotelNova\".users ORDER BY user_name";
        List<User> users = new ArrayList<>();

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error finding all users: " + e.getMessage(), e);
        }

        return users;
    }

    @Override
    public long countUsers() {
        String sql = "SELECT COUNT(*) FROM \"hotelNova\".users";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0L;
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Error counting users: " + e.getMessage(), e);
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setIdPerson(rs.getInt("user_id"));
        user.setUserName(rs.getString("user_name"));
        user.setPassHash(rs.getString("pass_hash"));
        user.setAccountType(rs.getString("account_type"));
        return user;
    }
}
