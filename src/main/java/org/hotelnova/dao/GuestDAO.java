package org.hotelnova.dao;

import org.hotelnova.model.Guest;

import java.util.List;
import java.util.Optional;

public interface GuestDAO {
    void save(Guest guest);
    void update(Guest guest);
    Optional<Guest> findById(Integer id);
    Optional<Guest> findByEmail(String email);
    List<Guest> findAll();
}
