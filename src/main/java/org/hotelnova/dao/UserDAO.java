package org.hotelnova.dao;

import org.hotelnova.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDAO {
    void save(User user);
    void update(User user);
    Optional<User> findById(Integer id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    long countUsers();
}
