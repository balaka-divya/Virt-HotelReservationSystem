package com.example.Hotel.model;

import java.math.BigDecimal;

public class Room {
    private int roomId;
    private String number;
    private String type;
    private BigDecimal pricePerNight;
    private String status; // AVAILABLE, OCCUPIED, MAINTENANCE

    public Room() {}

    public Room(String number, String type, BigDecimal pricePerNight) {
        this.number = number;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.status = "AVAILABLE";
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Room{" + "roomId=" + roomId + ", number='" + number + '\'' +
                ", type='" + type + '\'' + ", pricePerNight=" + pricePerNight +
                ", status='" + status + '\'' + '}';
    }
}

