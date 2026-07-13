@echo off
setlocal
cd /d "%~dp0"
if not exist backend\out mkdir backend\out
echo [1/2] Compiling Java...
javac -encoding UTF-8 -d backend\out backend\src\com\nusafuel\spbu\Main.java
if errorlevel 1 (
  echo Compilation failed. Install Java JDK 17 or newer.
  pause
  exit /b 1
)
echo [2/2] Starting http://localhost:8080
start "" http://localhost:8080
java -cp backend\out com.nusafuel.spbu.Main
pause
