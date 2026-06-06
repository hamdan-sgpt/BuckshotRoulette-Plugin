@echo off
title Buckshot Roulette - Project Backup Tool
echo ============================================
echo   BuckshotRoulette Project Backup Tool
echo ============================================
echo.

REM Get timestamp in yyyyMMdd_HHmmss format using PowerShell
for /f "tokens=*" %%i in ('powershell -NoProfile -Command "Get-Date -Format 'yyyyMMdd_HHmmss'"') do set TIMESTAMP=%%i
for /f "tokens=*" %%i in ('powershell -NoProfile -Command "Get-Date -Format 'yyyy-MM-dd HH:mm:ss'"') do set FRIENDLY_TIME=%%i

echo [1/3] Checking Git Status...
if not exist ".git" (
    echo Git repository not found. Initializing git...
    git init
    git config --local user.name "Buckshot Developer"
    git config --local user.email "developer@buckshot.local"
    echo [OK] Git repository initialized.
) else (
    echo [OK] Git repository already exists.
)
echo.

echo [2/3] Creating Git Commit Backup...
git add .
git commit -m "Backup: %FRIENDLY_TIME%" >nul 2>&1
if %ERRORLEVEL% equ 0 (
    echo [OK] Git commit created successfully.
) else (
    echo [INFO] No changes detected since last git commit.
)
echo.

echo [3/3] Creating Compressed ZIP Archive...
if not exist "backups" mkdir "backups"

echo Compressing files to backups\backup_%TIMESTAMP%.zip...
powershell -NoProfile -Command "Get-ChildItem -Path . -Exclude 'target', '.tools', '.m2', '.vscode', '.claude', '.git', 'test_video', 'backups', '*.jar', '*.zip', '*.log', 'error_text' | Compress-Archive -DestinationPath 'backups\backup_%TIMESTAMP%.zip' -Force"

if %ERRORLEVEL% equ 0 (
    echo [OK] ZIP backup created successfully: backups\backup_%TIMESTAMP%.zip
) else (
    echo [ERROR] Failed to create ZIP backup!
)
echo.

echo ============================================
echo   BACKUP PROCESS COMPLETED!
echo ============================================
echo Time: %FRIENDLY_TIME%
echo.
pause
