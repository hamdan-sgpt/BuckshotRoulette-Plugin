@echo off
echo ============================================
echo   BuckshotRoulette Build Script
echo ============================================
echo.

REM Check for Java 21
if exist ".tools\jdk-21.0.2+13\bin\javac.exe" (
    set "JAVA_HOME=%CD%\.tools\jdk-21.0.2+13"
    set "PATH=%JAVA_HOME%\bin;%PATH%"
    echo [OK] Java 21 found
) else (
    echo [ERROR] Java 21 not found!
    echo Download from: https://adoptium.net/temurin21/
    exit /b 1
)

REM Check for Maven
if exist ".tools\apache-maven-3.9.6\bin\mvn.cmd" (
    set "MAVEN_HOME=%CD%\.tools\apache-maven-3.9.6"
    set "PATH=%MAVEN_HOME%\bin;%PATH%"
    echo [OK] Maven found
) else (
    echo [ERROR] Maven not found!
    echo Download from: https://maven.apache.org/download.cgi
    exit /b 1
)

echo.
echo Checking Paper API...

REM Create local Maven repo directory
mkdir "%USERPROFILE%\.m2\repository\io\papermc\paper\paper-api\1.21.11-R0.1-SNAPSHOT" 2>nul

REM Check if already downloaded
if exist "%USERPROFILE%\.m2\repository\io\papermc\paper\paper-api\1.21.11-R0.1-SNAPSHOT\paper-api-1.21.11-R0.1-SNAPSHOT.jar" (
    echo [OK] Paper API already cached
    goto :build
)

echo.
echo Downloading Paper API...
echo Please download manually if this fails:
echo https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.11-R0.1-SNAPSHOT/
echo.
echo Direct download URL:
echo https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.11-R0.1-SNAPSHOT/paper-api-1.21.11-R0.1-SNAPSHOT.jar
echo.

REM Try to download
curl -L -o "%USERPROFILE%\.m2\repository\io\papermc\paper\paper-api\1.21.11-R0.1-SNAPSHOT\paper-api-1.21.11-R0.1-SNAPSHOT.jar" "https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.11-R0.1-SNAPSHOT/paper-api-1.21.11-R0.1-SNAPSHOT.jar" --connect-timeout 30 --max-time 300

if %ERRORLEVEL% neq 0 (
    echo.
    echo [WARNING] Download failed. Please:
    echo 1. Open this URL in your browser:
    echo    https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.11-R0.1-SNAPSHOT/
    echo 2. Download paper-api-1.21.11-R0.1-SNAPSHOT.jar
    echo 3. Copy it to: %USERPROFILE%\.m2\repository\io\papermc\paper\paper-api\1.21.11-R0.1-SNAPSHOT\
    echo.
    echo If you can't download, I can provide the code for manual compilation.
)

:build
echo.
echo ============================================
echo   Building BuckshotRoulette...
echo ============================================

call "%MAVEN_HOME%\bin\mvn.cmd" clean package -DskipTests

if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] Build failed!
    echo.
) else (
    echo.
    echo ============================================
    echo   BUILD SUCCESS!
    echo ============================================
    echo.
    echo JAR file location:
    dir target\*.jar
    echo.
    echo Copy the JAR to your server's plugins folder!
)

pause