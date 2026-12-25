@echo off
call "%~dp0scripts\build-all.bat" %*
exit /b %ERRORLEVEL%
