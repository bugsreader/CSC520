# CSC520 - Multithreaded Hotel Booking System (Java)

Universiti Teknologi MARA (UiTM) — Principles of Operating Systems

## Ringkasan Sistem
Sistem tempahan hotel berasaskan **Java Swing GUI** yang menunjukkan konsep multithreading dan sinkronisasi OS:
- **Elak Race Condition / Double Booking** menggunakan `synchronized` dalam `HotelManager`.
- **6 Kelas Utama Berfungsi Berasingan:**
  1. `Room.java` — Model data bilik hotel (`AVAILABLE`, `BOOKED`, `CLEANING`).
  2. `HotelManager.java` — Pengurus sumber terkongsi (*thread-safe* dengan `synchronized`).
  3. `BookingTask.java` — `implements Runnable` untuk memproses tempahan serentak (`Thread.sleep()`, `Thread.currentThread()`).
  4. `HousekeepingThread.java` — `extends Thread` sebagai servis latar belakang (`start()`, `run()`, `sleep()`, `interrupt()`, `isInterrupted()`).
  5. `BookingExecutorManager.java` — Menggunakan `ExecutorService` (`Executors.newFixedThreadPool`) & `Thread.join()`.
  6. `HotelBookingGUI.java` — Java Swing GUI untuk paparan status bilik *real-time* & log aktiviti thread.

## Cara Compile & Run
```powershell
javac -d out src/hotel/*.java
java -cp out hotel.HotelBookingGUI
```

## Branch Workflow
- `izzat` — pembangunan & kemas kini kerja
- `main` — versi yang telah disemak
