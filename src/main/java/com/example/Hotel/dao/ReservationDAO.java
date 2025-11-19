package com.example.Hotel.dao;

import com.example.Hotel.db.DBConnection;
import com.example.Hotel.exceptions.DAOException;
import com.example.Hotel.model.Reservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;

public class ReservationDAO {
    private static final Logger logger = LoggerFactory.getLogger(ReservationDAO.class);
    private final RoomDAO roomDAO = new RoomDAO();

    public Reservation createReservation(Reservation reservation) {
        String checkSql = "SELECT status, price_per_night FROM room WHERE room_id = ?";
        String insertSql = "INSERT INTO reservation (guest_id, room_id, check_in, check_out, total_amount) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            // check availability
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, reservation.getRoomId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        throw new DAOException("Room not found");
                    }
                    String status = rs.getString("status");
                    if (!"AVAILABLE".equalsIgnoreCase(status)) {
                        conn.rollback();
                        throw new DAOException("Room is not available");
                    }
                    BigDecimal price = rs.getBigDecimal("price_per_night");

                    long nights = ChronoUnit.DAYS.between(reservation.getCheckIn(), reservation.getCheckOut());
                    if (nights <= 0) {
                        conn.rollback();
                        throw new DAOException("Check-out must be after check-in");
                    }
                    BigDecimal total = price.multiply(BigDecimal.valueOf(nights));
                    reservation.setTotalAmount(total);
                }
            }

            // insert reservation
            try (PreparedStatement ps2 = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps2.setInt(1, reservation.getGuestId());
                ps2.setInt(2, reservation.getRoomId());
                ps2.setDate(3, Date.valueOf(reservation.getCheckIn()));
                ps2.setDate(4, Date.valueOf(reservation.getCheckOut()));
                ps2.setBigDecimal(5, reservation.getTotalAmount());
                ps2.executeUpdate();
                try (ResultSet keys = ps2.getGeneratedKeys()) {
                    if (keys.next()) reservation.setReservationId(keys.getInt(1));
                }
            }

            // update room status
            try (PreparedStatement ps3 = conn.prepareStatement("UPDATE room SET status = 'OCCUPIED' WHERE room_id = ?")) {
                ps3.setInt(1, reservation.getRoomId());
                ps3.executeUpdate();
            }

            conn.commit();
            logger.info("Created reservation: {}", reservation);
            return reservation;
        } catch (SQLException e) {
            throw new DAOException("Error creating reservation", e);
        }
    }

    // additional helper: cancel reservation (release room)
    public boolean cancelReservation(int reservationId) {
        String findSql = "SELECT room_id FROM reservation WHERE reservation_id = ?";
        String deleteSql = "DELETE FROM reservation WHERE reservation_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            Integer roomId = null;
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setInt(1, reservationId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        roomId = rs.getInt("room_id");
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement ps2 = conn.prepareStatement(deleteSql)) {
                ps2.setInt(1, reservationId);
                ps2.executeUpdate();
            }

            if (roomId != null) {
                try (PreparedStatement ps3 = conn.prepareStatement("UPDATE room SET status = 'AVAILABLE' WHERE room_id = ?")) {
                    ps3.setInt(1, roomId);
                    ps3.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            throw new DAOException("Error cancelling reservation", e);
        }
    }
}

