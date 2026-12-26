# CSC520 Project Specification (`SPEC.md`)

> **Single Source of Truth:** Semua pembangunan kod dan dokumentasi mesti merujuk kepada fail ini supaya skop projek kekal ikut matlamat asal.

## 1. Maklumat Projek
- **Subjek:** CSC520 — Principles of Operating Systems (UiTM)
- **Tajuk Projek:** Multithreaded Hotel Booking System (Sistem Tempahan Hotel)
- **Interface:** Java Swing GUI (Paparan status bilik real-time + log aktiviti thread)
- **Branch Workflow:** `izzat` (pembangunan & ujian) → `main` (selepas semakan)

## 2. Keperluan Wajib (Mengikut Rubrik & Syarat Projek)
1. **Bahasa Pengaturcaraan:** Java (JDK standard library, tiada library luar diperlukan).
2. **Interface:** Java Swing GUI (`JFrame`, jadual/kad bilik, kawalan simulasi & tempahan manual, panel log thread).
3. **Implementasi Multithreading (Gabungan ketiga-tiganya):**
   - `Runnable` interface (`BookingTask`)
   - `extends Thread` (`HousekeepingThread`)
   - `ExecutorService` (`BookingExecutorManager`)
4. **Sekurang-kurangnya 5 Kelas Utama Berfungsi Berasingan:**
   1. `Room.java` — Model data bilik hotel (nombor bilik, jenis, harga, status, tetamu semasa).
   2. `HotelManager.java` — Pengurus sumber terkongsi dengan `synchronized` untuk elak *race condition / double booking*.
   3. `BookingTask.java` — `implements Runnable` untuk memproses tempahan tetamu secara serentak (`Thread.sleep()`, `Thread.currentThread()`).
   4. `HousekeepingThread.java` — `extends Thread` sebagai *background service* yang mengemas & melepaskan bilik selepas checkout (`start()`, `run()`, `sleep()`, `interrupt()`, `isInterrupted()`).
   5. `BookingExecutorManager.java` — Mengurus *thread pool* menggunakan `ExecutorService` (`Executors.newFixedThreadPool`) bagi simulasi tempahan serentak (`submit()`, `shutdown()`, `awaitTermination()`).
   6. `HotelBookingGUI.java` — Kelas utama (`main`) dengan Java Swing GUI untuk interaksi pengguna dan pemantauan thread.
5. **Thread Methods Yang Digunakan & Dijelaskan (Minimum 3):**
   - `Thread.start()`
   - `Thread.run()`
   - `Thread.sleep()`
   - `Thread.interrupt()` & `Thread.isInterrupted()`
   - `Thread.join()`

## 3. Out of Scope (Elak Melalut)
- Tiada sambungan database luaran (MySQL/PostgreSQL) — semua data disimpan dalam memori supaya mudah dijalankan di mana-mana PC semasa pembentangan.
- Tiada login/authentication sistem yang kompleks.
- Tiada framework luaran (Maven/Gradle/Spring) — cukup `javac` & `java` standard.

## 4. Milestones
1. **Fasa 1:** Kemas kini `SPEC.md` & pastikan JDK tersedia.
2. **Fasa 2:** Bina 5 kelas teras (`Room`, `HotelManager`, `BookingTask`, `HousekeepingThread`, `BookingExecutorManager`).
3. **Fasa 3:** Bina `HotelBookingGUI` (Swing) dengan status bilik real-time, simulasi concurrent booking, tempahan manual, & log thread.
4. **Fasa 4:** Compile, uji semua kes (termasuk race condition prevention & thread interrupt), commit & push ke branch `izzat`.
