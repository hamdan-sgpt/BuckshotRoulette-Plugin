@echo off
title Minecraft Client 2 - Player2
echo ==========================================
echo   BUCKSHOT ROULETTE - CLIENT 2 (Player2)
echo ==========================================
echo.

set "ROOT_DIR=%~dp0"
if exist "%ROOT_DIR%.tools\jdk-21.0.2+13\bin\javac.exe" (
    set "JAVA_HOME=%ROOT_DIR%.tools\jdk-21.0.2+13"
    set "PATH=%JAVA_HOME%\bin;%PATH%"
    echo [OK] Using Java 21 from .tools
)

cd /d "%ROOT_DIR%mod"
call gradlew.bat runClient2 --args="--username Player2"
pause
