package com.example.Hotel.dao;

import com.example.Hotel.db.DBConnection;
import com.example.Hotel.exceptions.DAOException;
import com.example.Hotel.model.Guest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class GuestDAO {
    private static final Logger logger = LoggerFactory.getLogger(GuestDAO.class);

    public Guest create(Guest guest) {
        String sql = "INSERT INTO guest (name, email, phone) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, guest.getName());
            ps.setString(2, guest.getEmail());
            ps.setString(3, guest.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) guest.setGuestId(keys.getInt(1));
            }
            logger.info("Created guest: {}", guest);
            return guest;
        } catch (SQLException e) {
            logger.error("Error creating guest", e);
            throw new DAOException("Error creating guest", e);
        }
    }

    public Guest findById(int guestId) {
        String sql = "SELECT guest_id, name, email, phone FROM guest WHERE guest_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Guest g = new Guest();
                    g.setGuestId(rs.getInt("guest_id"));
                    g.setName(rs.getString("name"));
                    g.setEmail(rs.getString("email"));
                    g.setPhone(rs.getString("phone"));
                    return g;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error finding guest", e);
        }
    }
}

