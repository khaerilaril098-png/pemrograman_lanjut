@echo off
title Rental Bormmm - Java Swing GUI
cd /d "%~dp0"
if exist "bin\rental\Main.class" (
    start javaw -Dfile.encoding=UTF-8 -cp "bin" rental.Main
) else if exist RentalBormmm.jar (
    start javaw -Dfile.encoding=UTF-8 -jar RentalBormmm.jar
) else (
    call build.bat --nopause
    if %errorlevel% equ 0 start javaw -Dfile.encoding=UTF-8 -cp "bin" rental.Main
)
