package hotel;

import java.util.function.Consumer;

/**
 * Background housekeeping service implemented by extending the Thread class.
 * Demonstrates Thread.start(), Thread.run(), Thread.sleep(), Thread.interrupt(),
 * and Thread.isInterrupted().
 */
public class HousekeepingThread extends Thread {

    private final HotelManager hotelManager;
    private final int intervalMs;
    private final Consumer<String> logger;

    public HousekeepingThread(HotelManager hotelManager, int intervalMs, Consumer<String> logger) {
        super("Housekeeping-Thread");
        this.hotelManager = hotelManager;
        this.intervalMs = intervalMs;
        this.logger = logger;
    }

    @Override
    public void run() {
        if (logger != null) {
            logger.accept("[" + getName() + "] Started background housekeeping service.");
        }

        while (!isInterrupted()) {
            try {
                Thread.sleep(intervalMs);
                hotelManager.cleanRoomsWaiting(getName());
            } catch (InterruptedException e) {
                // Restore interrupt status and exit loop cleanly
                interrupt();
                if (logger != null) {
                    logger.accept("[" + getName() + "] Interrupted. Stopping housekeeping service.");
                }
                break;
            }
        }
    }
}
