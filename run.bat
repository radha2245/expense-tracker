@echo off
title Smart Expense Tracker

set JAVA_EXE=C:\Users\RADHA\Downloads\jdk-26_windows-x64_bin\jdk-26\bin\java.exe
set OUT_DIR=%~dp0out
set LIB_DIR=%~dp0lib
set SQLITE_JAR=sqlite-jdbc-3.41.2.2.jar

:: Auto-build if not compiled yet
if not exist "%OUT_DIR%\com\expense\main\Main.class" (
    echo  Not built yet – running build first...
    powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" -ProjectDir "%~dp0"
    if %ERRORLEVEL% NEQ 0 ( pause & exit /b 1 )
)

:: Launch the application
"%JAVA_EXE%" -cp "%OUT_DIR%;%LIB_DIR%\%SQLITE_JAR%" com.expense.main.Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application exited with an error. Check the console output above.
    pause
)
