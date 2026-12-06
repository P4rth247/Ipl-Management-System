@echo off
setlocal
set "ROOT=%~dp0"
set "BIN=%ROOT%out"
set "JAVAC_CMD=javac"
set "JAVA_CMD=java"

if exist "C:\Users\6103p\Downloads\jdk-27_windows-x64_bin\jdk-27.0.1.0.3\bin\javac.exe" (
    set "JAVAC_CMD=C:\Users\6103p\Downloads\jdk-27_windows-x64_bin\jdk-27.0.1.0.3\bin\javac.exe"
    set "JAVA_CMD=C:\Users\6103p\Downloads\jdk-27_windows-x64_bin\jdk-27.0.1.0.3\bin\java.exe"
)

if not exist "%BIN%" mkdir "%BIN%"
echo Compiling IPL Management System...
dir /s /b "%ROOT%src\*.java" > "%ROOT%sources.txt"
"%JAVAC_CMD%" -encoding UTF-8 -d "%BIN%" @"%ROOT%sources.txt"
if errorlevel 1 (
    del "%ROOT%sources.txt" 2>nul
    echo Compilation failed. Ensure JDK is installed or on PATH.
    exit /b 1
)
del "%ROOT%sources.txt" 2>nul

cd /d "%ROOT%"
"%JAVA_CMD%" -cp "%BIN%" com.ipl.Main %*
