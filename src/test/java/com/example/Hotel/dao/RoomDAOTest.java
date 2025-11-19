package com.example.Hotel.dao;

import com.example.Hotel.model.Room;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RoomDAOTest {

    private static RoomDAO roomDAO;
    // store created room id so later tests can update/cleanup
    private static int createdRoomId = -1;
    // unique room number to avoid collisions with existing data
    private static String testRoomNumber;

    @BeforeAll
    public static void setup() {
        roomDAO = new RoomDAO();
        testRoomNumber = "T-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    @Order(1)
    public void testCreateRoom() {
        Room r = new Room(testRoomNumber, "UNIT_TEST", new BigDecimal("1234.50"));
        Room created = roomDAO.create(r);
        assertNotNull(created, "Created room should not be null");
        assertTrue(created.getRoomId() > 0, "Created room should have generated id");
        createdRoomId = created.getRoomId();
        System.out.println("✅ Created test room id = " + createdRoomId + ", number = " + testRoomNumber);
    }

    @Test
    @Order(2)
    public void testFindAllAvailable_containsCreatedRoom() {
        List<Room> available = roomDAO.findAllAvailable();
        assertNotNull(available, "Available room list should not be null");
        boolean found = available.stream()
                .anyMatch(r -> testRoomNumber.equals(r.getNumber()) && r.getRoomId() == createdRoomId);
        assertTrue(found, "Created test room should appear in available rooms");
        System.out.println("✅ Created test room appears in available rooms (count = " + available.size() + ")");
    }

    @Test
    @Order(3)
    public void testUpdateRoomStatus() {
        assertTrue(createdRoomId > 0, "createdRoomId must be set by testCreateRoom");
        boolean updated = roomDAO.updateStatus(createdRoomId, "OCCUPIED");
        assertTrue(updated, "updateStatus should return true for existing room");
        // verify room no longer appears in available list
        List<Room> available = roomDAO.findAllAvailable();
        boolean stillAvailable = available.stream().anyMatch(r -> r.getRoomId() == createdRoomId);
        assertFalse(stillAvailable, "Room should not be listed as AVAILABLE after marking OCCUPIED");
        System.out.println("✅ Room status updated to OCCUPIED and verified not available.");
    }

    @Test
    @Order(4)
    public void testResetRoomStatus_cleanup() {
        // set status back to AVAILABLE so tests don't leave DB in OCCUPIED state
        assertTrue(createdRoomId > 0, "createdRoomId must be set");
        boolean updated = roomDAO.updateStatus(createdRoomId, "AVAILABLE");
        assertTrue(updated, "Should be able to set room back to AVAILABLE");
        // confirm it exists in findAll()
        List<Room> all = roomDAO.findAll();
        Optional<Room> opt = all.stream().filter(r -> r.getRoomId() == createdRoomId).findFirst();
        assertTrue(opt.isPresent(), "Created room should still exist");
        assertEquals("AVAILABLE", opt.get().getStatus(), "Room status should be AVAILABLE after reset");
        System.out.println("✅ Cleanup: Room status reset to AVAILABLE.");
    }
}
