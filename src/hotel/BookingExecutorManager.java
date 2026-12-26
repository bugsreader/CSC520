package hotel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Manages concurrent booking simulations using the Java Executor Framework
 * (ExecutorService fixed thread pool), as well as standalone Thread.join() demo.
 */
public class BookingExecutorManager {

    private final HotelManager hotelManager;
    private final Consumer<String> logger;

    public BookingExecutorManager(HotelManager hotelManager, Consumer<String> logger) {
        this.hotelManager = hotelManager;
        this.logger = logger;
    }

    /**
     * Simulates 6 guests booking simultaneously using a 4-thread ExecutorService pool.
     * Multiple guests target Room 101 & Room 201 intentionally to demonstrate
     * that synchronized prevents double-booking.
     */
    public void runConcurrentSimulation(Runnable onComplete) {
        // Run coordinator in a separate Thread so the Swing UI stays responsive
        Thread coordinator = new Thread(() -> {
            log("[ExecutorManager] Starting concurrent booking simulation (Pool Size = 4)...");
            ExecutorService executor = Executors.newFixedThreadPool(4);

            List<BookingTask> tasks = new ArrayList<>();
            tasks.add(new BookingTask(hotelManager, "Ali", 101, 600, logger));
            tasks.add(new BookingTask(hotelManager, "Siti", 101, 550, logger)); // Contention on 101
            tasks.add(new BookingTask(hotelManager, "John", 201, 700, logger));
            tasks.add(new BookingTask(hotelManager, "Mei Ling", 201, 650, logger)); // Contention on 201
            tasks.add(new BookingTask(hotelManager, "Aiman", -1, 800, logger)); // Any available
            tasks.add(new BookingTask(hotelManager, "Nurul", -1, 900, logger)); // Any available

            for (BookingTask task : tasks) {
                executor.submit(task);
            }

            executor.shutdown();
            try {
                boolean finished = executor.awaitTermination(15, TimeUnit.SECONDS);
                if (finished) {
                    log("[ExecutorManager] All concurrent booking tasks completed.");
                } else {
                    log("[ExecutorManager] Simulation timed out; forcing shutdown.");
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                executor.shutdownNow();
                log("[ExecutorManager] Simulation interrupted.");
            }

            if (onComplete != null) {
                onComplete.run();
            }
        }, "Sim-Coordinator");

        coordinator.start();
    }

    /**
     * Runs a quick single-guest booking using a direct Thread + Runnable and Thread.join().
     */
    public void runSingleBookingWithJoin(String guestName, int roomNumber, Runnable onComplete) {
        Thread worker = new Thread(
                new BookingTask(hotelManager, guestName, roomNumber, 500, logger),
                "Guest-Thread-" + guestName.replaceAll("\\s+", "")
        );

        Thread waiter = new Thread(() -> {
            worker.start();
            try {
                worker.join();
                log("[JoinMonitor] " + worker.getName() + " finished (join() returned).");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (onComplete != null) {
                onComplete.run();
            }
        }, "Join-Waiter");

        waiter.start();
    }

    private void log(String message) {
        if (logger != null) {
            logger.accept(message);
        } else {
            System.out.println(message);
        }
    }
}
