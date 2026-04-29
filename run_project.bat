@echo off
echo Stopping existing background Server and Client processes...
wmic process where "commandline like '%%smartparking.ServerMain%%' and name='java.exe'" call terminate >nul 2>&1
wmic process where "commandline like '%%smartparking.ClientMain%%' and name='java.exe'" call terminate >nul 2>&1

echo.
echo Cleaning old class files...
del /S /Q src\*.class >nul 2>&1
javac --release 8 -sourcepath src -cp "mysql-connector-j.jar" src\smartparking\ClientMain.java src\smartparking\ServerMain.java
IF %ERRORLEVEL% NEQ 0 (
    echo Compilation failed! Ensure you have JDK installed.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo =========================================================
echo NOTE: Ensure your MySQL Database Server (like XAMPP) 
echo is running before proceeding. If you haven't yet, please 
echo import the 'database.sql' file into your MySQL Database.
echo =========================================================
echo.
pause

echo Starting Server...
start "Smart Parking Server" java -cp "src;mysql-connector-j.jar" smartparking.ServerMain
timeout /t 2 /nobreak >nul
echo Starting Client...
java -cp "src;mysql-connector-j.jar" smartparking.ClientMain
pause
