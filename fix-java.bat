@echo off
echo ============================================
echo GroupChat - Java Version Fix Script
echo ============================================
echo.

echo Current Java version:
java -version
echo.

echo Checking for installed JDKs...
echo.

REM Check common installation paths
set "JDK17_PATH="
if exist "C:\Program Files\Eclipse Adoptium\jdk-17*" (
    for /d %%i in ("C:\Program Files\Eclipse Adoptium\jdk-17*") do set "JDK17_PATH=%%i"
)
if exist "C:\Program Files\Java\jdk-17*" (
    for /d %%i in ("C:\Program Files\Java\jdk-17*") do set "JDK17_PATH=%%i"
)
if exist "C:\Program Files\OpenJDK\jdk-17*" (
    for /d %%i in ("C:\Program Files\OpenJDK\jdk-17*") do set "JDK17_PATH=%%i"
)

if defined JDK17_PATH (
    echo Found Java 17 at: %JDK17_PATH%
    echo.
    echo Adding to gradle.properties...
    echo org.gradle.java.home=%JDK17_PATH% >> gradle.properties
    echo.
    echo DONE! Java 17 configured in gradle.properties
    echo Now run: gradlew clean assembleDebug
) else (
    echo ERROR: Java 17 not found!
    echo.
    echo Please download and install Java 17 from:
    echo https://adoptium.net/temurin/releases/?version=17
    echo.
    echo After installation, run this script again.
)

echo.
pause
