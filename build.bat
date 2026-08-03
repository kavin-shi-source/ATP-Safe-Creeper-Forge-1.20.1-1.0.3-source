@echo off
setlocal
cd /d "%~dp0"
call release-check.bat
exit /b %errorlevel%
