@echo off
setlocal EnableDelayedExpansion
title Setup Database MySQL - Rental Bormmm
cd /d "%~dp0"
echo ========================================================
echo    PENGATURAN DATABASE MYSQL (rental_bormmm)
echo ========================================================
echo.

set "DB_USER=root"
set "DB_PASSWORD="
set "DB_PORT="
set "DOCKER_DB_PORT=3308"
set "PMA_PORT=8080"
if exist ".env" (
    for /f "usebackq tokens=1,* delims==" %%A in (".env") do (
        set "K=%%~A"
        if not "!K!"=="" if not "!K:~0,1!"=="#" (
            if /i "!K!"=="DB_USER" set "DB_USER=%%~B"
            if /i "!K!"=="DB_PASSWORD" set "DB_PASSWORD=%%~B"
            if /i "!K!"=="DB_PORT" set "DB_PORT=%%~B"
            if /i "!K!"=="DOCKER_DB_PORT" set "DOCKER_DB_PORT=%%~B"
            if /i "!K!"=="PMA_PORT" set "PMA_PORT=%%~B"
        )
    )
)
if not defined DB_USER set "DB_USER=root"
if not defined DOCKER_DB_PORT set "DOCKER_DB_PORT=3308"
if not defined PMA_PORT set "PMA_PORT=8080"

set "LOCAL_DB_PORT="
if defined DB_PORT (
    set "PORT_LIST=!DB_PORT:|= !"
    set "PORT_LIST=!PORT_LIST:,= !"
    for %%P in (!PORT_LIST!) do (
        if not defined LOCAL_DB_PORT if not "%%~P"=="!DOCKER_DB_PORT!" if not "%%~P"=="3308" (
            set "LOCAL_DB_PORT=%%~P"
        )
    )
)
if not defined LOCAL_DB_PORT set "LOCAL_DB_PORT=3306"

set "AUTH_ARGS=-u %DB_USER%"
if not "%DB_PASSWORD%"=="" set "AUTH_ARGS=-u %DB_USER% -p%DB_PASSWORD%"

REM 1. Prioritaskan Docker container jika tersedia
where docker >nul 2>&1
if %errorlevel% equ 0 (
    docker ps --format "{{.Names}}" 2>nul | findstr /x "rental-bormmm-swing-db" >nul
    if !errorlevel! equ 0 (
        echo [INFO] Menemukan container Docker 'rental-bormmm-swing-db' yang sedang berjalan.
        echo Mengimpor ulang database.sql ke Docker MySQL...
        docker exec -i rental-bormmm-swing-db mysql %AUTH_ARGS% < database.sql
        if !errorlevel! equ 0 (
            echo.
            echo [BERHASIL] Database 'rental_bormmm' berhasil diimpor ke Docker MySQL!
            echo phpMyAdmin: http://localhost:%PMA_PORT%
            pause
            exit /b 0
        )
        echo [ERROR] Gagal mengimpor database ke container Docker.
        pause
        exit /b 1
    )
)

REM 2. Fallback: cari mysql.exe di Laragon, XAMPP, atau PATH
set "MYSQL_BIN="
for /d %%D in ("C:\laragon\bin\mysql\mysql-*") do (
    if exist "%%~fD\bin\mysql.exe" set "MYSQL_BIN=%%~fD\bin\mysql.exe"
)
if not defined MYSQL_BIN if exist "C:\xampp\mysql\bin\mysql.exe" set "MYSQL_BIN=C:\xampp\mysql\bin\mysql.exe"
if not defined MYSQL_BIN (
    for /f "delims=" %%P in ('where mysql 2^>nul') do (
        if not defined MYSQL_BIN set "MYSQL_BIN=%%~fP"
    )
)

if not defined MYSQL_BIN (
    echo [ERROR] Tidak menemukan container Docker aktif maupun mysql.exe ^(Laragon/XAMPP/PATH^)!
    echo Jalankan Docker: docker compose up -d
    pause
    exit /b 1
)

echo [INFO] Menggunakan MySQL client: "%MYSQL_BIN%" ^(port %LOCAL_DB_PORT%^)
"%MYSQL_BIN%" -P %LOCAL_DB_PORT% %AUTH_ARGS% -e "SHOW DATABASES;" >nul 2>&1
if %errorlevel% neq 0 (
    echo [GAGAL] Service MySQL lokal ^(port %LOCAL_DB_PORT%^) belum berjalan atau kredensial .env tidak cocok!
    echo Untuk Docker, jalankan: docker compose up -d
    pause
    exit /b 1
)

echo Mengimpor skema database dan data awal dari database.sql...
"%MYSQL_BIN%" -P %LOCAL_DB_PORT% %AUTH_ARGS% < database.sql
if %errorlevel% neq 0 (
    echo [ERROR] Terjadi kesalahan saat mengimpor database.
    pause
    exit /b 1
)

echo.
echo [BERHASIL] Database 'rental_bormmm' berhasil dibuat dan diimpor!
echo Anda sekarang dapat menjalankan aplikasi dengan 'run.bat'.
echo.
pause
