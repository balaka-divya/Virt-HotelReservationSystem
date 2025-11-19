package com.example.Hotel;

import com.example.Hotel.dao.GuestDAO;
import com.example.Hotel.dao.ReservationDAO;
import com.example.Hotel.dao.RoomDAO;
import com.example.Hotel.model.Guest;
import com.example.Hotel.model.Reservation;
import com.example.Hotel.model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GuestDAO guestDAO = new GuestDAO();
        RoomDAO roomDAO = new RoomDAO();
        ReservationDAO reservationDAO = new ReservationDAO();

        System.out.println("=== Hotel Reservation System ===");

        boolean exit = false;
        while (!exit) {
            System.out.println("\nMenu:");
            System.out.println("1) Add guest");
            System.out.println("2) Add room");
            System.out.println("3) List available rooms");
            System.out.println("4) Make reservation");
            System.out.println("5) Cancel reservation");
            System.out.println("6) List all rooms");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Name: ");
                        String name = scanner.nextLine();
                        System.out.print("Email: ");
                        String email = scanner.nextLine();
                        System.out.print("Phone: ");
                        String phone = scanner.nextLine();
                        Guest g = new Guest(name, email, phone);
                        guestDAO.create(g);
                        System.out.println("Guest created with ID: " + g.getGuestId());
                    }
                    case "2" -> {
                        System.out.print("Room number: ");
                        String number = scanner.nextLine();
                        System.out.print("Type: ");
                        String type = scanner.nextLine();
                        System.out.print("Price per night: ");
                        String priceStr = scanner.nextLine();
                        BigDecimal price = new BigDecimal(priceStr);
                        Room r = new Room(number, type, price);
                        roomDAO.create(r);
                        System.out.println("Room created with ID: " + r.getRoomId());
                    }
                    case "3" -> {
                        List<Room> avail = roomDAO.findAllAvailable();
                        System.out.println("Available rooms:");
                        avail.forEach(System.out::println);
                    }
                    case "4" -> {
                        System.out.print("Guest ID: ");
                        int guestId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Room ID: ");
                        int roomId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Check-in (YYYY-MM-DD): ");
                        LocalDate in = LocalDate.parse(scanner.nextLine());
                        System.out.print("Check-out (YYYY-MM-DD): ");
                        LocalDate out = LocalDate.parse(scanner.nextLine());
                        Reservation res = new Reservation(guestId, roomId, in, out, null);
                        reservationDAO.createReservation(res);
                        System.out.println("Reservation created. ID: " + res.getReservationId() +
                                ", total: " + res.getTotalAmount());
                    }
                    case "5" -> {
                        System.out.print("Reservation ID to cancel: ");
                        int resId = Integer.parseInt(scanner.nextLine());
                        boolean ok = reservationDAO.cancelReservation(resId);
                        System.out.println(ok ? "Cancelled." : "Reservation not found.");
                    }
                    case "6" -> {
                        List<Room> all = roomDAO.findAll();
                        all.forEach(System.out::println);
                    }
                    case "0" -> exit = true;
                    default -> System.out.println("Unknown option");
                }
            } catch (Exception e) {
                logger.error("Operation failed", e);
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Goodbye!");
        scanner.close();
    }
}

