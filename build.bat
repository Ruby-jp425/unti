@echo off
setlocal
cd /d "%~dp0"

REM Prefer JAVA_HOME, then common Oracle JDK path, then PATH.
set "JDK_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
if not defined JDK_BIN if exist "C:\Program Files\Java\jdk-25.0.2\bin\javac.exe" set "JDK_BIN=C:\Program Files\Java\jdk-25.0.2\bin"
if not defined JDK_BIN (
  where javac >nul 2>&1
  if errorlevel 1 (
    echo javac not found. Install a JDK and set JAVA_HOME.
    exit /b 1
  )
)

if defined JDK_BIN (
  set "JAVAC=%JDK_BIN%\javac.exe"
  set "JAR=%JDK_BIN%\jar.exe"
) else (
  set "JAVAC=javac"
  set "JAR=jar"
)

if not exist out mkdir out
echo Compiling with "%JAVAC%" ...
"%JAVAC%" -encoding UTF-8 -d out src\com\unti\generator\*.java
if errorlevel 1 (
  echo compile failed.
  exit /b 1
)

echo Creating unti.jar ...
"%JAR%" cfe unti.jar com.unti.generator.Main -C out .
if errorlevel 1 (
  echo jar failed. Is jar.exe on PATH / JAVA_HOME set?
  exit /b 1
)
if defined JDK_BIN (
  set "JAVA_RUN=%JDK_BIN%\java.exe"
) else (
  set "JAVA_RUN=java"
)
if not exist assets mkdir assets
"%JAVA_RUN%" -cp unti.jar com.unti.generator.IconExport assets\icon.png >nul 2>&1

echo OK: unti.jar
echo Run: run.bat   or   java -jar unti.jar
exit /b 0

