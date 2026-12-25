@echo off
call "%~dp0scripts\build-windows.bat" %*
exit /b %ERRORLEVEL%
