package hotel;

/**
 * Represents a single hotel room and its current booking/cleaning state.
 */
public class Room {

    public enum RoomStatus {
        AVAILABLE,
        BOOKED,
        CLEANING
    }

    private final int roomNumber;
    private final String type;
    private final double pricePerNight;
    private RoomStatus status;
    private String guestName;

    public Room(int roomNumber, String type, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.status = RoomStatus.AVAILABLE;
        this.guestName = "-";
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getType() {
        return type;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    /**
     * Creates a shallow copy of this room for thread-safe UI snapshots.
     */
    public Room copy() {
        Room clone = new Room(this.roomNumber, this.type, this.pricePerNight);
        clone.setStatus(this.status);
        clone.setGuestName(this.guestName);
        return clone;
    }

    @Override
    public String toString() {
        return String.format("Room %d (%s - RM%.2f) [%s] Guest: %s",
                roomNumber, type, pricePerNight, status, guestName);
    }
}
