@echo off
REM Build and run without Maven (requires JDK 17+).
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\main\*.java > sources.txt
javac -d out @sources.txt
del sources.txt
xcopy /e /y /q src\main\resources\* out\ >nul
java -cp out com.university.registration.Main
