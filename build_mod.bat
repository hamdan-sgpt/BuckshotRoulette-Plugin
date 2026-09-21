@echo off
title Buckshot Roulette Mod - Manager
echo ============================================
echo   Buckshot Roulette Mod (Forge 1.20.1)
echo ============================================
echo.

set "ROOT_DIR=%~dp0"

REM Check for Java 17/21
if exist "%ROOT_DIR%.tools\jdk-21.0.2+13\bin\javac.exe" (
    set "JAVA_HOME=%ROOT_DIR%.tools\jdk-21.0.2+13"
    set "PATH=%JAVA_HOME%\bin;%PATH%"
    echo [OK] Using Java from .tools\jdk-21.0.2+13
) else (
    echo [INFO] Using system default Java
)

echo.
echo Select an option:
echo [1] Build Mod JAR (gradle build)
echo [2] Run Client 1 (Corazon - gradle runClient)
echo [3] Run Client 2 (Player2 - gradle runClient2)
echo [4] Run Client 3 (Player3 - gradle runClient3)
echo [5] Launch ALL 3 Clients (Multiplayer Testing)
echo [6] Generate VSCode / IDE Runs
echo.
set /p choice="Enter option (1-6): "

if "%choice%"=="1" (
    echo.
    echo Building Buckshot Roulette Mod JAR...
    cd /d "%ROOT_DIR%mod"
    call gradlew.bat build --stacktrace
    if %ERRORLEVEL% equ 0 (
        echo.
        echo ============================================
        echo   BUILD SUCCESS!
        echo ============================================
        echo Mod JAR is located in mod\build\libs\
        dir build\libs\*.jar
        if exist "%USERPROFILE%\AppData\Roaming\ModrinthApp\profiles\testing\mods" (
            copy /Y "build\libs\buckshot-1.0.0.jar" "%USERPROFILE%\AppData\Roaming\ModrinthApp\profiles\testing\mods\" >nul
            echo [OK] Auto-installed to Modrinth 'testing' profile mods folder!
        )
    ) else (
        echo [ERROR] Build failed!
    )
) else if "%choice%"=="2" (
    echo.
    echo Launching Client 1 (Corazon)...
    cd /d "%ROOT_DIR%mod"
    call gradlew.bat runClient --args="--username Corazon"
) else if "%choice%"=="3" (
    echo.
    echo Launching Client 2 (Player2)...
    cd /d "%ROOT_DIR%mod"
    call gradlew.bat runClient2 --args="--username Player2"
) else if "%choice%"=="4" (
    echo.
    echo Launching Client 3 (Player3)...
    cd /d "%ROOT_DIR%mod"
    call gradlew.bat runClient3 --args="--username Player3"
) else if "%choice%"=="5" (
    echo.
    echo Launching 3 Clients simultaneously...
    start "Client 1 - Corazon" cmd /k "call "%ROOT_DIR%run_client1.bat""
    ping 127.0.0.1 -n 8 >nul
    start "Client 2 - Player2" cmd /k "call "%ROOT_DIR%run_client2.bat""
    ping 127.0.0.1 -n 8 >nul
    start "Client 3 - Player3" cmd /k "call "%ROOT_DIR%run_client3.bat""
    echo.
    echo [OK] 3 client windows launched!
) else if "%choice%"=="6" (
    echo.
    echo Setting up IDE runs...
    cd /d "%ROOT_DIR%mod"
    call gradlew.bat genIntellijRuns
)

cd /d "%ROOT_DIR%"
pause
