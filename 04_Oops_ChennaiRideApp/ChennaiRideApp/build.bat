@echo off
setlocal
if exist out rmdir /s /q out
mkdir out

REM javac argument files treat backslashes as escape characters.
REM Generate quoted source paths with forward slashes so folders with spaces work.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-sources.ps1"
if errorlevel 1 exit /b 1

javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1

java -cp out com.ridehailing.app.Main
if errorlevel 1 exit /b 1

java -cp out com.ridehailing.check.SelfCheck
if errorlevel 1 exit /b 1

endlocal
