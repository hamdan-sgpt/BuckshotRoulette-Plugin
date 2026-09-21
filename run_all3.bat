@echo off
title Buckshot Roulette - Launch 3 Clients
echo ==========================================
echo   BUCKSHOT ROULETTE - Launch 3 Clients
echo ==========================================
echo.

set "ROOT_DIR=%~dp0"

echo [1/3] Menjalankan Client 1 (Corazon)...
start "Client 1 - Corazon" cmd /k "call "%ROOT_DIR%run_client1.bat""

echo.
echo Menunggu sebentar sebelum membuka Client 2...
ping 127.0.0.1 -n 6 >nul

echo.
echo [2/3] Menjalankan Client 2 (Player2)...
start "Client 2 - Player2" cmd /k "call "%ROOT_DIR%run_client2.bat""

echo.
echo Menunggu sebentar sebelum membuka Client 3...
ping 127.0.0.1 -n 6 >nul

echo.
echo [3/3] Menjalankan Client 3 (Player3)...
start "Client 3 - Player3" cmd /k "call "%ROOT_DIR%run_client3.bat""

echo.
echo ==========================================
echo   3 Client telah dibuka di terminal masing-masing!
echo ==========================================
pause
