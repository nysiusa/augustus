@echo off
setlocal enabledelayedexpansion

echo ==============================================
echo     Augustus X Client Builder (Windows)
echo ==============================================

:: Change to script directory
cd /d "%~dp0"

:: 1. Detect Java Compiler
set "JAVAC_CMD="
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" (
        set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
        set "JAR_CMD=%JAVA_HOME%\bin\jar.exe"
    )
)

if "%JAVAC_CMD%"=="" (
    where javac >nul 2>nul
    if %errorlevel% equ 0 (
        set "JAVAC_CMD=javac"
        set "JAR_CMD=jar"
    )
)

if "%JAVAC_CMD%"=="" (
    echo [-] Error: javac not found! Please install Java 8 JDK and set JAVA_HOME.
    pause
    exit /b 1
)

echo [+] Using compiler: %JAVAC_CMD%

:: 2. Setup folders
set "BUILD_DIR=%~dp0build"
set "CLASSES_DIR=%BUILD_DIR%\classes"
set "EXTRACT_DIR=%BUILD_DIR%\extracted_libs"
set "OUTPUT_DIR=%~dp0out\artifacts\AugustusX_jar"
set "TARGET_JAR=%OUTPUT_DIR%\Client.jar"

if exist "%CLASSES_DIR%" rd /s /q "%CLASSES_DIR%"
if exist "%EXTRACT_DIR%" rd /s /q "%EXTRACT_DIR%"
if not exist "%CLASSES_DIR%" mkdir "%CLASSES_DIR%"
if not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"
if not exist "%EXTRACT_DIR%" mkdir "%EXTRACT_DIR%"

:: 3. Collect Java sources
echo [+] Scanning Java sources...
dir /s /b src\*.java > "%BUILD_DIR%\sources.txt"

:: 4. Compile sources
echo [+] Compiling Java sources...
"%JAVAC_CMD%" -encoding UTF-8 -cp "lib/*;src" -d "%CLASSES_DIR%" @"%BUILD_DIR%\sources.txt"
if %errorlevel% neq 0 (
    echo [-] Compilation failed!
    pause
    exit /b %errorlevel%
)

:: 5. Copy resources
echo [+] Copying assets and resources...
xcopy /s /e /y /q src\*.* "%CLASSES_DIR%\" >nul
:: Remove java source files from classes dir
del /s /q "%CLASSES_DIR%\*.java" >nul 2>nul

:: 6. Extract dependencies
echo [+] Extracting dependencies from lib...
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$libDir = 'lib'; $extDir = 'build/extracted_libs';" ^
    "Get-ChildItem -Path $libDir -Include *.jar,*.zip | ForEach-Object {" ^
    "    Write-Host ('Extracting ' + $_.Name);" ^
    "    tar -xf $_.FullName -C $extDir 2>$null;" ^
    "};" ^
    "Remove-Item -Recurse -Force (Join-Path $extDir 'META-INF/*.SF') -ErrorAction SilentlyContinue;" ^
    "Remove-Item -Recurse -Force (Join-Path $extDir 'META-INF/*.DSA') -ErrorAction SilentlyContinue;" ^
    "Remove-Item -Recurse -Force (Join-Path $extDir 'META-INF/*.RSA') -ErrorAction SilentlyContinue;"

:: Merge classes into extracted dir
xcopy /s /e /y /q "%CLASSES_DIR%\*" "%EXTRACT_DIR%\" >nul

:: 7. Package JAR
echo [+] Packaging final JAR: %TARGET_JAR%...
cd /d "%EXTRACT_DIR%"
"%JAR_CMD%" cfm "%TARGET_JAR%" "%~dp0src\META-INF\MANIFEST.MF" .
cd /d "%~dp0"

:: 8. Clean temporary files
rd /s /q "%EXTRACT_DIR%" 2>nul

:: 9. Copy Windows natives and run.bat
if not exist "%OUTPUT_DIR%\natives-windows" mkdir "%OUTPUT_DIR%\natives-windows"
copy /y src\*.dll "%OUTPUT_DIR%\natives-windows\" >nul 2>nul
copy /y run.bat "%OUTPUT_DIR%\run.bat" >nul 2>nul

echo.
echo [✓] Build completed successfully!
echo [✓] Output JAR: %TARGET_JAR%
echo [✓] To run client, launch run.bat
echo.
pause
