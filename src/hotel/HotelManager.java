package hotel;

import hotel.Room.RoomStatus;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Shared resource manager for all hotel rooms.
 * Uses synchronized methods (mutual exclusion) to prevent race conditions
 * and double-booking when multiple threads access rooms concurrently.
 */
public class HotelManager {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<Room> rooms;
    private final Consumer<String> logger;
    private final Runnable onStateChanged;

    public HotelManager(Consumer<String> logger, Runnable onStateChanged) {
        this.rooms = new ArrayList<>();
        this.logger = logger;
        this.onStateChanged = onStateChanged;
        initializeRooms();
    }

    private void initializeRooms() {
        rooms.add(new Room(101, "Standard", 150.00));
        rooms.add(new Room(102, "Standard", 150.00));
        rooms.add(new Room(103, "Standard", 150.00));
        rooms.add(new Room(201, "Deluxe", 250.00));
        rooms.add(new Room(202, "Deluxe", 250.00));
        rooms.add(new Room(203, "Deluxe", 250.00));
        rooms.add(new Room(301, "Suite", 450.00));
        rooms.add(new Room(302, "Suite", 450.00));
    }

    private void log(String message) {
        String timestamped = "[" + LocalTime.now().format(TIME_FMT) + "] " + message;
        if (logger != null) {
            logger.accept(timestamped);
        } else {
            System.out.println(timestamped);
        }
    }

    private void notifyChange() {
        if (onStateChanged != null) {
            onStateChanged.run();
        }
    }

    private Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    /**
     * Books a specific room atomically.
     * Synchronized ensures only one thread can check and modify a room at a time.
     */
    public synchronized boolean bookRoom(int roomNumber, String guestName, String threadName) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            log(threadName + " -> FAILED: Room " + roomNumber + " does not exist.");
            return false;
        }

        if (room.getStatus() == RoomStatus.AVAILABLE) {
            room.setStatus(RoomStatus.BOOKED);
            room.setGuestName(guestName);
            log(threadName + " -> SUCCESS: Booked Room " + roomNumber + " for " + guestName);
            notifyChange();
            return true;
        } else {
            log(threadName + " -> BLOCKED: Room " + roomNumber + " is currently "
                    + room.getStatus() + " (Guest: " + room.getGuestName() + "). "
                    + guestName + " could not double-book.");
            return false;
        }
    }

    /**
     * Books the first available room atomically.
     */
    public synchronized boolean bookAnyAvailableRoom(String guestName, String threadName) {
        for (Room room : rooms) {
            if (room.getStatus() == RoomStatus.AVAILABLE) {
                room.setStatus(RoomStatus.BOOKED);
                room.setGuestName(guestName);
                log(threadName + " -> SUCCESS: Auto-assigned Room " + room.getRoomNumber()
                        + " (" + room.getType() + ") to " + guestName);
                notifyChange();
                return true;
            }
        }
        log(threadName + " -> FULL: No available rooms left for " + guestName);
        return false;
    }

    /**
     * Checks out a booked room and marks it for housekeeping (CLEANING).
     */
    public synchronized boolean checkOutRoom(int roomNumber, String threadName) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            log(threadName + " -> FAILED: Room " + roomNumber + " not found.");
            return false;
        }

        if (room.getStatus() == RoomStatus.BOOKED) {
            String previousGuest = room.getGuestName();
            room.setStatus(RoomStatus.CLEANING);
            room.setGuestName("-");
            log(threadName + " -> CHECKOUT: " + previousGuest + " checked out of Room "
                    + roomNumber + ". Status set to CLEANING.");
            notifyChange();
            return true;
        } else {
            log(threadName + " -> INFO: Room " + roomNumber + " cannot check out (Status: "
                    + room.getStatus() + ").");
            return false;
        }
    }

    /**
     * Cleans all rooms currently in CLEANING state and sets them back to AVAILABLE.
     */
    public synchronized int cleanRoomsWaiting(String threadName) {
        int cleanedCount = 0;
        for (Room room : rooms) {
            if (room.getStatus() == RoomStatus.CLEANING) {
                room.setStatus(RoomStatus.AVAILABLE);
                room.setGuestName("-");
                cleanedCount++;
                log(threadName + " -> CLEANED: Room " + room.getRoomNumber() + " is now AVAILABLE.");
            }
        }
        if (cleanedCount > 0) {
            notifyChange();
        }
        return cleanedCount;
    }

    /**
     * Resets all rooms back to AVAILABLE for fresh simulation runs.
     */
    public synchronized void resetAllRooms(String threadName) {
        for (Room room : rooms) {
            room.setStatus(RoomStatus.AVAILABLE);
            room.setGuestName("-");
        }
        log(threadName + " -> RESET: All rooms reset to AVAILABLE.");
        notifyChange();
    }

    /**
     * Returns a thread-safe snapshot of all rooms for the GUI table.
     */
    public synchronized List<Room> getRoomsSnapshot() {
        List<Room> snapshot = new ArrayList<>(rooms.size());
        for (Room room : rooms) {
            snapshot.add(room.copy());
        }
        return snapshot;
    }

    /**
     * Returns a summary count string: Available / Booked / Cleaning.
     */
    public synchronized String getSummaryStats() {
        int available = 0;
        int booked = 0;
        int cleaning = 0;
        for (Room room : rooms) {
            switch (room.getStatus()) {
                case AVAILABLE -> available++;
                case BOOKED -> booked++;
                case CLEANING -> cleaning++;
            }
        }
        return String.format("Available: %d  |  Booked: %d  |  Cleaning: %d",
                available, booked, cleaning);
    }
}
