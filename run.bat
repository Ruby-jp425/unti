@echo off
setlocal
cd /d "%~dp0"
if not exist unti.jar (
  call build.bat
  if errorlevel 1 exit /b 1
)
set "JAVA_EXE=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if exist "C:\Program Files\Java\jdk-25.0.2\bin\java.exe" set "JAVA_EXE=C:\Program Files\Java\jdk-25.0.2\bin\java.exe"
"%JAVA_EXE%" -Dfile.encoding=UTF-8 -jar unti.jar
