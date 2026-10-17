@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

:: 1. Detect Java
set "JAVA_CMD=java"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    )
)

:: 2. Find Client jar
set "JAR_PATH=%~dp0Client.jar"
if not exist "%JAR_PATH%" (
    if exist "%~dp0out\artifacts\AugustusX_jar\Client.jar" (
        set "JAR_PATH=%~dp0out\artifacts\AugustusX_jar\Client.jar"
    )
)

if not exist "%JAR_PATH%" (
    echo [-] Error: Client.jar not found! Please run build.bat first or build via IntelliJ IDEA.
    pause
    exit /b 1
)

:: 3. Setup natives path
set "NATIVES_PATH=%~dp0natives-windows;%~dp0out\artifacts\AugustusX_jar\natives-windows;%~dp0src;%~dp0lib"

echo [+] Starting Augustus X Client...
"%JAVA_CMD%" ^
    -Xmx4g ^
    "-Djava.library.path=%NATIVES_PATH%" ^
    -noverify ^
    -XX:+UnlockExperimentalVMOptions ^
    -XX:+UseG1GC ^
    -XX:G1NewSizePercent=20 ^
    -XX:G1ReservePercent=20 ^
    -XX:MaxGCPauseMillis=50 ^
    -XX:G1HeapRegionSize=32m ^
    -XX:-UseAdaptiveSizePolicy ^
    -XX:-OmitStackTraceInFastThrow ^
    -XX:-DontCompileHugeMethods ^
    -Dfml.ignoreInvalidMinecraftCertificates=true ^
    -Dfml.ignorePatchDiscrepancies=true ^
    -jar "%JAR_PATH%" %*

if %errorlevel% neq 0 (
    echo.
    echo Game exited with error code %errorlevel%.
    pause
)
