package hotel;

import java.util.function.Consumer;

/**
 * Represents a concurrent guest booking task using the Runnable interface.
 * Demonstrates Thread.currentThread() and Thread.sleep() during booking processing.
 */
public class BookingTask implements Runnable {

    private final HotelManager hotelManager;
    private final String guestName;
    private final int preferredRoomNumber; // -1 means any available room
    private final int processingDelayMs;
    private final Consumer<String> logger;

    public BookingTask(HotelManager hotelManager,
                       String guestName,
                       int preferredRoomNumber,
                       int processingDelayMs,
                       Consumer<String> logger) {
        this.hotelManager = hotelManager;
        this.guestName = guestName;
        this.preferredRoomNumber = preferredRoomNumber;
        this.processingDelayMs = processingDelayMs;
        this.logger = logger;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        if (logger != null) {
            String target = preferredRoomNumber > 0 ? "Room " + preferredRoomNumber : "Any Available Room";
            logger.accept("[" + threadName + "] Processing booking for " + guestName + " (" + target + ")...");
        }

        try {
            // Simulate payment verification & booking processing time
            Thread.sleep(processingDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (logger != null) {
                logger.accept("[" + threadName + "] Booking interrupted for " + guestName);
            }
            return;
        }

        if (preferredRoomNumber > 0) {
            hotelManager.bookRoom(preferredRoomNumber, guestName, threadName);
        } else {
            hotelManager.bookAnyAvailableRoom(guestName, threadName);
        }
    }
}
