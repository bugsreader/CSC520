@echo off
echo ============================================
echo  CSC520 - Multithreaded Hotel Booking System
echo ============================================
echo.

where javac >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Java JDK belum dipasang atau belum ada dalam PATH.
    echo Sila rujuk README.md Langkah 1 untuk pasang Java JDK 21.
    pause
    exit /b 1
)

if not exist out mkdir out

echo [1/2] Compiling Java source files...
javac -d out src\hotel\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Compile gagal. Sila semak mesej ralat di atas.
    pause
    exit /b 1
)

echo [2/2] Launching Hotel Booking System GUI...
java -cp out hotel.HotelBookingGUI
pause
