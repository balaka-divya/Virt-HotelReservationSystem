package com.example.Hotel.dao;

import com.example.Hotel.db.DBConnection;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    @Test
    public void testGetConnection() {
        try (Connection conn = DBConnection.getConnection()) {
            Assertions.assertNotNull(conn, "Connection should not be null");
            Assertions.assertFalse(conn.isClosed(), "Connection should be open");
            System.out.println("✅ Database connection successful (URL used in DBConnection).");
        } catch (SQLException e) {
            e.printStackTrace();
            Assertions.fail("Database connection failed: " + e.getMessage());
        }
    }
}
