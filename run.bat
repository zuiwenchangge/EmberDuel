@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
if exist "E:\java\bin\java.exe" set "JAVA=E:\java\bin\java.exe"
"%JAVA%" -jar "EmberDuel-3.3.1.jar"
if errorlevel 1 (
  echo Please install JDK 17 or newer.
  pause
)
