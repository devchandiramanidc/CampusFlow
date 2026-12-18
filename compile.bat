@echo off
setlocal enabledelayedexpansion
echo ========================================================
echo Compiling Campus Flow - Student Management System (Advanced Java)
echo ========================================================

if not exist bin mkdir bin

if exist sources.txt del sources.txt
for /r "src\main\java" %%f in (*.java) do (
    set "file=%%f"
    set "file=!file:\=/!"
    echo "!file!" >> sources.txt
)

javac -encoding UTF-8 -cp ".;lib\mysql-connector-j-8.4.0.jar" -d bin @sources.txt
if !ERRORLEVEL! NEQ 0 (
    echo [ERROR] Compilation failed!
    if exist sources.txt del sources.txt
    exit /b !ERRORLEVEL!
)

copy /Y src\main\resources\* bin\ > nul
if exist sources.txt del sources.txt
echo [SUCCESS] Compilation completed successfully into bin/ directory!
echo ========================================================
