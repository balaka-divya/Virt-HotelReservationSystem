package com.example.Hotel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Reservation {
    private int reservationId;
    private int guestId;
    private int roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BigDecimal totalAmount;

    public Reservation() {}

    public Reservation(int guestId, int roomId, LocalDate checkIn, LocalDate checkOut, BigDecimal totalAmount) {
        this.guestId = guestId;
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
    }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }
    public int getGuestId() { return guestId; }
    public void setGuestId(int guestId) { this.guestId = guestId; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    @Override
    public String toString() {
        return "Reservation{" + "reservationId=" + reservationId + ", guestId=" + guestId +
                ", roomId=" + roomId + ", checkIn=" + checkIn + ", checkOut=" + checkOut +
                ", totalAmount=" + totalAmount + '}';
    }
}

