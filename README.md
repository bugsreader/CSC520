# CSC520 — Multithreaded Hotel Booking System (Java)

Projek Kumpulan **CSC520 (Principles of Operating Systems)** — Universiti Teknologi MARA (UiTM).  
Sistem tempahan hotel berasaskan **Java Swing GUI** yang menunjukkan konsep *multithreading*, *synchronization* (elak *double booking*), dan kawalan *thread* latar belakang.

---

## Panduan Lengkap Untuk Pengguna Baharu (0 Knowledge)

Ikut **3 langkah** di bawah untuk menjalankan sistem ini di komputer yang masih kosong (tiada Java / tiada Git).

### Langkah 1: Pasang Java (JDK 21)
Sistem ini dibina menggunakan bahasa **Java**, jadi komputer perlu ada **Java Development Kit (JDK)** terlebih dahulu.

1. Buka pelayar web dan muat turun **Eclipse Temurin JDK 21 (LTS)** secara percuma di:  
   https://adoptium.net/temurin/releases/?version=21
2. Pilih sistem operasi anda (contoh: **Windows x64** → muat turun fail **`.msi` Installer**).
3. Buka fail `.msi` tersebut dan klik **Next**:
   - Pada paparan *Custom Setup*, pastikan pilihan **"Add to PATH"** dan **"Set JAVA_HOME variable"** diaktifkan (ikon pemacu keras, bukan tanda pangkah merah).
   - Klik **Install** sehingga selesai.
4. **Penting:** Jika anda sudah membuka PowerShell/CMD sebelum ini, **tutup dan buka semula** supaya komputer mengesan Java yang baru dipasang.

Untuk pastikan Java berjaya dipasang, buka **Command Prompt (CMD)** atau **PowerShell**, taip arahan ini dan tekan Enter:
```powershell
java -version
javac -version
```
Jika keluar nombor versi (contoh: `21.0.x`), anda sudah bersedia ke Langkah 2!

---

### Langkah 2: Muat Turun Projek Ini

**Cara A — Paling Mudah (Tanpa Git):**
1. Pergi ke halaman GitHub repo ini: https://github.com/bugsreader/CSC520
2. Pastikan anda berada pada branch yang betul (contoh: `main` atau `izzat`).
3. Klik butang hijau **`<> Code`** → pilih **`Download ZIP`**.
4. Pergi ke folder *Downloads*, klik kanan pada fail ZIP tersebut → pilih **`Extract All...`**.

**Cara B — Guna Git (Jika ada Git):**
```powershell
git clone https://github.com/bugsreader/CSC520.git
cd CSC520
```

---

### Langkah 3: Jalankan Sistem

#### Cara 1 — Klik Terus (Windows Sahaja)
1. Buka folder projek `CSC520` yang telah di-extract.
2. Cari dan **double-click** fail **`run.bat`**.
3. Sistem akan compile kod secara automatik dan terus membuka tetingkap **Hotel Booking System GUI**.

#### Cara 2 — Guna Terminal / PowerShell (Windows, Mac, Linux)
1. Buka **PowerShell** / **Command Prompt** / **Terminal** di dalam folder projek `CSC520`.  
   *(Tip Windows: Buka folder `CSC520` dalam File Explorer, klik pada bar alamat di atas, taip `cmd` atau `powershell`, dan tekan Enter.)*
2. Jalankan dua arahan ini satu per satu:
   ```powershell
   javac -d out src/hotel/*.java
   java -cp out hotel.HotelBookingGUI
   ```
   *(Jika folder `out` belum wujud pada terminal lama, jalankan `mkdir out` dahulu sebelum `javac`.)*

---

## Cara Guna Sistem (Panduan Demo)

Selepas tetingkap GUI terbuka, anda boleh cuba fungsi berikut:

1. **Tempahan Manual (`Book Room (Runnable + join)`):**
   - Taip nama tetamu di ruangan **Guest Name**, pilih nombor bilik (atau *Any Available*), kemudian klik **Book Room**.
   - Status bilik akan bertukar daripada hijau (`AVAILABLE`) kepada merah (`BOOKED`).
2. **Simulasi Serentak (`Run Concurrent Simulation (ExecutorService)`):**
   - Klik butang biru ini untuk melancarkan **6 tempahan serentak** menggunakan *thread pool* (`ExecutorService`).
   - Perhatikan di **Thread Activity Log**: walaupun dua tetamu cuba menempah bilik yang sama serentak (Room 101 & 201), kata kunci `synchronized` menghalang *double booking* (satu berjaya, satu lagi `BLOCKED`).
3. **Check-Out & Housekeeping Otomatik:**
   - Pilih mana-mana bilik `BOOKED` dalam jadual dan klik **Check-Out Selected Room**.
   - Status bilik akan bertukar kepada kuning (`CLEANING`), dan **Housekeeping-Thread** (`extends Thread`) akan mengemas bilik tersebut secara automatik kembali ke `AVAILABLE`.
4. **Henti / Mula Semula Housekeeping (`Stop / Start Housekeeping`):**
   - Klik butang ini untuk menguji `Thread.interrupt()` dan `Thread.start()` secara langsung.

---

## Masalah Lazim (Troubleshooting)

- **`'javac' is not recognized as an internal or external command`**  
  → Anda mungkin belum memasang **JDK** (atau hanya pasang JRE), atau belum tutup & buka semula terminal selepas memasang JDK. Ulang **Langkah 1**.
- **Tetingkap `run.bat` tertutup laju tanpa keluar apa-apa**  
  → Buka **CMD/PowerShell** di dalam folder projek dan jalankan `javac -d out src/hotel/*.java` secara manual untuk melihat mesej ralat penuh.

---

## Struktur Kelas Utama (Untuk Rujukan Pembentangan)
1. `src/hotel/Room.java` — Model data bilik (`AVAILABLE`, `BOOKED`, `CLEANING`).
2. `src/hotel/HotelManager.java` — Pengurus sumber terkongsi dengan `synchronized` bagi mengelakkan *race condition*.
3. `src/hotel/BookingTask.java` — `implements Runnable`, guna `Thread.currentThread()` & `Thread.sleep()`.
4. `src/hotel/HousekeepingThread.java` — `extends Thread`, guna `start()`, `run()`, `sleep()`, `interrupt()`, & `isInterrupted()`.
5. `src/hotel/BookingExecutorManager.java` — Pengurusan *thread pool* (`ExecutorService`) & `Thread.join()`.
6. `src/hotel/HotelBookingGUI.java` — Antaramuka grafik Java Swing (*main class*).

## Branch Workflow
- `izzat` — pembangunan & kemas kini kerja
- `main` — versi yang telah disemak
