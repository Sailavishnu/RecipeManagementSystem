@echo off
REM Batch script to run Recipe Management System

echo Starting Recipe Management System...
echo.

if not exist bin (
    echo Error: bin directory not found!
    echo Please run compile.bat first to compile the Java files.
    pause
    exit /b 1
)

cd /d %~dp0

echo Starting application...
java -cp bin main.RecipeApp

if %ERRORLEVEL% neq 0 (
    echo.
    echo Application exited with error code %ERRORLEVEL%
    pause
)
