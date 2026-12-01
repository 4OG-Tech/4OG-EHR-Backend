@echo off
REM Double-click or run from cmd. Starts the backend on http://localhost:8080
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run.ps1" %*
