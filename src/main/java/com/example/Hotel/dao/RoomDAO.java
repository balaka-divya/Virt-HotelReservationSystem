package com.example.Hotel.dao;

import com.example.Hotel.db.DBConnection;
import com.example.Hotel.exceptions.DAOException;
import com.example.Hotel.model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {
    private static final Logger logger = LoggerFactory.getLogger(RoomDAO.class);

    public Room create(Room room) {
        String sql = "INSERT INTO room (number, type, price_per_night, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, room.getNumber());
            ps.setString(2, room.getType());
            ps.setBigDecimal(3, room.getPricePerNight());
            ps.setString(4, room.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) room.setRoomId(keys.getInt(1));
            }
            logger.info("Created room: {}", room);
            return room;
        } catch (SQLException e) {
            throw new DAOException("Error creating room", e);
        }
    }

    public Room findById(int roomId) {
        String sql = "SELECT room_id, number, type, price_per_night, status FROM room WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Room r = new Room();
                    r.setRoomId(rs.getInt("room_id"));
                    r.setNumber(rs.getString("number"));
                    r.setType(rs.getString("type"));
                    r.setPricePerNight(rs.getBigDecimal("price_per_night"));
                    r.setStatus(rs.getString("status"));
                    return r;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error finding room", e);
        }
    }

    public List<Room> findAllAvailable() {
        String sql = "SELECT room_id, number, type, price_per_night, status FROM room WHERE status = 'AVAILABLE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Room> list = new ArrayList<>();
            while (rs.next()) {
                Room r = new Room();
                r.setRoomId(rs.getInt("room_id"));
                r.setNumber(rs.getString("number"));
                r.setType(rs.getString("type"));
                r.setPricePerNight(rs.getBigDecimal("price_per_night"));
                r.setStatus(rs.getString("status"));
                list.add(r);
            }
            return list;
        } catch (SQLException e) {
            throw new DAOException("Error listing available rooms", e);
        }
    }

    public boolean updateStatus(int roomId, String status) {
        String sql = "UPDATE room SET status = ? WHERE room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Error updating room status", e);
        }
    }

    public List<Room> findAll() {
        String sql = "SELECT room_id, number, type, price_per_night, status FROM room";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Room> list = new ArrayList<>();
            while (rs.next()) {
                Room r = new Room();
                r.setRoomId(rs.getInt("room_id"));
                r.setNumber(rs.getString("number"));
                r.setType(rs.getString("type"));
                r.setPricePerNight(rs.getBigDecimal("price_per_night"));
                r.setStatus(rs.getString("status"));
                list.add(r);
            }
            return list;
        } catch (SQLException e) {
            throw new DAOException("Error listing rooms", e);
        }
    }
}

