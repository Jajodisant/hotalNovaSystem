package org.hotelnova.dao.impl;

import org.hotelnova.dao.GenericDAO;
import org.hotelnova.model.User;
import org.hotelnova.util.ConnectionDB;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class UserDAOImpl implements GenericDAO<User, Integer> {

    @Override
    public void save(User entity) {
        // TODO: Implement save
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void update(User entity) {
        // TODO: Implement update
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Optional<User> findById(Integer id) {
        // TODO: Implement findById
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<User> findAll() {
        // TODO: Implement findAll
        throw new UnsupportedOperationException("Not implemented yet");
    }
}