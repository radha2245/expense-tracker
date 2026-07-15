@echo off
title Smart Expense Tracker - Build
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" -ProjectDir "%~dp0"
pause
