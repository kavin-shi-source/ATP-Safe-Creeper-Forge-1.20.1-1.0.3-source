@echo off
setlocal
cd /d "%~dp0"
py -3 tools\verify_source.py
if errorlevel 1 python tools\verify_source.py
if errorlevel 1 (
    echo Source integrity verification failed.
    exit /b 1
)
endlocal
