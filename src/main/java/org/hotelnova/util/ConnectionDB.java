package org.hotelnova.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConnectionDB {

    private static final Logger LOGGER = Logger.getLogger(ConnectionDB.class.getName());

    public static Connection getConnection() throws SQLException, IOException {
        Properties props = new Properties();

        // Read file properties
        try (InputStream fis = ConnectionDB.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (fis == null) {
                throw new RuntimeException("JDBC connection error: The config.properties file could not be found!");
            }

            props.load(fis);

            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String pass = props.getProperty("db.password");

            if (url == null || user == null || pass == null) {
                throw new RuntimeException("Some configuration properties are missing in config.properties");
            }

            // Explicitly load the PostgreSQL driver to ensure it is registered
            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("PostgreSQL JDBC driver not found in classpath", e);
            }

            // Establish the connection using DriverManager
            return DriverManager.getConnection(url, user, pass);
        } catch (IOException | SQLException e) {
            LOGGER.log(Level.SEVERE, "Critical error connecting to the database", e);
            throw new RuntimeException("Database connection error", e);
        }
    }
}
