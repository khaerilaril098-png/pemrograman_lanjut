@echo off
title Setup Database XAMPP - Rental Bormmm
cd /d "%~dp0"
echo ========================================================
echo    PENGATURAN DATABASE XAMPP (rental_bormmm)
echo ========================================================
echo.
echo Pastikan Service MySQL di XAMPP Control Panel sudah START!
echo Sedang mencoba menyambungkan ke MySQL...
echo.

set MYSQL_BIN=C:\xampp\mysql\bin\mysql.exe

if not exist "%MYSQL_BIN%" (
    echo [ERROR] Tidak menemukan mysql.exe di C:\xampp\mysql\bin!
    echo Silakan import database.sql secara manual melalui phpMyAdmin di browser:
    echo http://localhost/phpmyadmin/
    pause
    exit /b 1
)

"%MYSQL_BIN%" -u root -e "SHOW DATABASES;" >nul 2>&1
if %errorlevel% neq 0 (
    echo [GAGAL] MySQL belum berjalan!
    echo Silakan buka XAMPP Control Panel dan klik tombol [Start] pada MySQL terlebih dahulu.
    echo.
    pause
    exit /b 1
)

echo Mengimpor skema database dan data awal dari database.sql...
"%MYSQL_BIN%" -u root < database.sql
if %errorlevel% neq 0 (
    echo [ERROR] Terjadi kesalahan saat mengimpor database.
    pause
    exit /b 1
)

echo.
echo [BERHASIL] Database 'rental_bormmm' berhasil dibuat dan diimpor ke XAMPP MySQL!
echo Anda sekarang dapat menjalankan aplikasi dengan 'run.bat'.
echo.
pause
