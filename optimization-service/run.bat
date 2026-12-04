@echo off
setlocal
set "SERVICE_DIR=%~dp0"
cd /d "%SERVICE_DIR%"
if exist "%SERVICE_DIR%.venv\Lib\site-packages" (
    set "PYTHONPATH=%SERVICE_DIR%.venv\Lib\site-packages;%PYTHONPATH%"
)
echo Starting FinView HiGHS Optimization Service on http://127.0.0.1:8000...
if exist "%SERVICE_DIR%.venv\Scripts\python.exe" (
    "%SERVICE_DIR%.venv\Scripts\python.exe" -c "import uvicorn" >nul 2>nul
    if %ERRORLEVEL% equ 0 (
        "%SERVICE_DIR%.venv\Scripts\python.exe" -m uvicorn main:app --host 127.0.0.1 --port 8000
        goto :eof
    )
)
where py >nul 2>nul
if %ERRORLEVEL% equ 0 (
    py -3 -m uvicorn main:app --host 127.0.0.1 --port 8000
    goto :eof
)
python -m uvicorn main:app --host 127.0.0.1 --port 8000

