@echo off
setlocal
cd /d "%~dp0"

echo [1/3] Verifying source invariants...
call verify_source.bat
if errorlevel 1 exit /b 1

echo.
echo [2/3] Running real Gradle, Forge API, Access Transformer, JUnit and JAR gates...
call gradlew.bat clean check build --no-daemon
if errorlevel 1 (
    echo.
    echo Release verification failed. Do not deploy any generated JAR.
    exit /b 1
)

echo.
echo [3/3] Release artifact prepared.
set "RELEASE_JAR=build\release\atp_safe_creeper-1.20.1-1.0.3.jar"
if not exist "%RELEASE_JAR%" (
    echo Expected verified JAR is missing: %RELEASE_JAR%
    exit /b 1
)
if not exist "%RELEASE_JAR%.sha256" (
    echo Expected checksum is missing: %RELEASE_JAR%.sha256
    exit /b 1
)

echo Verified JAR: %RELEASE_JAR%
echo Checksum: %RELEASE_JAR%.sha256
endlocal
