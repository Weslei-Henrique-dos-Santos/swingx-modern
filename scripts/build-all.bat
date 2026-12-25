@echo off
setlocal

set "SCRIPT_DIR=%~dp0"

echo ============================================================
echo  SwingX Modern - Complete Build and Local Maven Install
echo ============================================================

call "%SCRIPT_DIR%build-windows.bat" install %*
if errorlevel 1 (
    echo [ERROR] Complete build failed.
    exit /b 1
)

echo [INFO] All SwingX Modern modules installed into local Maven repository ^(%%USERPROFILE%%\.m2\repository^).
exit /b 0
