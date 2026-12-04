@echo off
setlocal
cd /d "%~dp0"
echo ========================================================
echo   Launching FINVIEW Financial Platform
echo ========================================================
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0start-finview.ps1"
if %ERRORLEVEL% neq 0 (
    echo.
    echo Platform stopped or encountered an error (Code: %ERRORLEVEL%).
    pause
)
