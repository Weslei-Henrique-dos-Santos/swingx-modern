@echo off
setlocal enabledelayedexpansion

set "SCRIPT_DIR=%~dp0"
for %%I in ("%SCRIPT_DIR%..") do set "PROJECT_ROOT=%%~fI"
pushd "%PROJECT_ROOT%"

echo ============================================================
echo  SwingX Modern - Windows Build
echo  Project root: %PROJECT_ROOT%
echo ============================================================

REM 1. Check JAVA_HOME and Java availability
set "JAVA_CMD="
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    ) else (
        echo [WARN] JAVA_HOME is set to "%JAVA_HOME%" but java.exe was not found there.
    )
)

if not defined JAVA_CMD (
    where java >nul 2>&1
    if errorlevel 1 (
        echo [ERROR] Java was not found. Install JDK 17, 21, or 26 and set JAVA_HOME or PATH.
        popd
        exit /b 1
    )
    set "JAVA_CMD=java"
)

echo [INFO] Using Java: %JAVA_CMD%
"%JAVA_CMD%" -version
if errorlevel 1 (
    echo [ERROR] Failed to execute Java.
    popd
    exit /b 1
)

REM Parse major JDK version
set "JAVA_MAJOR="
for /f "tokens=3" %%v in ('"%JAVA_CMD%" -version 2^>^&1 ^| findstr /i "version"') do (
    set "RAW_VER=%%~v"
    for /f "tokens=1,2 delims=." %%a in ("!RAW_VER!") do (
        if "%%a"=="1" (
            set "JAVA_MAJOR=%%b"
        ) else (
            set "JAVA_MAJOR=%%a"
        )
    )
)

if not defined JAVA_MAJOR (
    echo [WARN] Could not parse JDK major version; continuing to Maven Enforcer check.
) else (
    if !JAVA_MAJOR! LSS 17 (
        echo [ERROR] JDK 17 or higher is required ^(detected: !JAVA_MAJOR!^).
        popd
        exit /b 1
    )
    echo [INFO] Verified JDK major version: !JAVA_MAJOR! ^(target bytecode release: 17^)
)

REM 2. Check Maven Wrapper
if not exist "%PROJECT_ROOT%\mvnw.cmd" (
    echo [ERROR] Maven Wrapper ^(mvnw.cmd^) not found in %PROJECT_ROOT%.
    popd
    exit /b 1
)

REM 3. Execute clean, compile, test, package
echo [INFO] Running: mvnw.cmd clean package %*
call "%PROJECT_ROOT%\mvnw.cmd" clean package %*
if errorlevel 1 (
    echo [ERROR] Maven build failed.
    popd
    exit /b 1
)

REM 4. Organize dist\ directory
set "DIST_DIR=%PROJECT_ROOT%\dist"
if exist "%DIST_DIR%\jars" rmdir /s /q "%DIST_DIR%\jars"
if exist "%DIST_DIR%\sources" rmdir /s /q "%DIST_DIR%\sources"
if exist "%DIST_DIR%\javadoc" rmdir /s /q "%DIST_DIR%\javadoc"
if exist "%DIST_DIR%\examples" rmdir /s /q "%DIST_DIR%\examples"
if exist "%DIST_DIR%\documentation" rmdir /s /q "%DIST_DIR%\documentation"

mkdir "%DIST_DIR%\jars"
mkdir "%DIST_DIR%\sources"
mkdir "%DIST_DIR%\javadoc"
mkdir "%DIST_DIR%\examples"
mkdir "%DIST_DIR%\documentation"

for %%M in (swingx-common swingx-autocomplete swingx-action swingx-painters swingx-graphics swingx-plaf swingx-core swingx-traversal swingx-beaninfo swingx-flatlaf swingx-all swingx-mavensupport swingx-testsupport) do (
    if exist "%PROJECT_ROOT%\%%M\target" (
        for %%F in ("%PROJECT_ROOT%\%%M\target\*.jar") do (
            set "FNAME=%%~nxF"
            echo !FNAME! | findstr /b /i "original-" >nul
            if errorlevel 1 (
                echo !FNAME! | findstr /e /i "-sources.jar" >nul
                if not errorlevel 1 (
                    copy /y "%%F" "%DIST_DIR%\sources\" >nul
                ) else (
                    echo !FNAME! | findstr /e /i "-javadoc.jar" >nul
                    if not errorlevel 1 (
                        copy /y "%%F" "%DIST_DIR%\javadoc\" >nul
                    ) else (
                        echo !FNAME! | findstr /e /i "-tests.jar" >nul
                        if errorlevel 1 (
                            copy /y "%%F" "%DIST_DIR%\jars\" >nul
                        )
                    )
                )
            )
        )
    )
)

for %%M in (swingx-demos\swingx-demos-swingxset swingx-demos\swingx-demos-content swingx-demos\swingx-demos-run) do (
    if exist "%PROJECT_ROOT%\%%M\target" (
        for %%F in ("%PROJECT_ROOT%\%%M\target\*.jar") do (
            set "FNAME=%%~nxF"
            echo !FNAME! | findstr /e /i "-sources.jar" >nul
            if not errorlevel 1 (
                copy /y "%%F" "%DIST_DIR%\sources\" >nul
            ) else (
                echo !FNAME! | findstr /e /i "-javadoc.jar" >nul
                if not errorlevel 1 (
                    copy /y "%%F" "%DIST_DIR%\javadoc\" >nul
                ) else (
                    copy /y "%%F" "%DIST_DIR%\examples\" >nul
                )
            )
        )
    )
)

for %%D in (README.md README-PT-BR.md BUILD.md BUILD-WINDOWS.md BUILD-LINUX.md NETBEANS.md ECLIPSE.md FLATLAF.md PALETTE-NETBEANS.md MIGRATION.md CHANGELOG.md COPYING) do (
    if exist "%PROJECT_ROOT%\%%D" copy /y "%PROJECT_ROOT%\%%D" "%DIST_DIR%\documentation\" >nul
)

echo.
echo ============================================================
echo  BUILD SUCCESSFUL!
echo  Artifacts organized in: %DIST_DIR%
echo ============================================================
popd
exit /b 0
