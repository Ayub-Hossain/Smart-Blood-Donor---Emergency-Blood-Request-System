@echo off
setlocal EnableExtensions
REM ============================================================
REM  Smart Blood Donor & Emergency Blood Request System
REM  One-click Windows setup, build, and run script.
REM ============================================================

set "MAIN_CLASS=main.App"
set "SRC_DIR=src"
set "OUT_DIR=out"
set "LIB_DIR=lib"
set "DB_FILE=db.properties"
set "DB_NAME=blood_donor_system"
set "DB_URL=jdbc:mysql://localhost:3306/%DB_NAME%?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"

cd /d "%~dp0"

echo.
echo ============================================================
echo  Smart Blood Donor System - Setup, Build, Run
echo ============================================================
echo.

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java was not found.
    echo Install JDK 17 or newer, then run this file again.
    echo.
    pause
    exit /b 1
)

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac was not found.
    echo Install the Java JDK, not only the JRE, then run this file again.
    echo.
    pause
    exit /b 1
)

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

set "CONNECTOR="
for %%f in ("%LIB_DIR%\mysql-connector*.jar") do set "CONNECTOR=%%~f"

if "%CONNECTOR%"=="" (
    echo [ERROR] No MySQL connector JAR found in %LIB_DIR%\
    echo Place mysql-connector-j-x.x.x.jar inside the lib folder.
    echo.
    pause
    exit /b 1
)

if not exist "%CONNECTOR%" (
    echo [ERROR] No MySQL connector JAR found in %LIB_DIR%\
    echo Place mysql-connector-j-x.x.x.jar inside the lib folder.
    echo.
    pause
    exit /b 1
)

echo [OK] Java found.
echo [OK] MySQL connector found: %CONNECTOR%
echo.

call :load_db_config

if "%BLOOD_DB_USER%"=="" set "BLOOD_DB_USER=root"
if "%BLOOD_DB_URL%"=="" set "BLOOD_DB_URL=%DB_URL%"

if "%BLOOD_DB_PASSWORD%"=="your_mysql_password" set "BLOOD_DB_PASSWORD="

if "%BLOOD_DB_PASSWORD%"=="" (
    echo MySQL password is not configured yet.
    echo Type your MySQL password for user "%BLOOD_DB_USER%".
    echo If your MySQL account has no password, press Enter.
    set /p "BLOOD_DB_PASSWORD=Password: "
    call :write_db_config
) else (
    echo [OK] Database settings loaded from %DB_FILE%.
)

call :find_mysql
if not "%MYSQL_EXE%"=="" (
    echo.
    echo [DB] Checking MySQL connection and importing schema.sql...
    if "%BLOOD_DB_PASSWORD%"=="" (
        "%MYSQL_EXE%" -u "%BLOOD_DB_USER%" < "schema.sql"
    ) else (
        "%MYSQL_EXE%" -u "%BLOOD_DB_USER%" -p"%BLOOD_DB_PASSWORD%" < "schema.sql"
    )

    if errorlevel 1 (
        echo.
        echo [WARNING] Could not import schema.sql automatically.
        echo Open MySQL Workbench, connect as %BLOOD_DB_USER%, and run schema.sql once.
        echo Then run this file again.
        echo.
        pause
        exit /b 1
    ) else (
        echo [OK] Database schema is ready.
    )
) else (
    echo.
    echo [WARNING] mysql.exe was not found on PATH.
    echo If the app cannot connect, open MySQL Workbench and run schema.sql once.
)

echo.
echo [BUILD] Compiling Java sources...
echo.

javac -encoding UTF-8 ^
      -cp "%CONNECTOR%" ^
      -sourcepath "%SRC_DIR%" ^
      -d "%OUT_DIR%" ^
      "%SRC_DIR%\main\App.java" ^
      "%SRC_DIR%\database\DatabaseConnection.java" ^
      "%SRC_DIR%\model\User.java" ^
      "%SRC_DIR%\model\Donor.java" ^
      "%SRC_DIR%\model\BloodRequest.java" ^
      "%SRC_DIR%\dao\DAOException.java" ^
      "%SRC_DIR%\dao\UserDAO.java" ^
      "%SRC_DIR%\dao\DonorDAO.java" ^
      "%SRC_DIR%\dao\BloodRequestDAO.java" ^
      "%SRC_DIR%\service\ServiceException.java" ^
      "%SRC_DIR%\service\UserService.java" ^
      "%SRC_DIR%\service\DonorService.java" ^
      "%SRC_DIR%\service\BloodRequestService.java" ^
      "%SRC_DIR%\ui\UIConstants.java" ^
      "%SRC_DIR%\ui\LoginFrame.java" ^
      "%SRC_DIR%\ui\RegisterFrame.java" ^
      "%SRC_DIR%\ui\MainFrame.java" ^
      "%SRC_DIR%\ui\DashboardPanel.java" ^
      "%SRC_DIR%\ui\DonorManagementPanel.java" ^
      "%SRC_DIR%\ui\BloodRequestPanel.java" ^
      "%SRC_DIR%\ui\AdminUsersPanel.java"

if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. See errors above.
    echo.
    pause
    exit /b 1
)

echo.
echo [OK] Compilation successful.
echo [RUN] Launching Smart Blood Donor System...
echo.

java -cp "%OUT_DIR%;%CONNECTOR%" %MAIN_CLASS%

echo.
pause
exit /b 0

:load_db_config
if exist "%DB_FILE%" (
    for /f "usebackq tokens=1,* delims==" %%A in ("%DB_FILE%") do (
        if /i "%%A"=="BLOOD_DB_URL" set "BLOOD_DB_URL=%%B"
        if /i "%%A"=="BLOOD_DB_USER" set "BLOOD_DB_USER=%%B"
        if /i "%%A"=="BLOOD_DB_PASSWORD" set "BLOOD_DB_PASSWORD=%%B"
    )
)
exit /b 0

:write_db_config
powershell -NoProfile -ExecutionPolicy Bypass -Command "$path = Join-Path (Get-Location) $env:DB_FILE; $content = 'BLOOD_DB_URL=' + $env:BLOOD_DB_URL + [Environment]::NewLine + 'BLOOD_DB_USER=' + $env:BLOOD_DB_USER + [Environment]::NewLine + 'BLOOD_DB_PASSWORD=' + $env:BLOOD_DB_PASSWORD + [Environment]::NewLine; [IO.File]::WriteAllText($path, $content, [Text.Encoding]::ASCII)"
if errorlevel 1 (
    echo [ERROR] Could not save %DB_FILE%.
    exit /b 1
)
echo [OK] Saved database settings to %DB_FILE%.
exit /b 0

:find_mysql
set "MYSQL_EXE="
for %%M in (mysql.exe) do (
    if not "%%~$PATH:M"=="" set "MYSQL_EXE=%%~$PATH:M"
)
if not "%MYSQL_EXE%"=="" exit /b 0

if exist "%ProgramFiles%\MySQL\MySQL Server 8.0\bin\mysql.exe" (
    set "MYSQL_EXE=%ProgramFiles%\MySQL\MySQL Server 8.0\bin\mysql.exe"
    exit /b 0
)

if exist "%ProgramFiles(x86)%\MySQL\MySQL Server 8.0\bin\mysql.exe" (
    set "MYSQL_EXE=%ProgramFiles(x86)%\MySQL\MySQL Server 8.0\bin\mysql.exe"
    exit /b 0
)

exit /b 0
