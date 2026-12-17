@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
if exist "E:\java\bin\java.exe" set "JAVA=E:\java\bin\java.exe"
"%JAVA%" -cp "EmberDuel-3.3.1.jar" ConsoleApp
pause
