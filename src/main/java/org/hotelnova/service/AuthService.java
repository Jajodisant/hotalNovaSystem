package org.hotelnova.service;

import org.hotelnova.dao.UserDAO;
import org.hotelnova.dao.impl.UserDAOImpl;
import org.hotelnova.exception.AuthenticationException;
import org.hotelnova.model.User;
import org.hotelnova.util.PasswordUtils;

import java.util.Locale;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAOImpl();
    }

    public void ensureDefaultUsers() {
        if (userDAO.countUsers() > 0) {
            return;
        }

        userDAO.save(createUser("jainer", "jainer123", "OWNER"));
        userDAO.save(createUser("recepcion", "recepcion123", "RECEPTIONIST"));
        userDAO.save(createUser("cliente", "cliente123", "CUSTOMER"));
    }

    public User authenticate(String username, String rawPassword) throws AuthenticationException {
        if (username == null || username.trim().isEmpty() || rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new AuthenticationException("Username and password are required");
        }

        User user = userDAO.findByUsername(username.trim())
            .orElseThrow(() -> new AuthenticationException("Invalid credentials"));

        if (!PasswordUtils.matches(rawPassword, user.getPassHash())) {
            throw new AuthenticationException("Invalid credentials");
        }

        user.setAccountType(normalizeRole(user.getAccountType()));
        return user;
    }

    private User createUser(String username, String rawPassword, String role) {
        User user = new User();
        user.setUserName(username);
        user.setPassHash(PasswordUtils.hashPassword(rawPassword));
        user.setAccountType(normalizeRole(role));
        return user;
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return "";
        }

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);
        return switch (normalizedRole) {
            case "ADMIN" -> "OWNER";
            case "GUEST" -> "CUSTOMER";
            default -> normalizedRole;
        };
    }
}
