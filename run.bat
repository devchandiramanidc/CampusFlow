@echo off
setlocal
echo ========================================================
echo Running Campus Flow - Student Management System
echo ========================================================

if not exist bin\com\sms\StudentManagementSystemApp.class (
    echo Building project first...
    call compile.bat
    if %ERRORLEVEL% NEQ 0 (
        echo [ERROR] Build failed, cannot run.
        pause
        exit /b 1
    )
)

java -cp "bin;lib\mysql-connector-j-8.4.0.jar;src\main\resources" com.sms.StudentManagementSystemApp %*
