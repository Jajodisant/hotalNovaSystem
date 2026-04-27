package org.hotelnova;

import org.hotelnova.util.ConnectionDB;
import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        try {
            Connection conn = ConnectionDB.getConnection();
            System.out.println("✅ Connection successful to the database: " + conn.getMetaData().getURL());
            conn.close();
        } catch (Exception e) {
            System.err.println("❌ Connection failed:");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
