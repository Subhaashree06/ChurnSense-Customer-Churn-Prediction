@echo off
title ChurnSense - Intelligent Customer Churn Prediction System
echo ======================================================================
echo  Starting ChurnSense: Intelligent Customer Churn Prediction System
echo ======================================================================
echo.

set JAVA_CMD=java
if exist "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe" (
    set "JAVA_CMD=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java.exe"
)

echo Using Java Runtime: %JAVA_CMD%
echo.
echo Application starting at: http://localhost:8085
echo.

:: Automatically open browser once server starts
start "" http://localhost:8085

"%JAVA_CMD%" -jar "%~dp0target\churnsense-app-1.0.0.jar"
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ======================================================================
    echo Application stopped or encountered an error. Press any key to exit.
    echo ======================================================================
    pause
)
