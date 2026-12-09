@echo off
title Build Rental Bormmm GUI (MySQL Edition)
cd /d "%~dp0"
echo ========================================================
echo        MEMBANGUN RENTAL BORMMM JAVA SWING GUI
echo ========================================================
echo.

echo [1/4] Membersihkan folder build lama...
if exist bin rd /s /q bin
mkdir bin

echo [2/4] Mengekstrak library MySQL Connector ke bin...
if exist lib\mysql-connector-j.jar (
    cd bin
    jar xf "..\lib\mysql-connector-j.jar"
    if exist "META-INF\INDEX.LIST" del "META-INF\INDEX.LIST"
    cd ..
)

echo [3/4] Mengompilasi kode sumber Java (UTF-8)...
javac -encoding UTF-8 -cp "lib\mysql-connector-j.jar" -d bin -sourcepath src src\rental\Main.java src\rental\config\*.java src\rental\model\*.java src\rental\service\*.java src\rental\gui\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Kompilasi gagal!
    if /i not "%~1"=="--nopause" pause
    exit /b %errorlevel%
)

echo [4/4] Mengemas executable RentalBormmm.jar...
jar cfe RentalBormmm.jar rental.Main -C bin .
echo.
echo ========================================================
echo [SUKSES] Build berhasil!
echo File RentalBormmm.jar siap dijalankan.
echo Jalankan 'run.bat' untuk membuka aplikasi.
echo ========================================================
echo.
if /i not "%~1"=="--nopause" pause
