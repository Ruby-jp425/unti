@echo off
setlocal
cd /d "%~dp0"

set "JDK_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jpackage.exe" set "JDK_BIN=%JAVA_HOME%\bin"
if not defined JDK_BIN if exist "C:\Program Files\Java\jdk-25.0.2\bin\jpackage.exe" set "JDK_BIN=C:\Program Files\Java\jdk-25.0.2\bin"
if not defined JDK_BIN (
  where jpackage >nul 2>&1
  if errorlevel 1 (
    echo jpackage not found. Use a full JDK.
    exit /b 1
  )
)

if defined JDK_BIN (
  set "JPACKAGE=%JDK_BIN%\jpackage.exe"
  set "JAVA=%JDK_BIN%\java.exe"
) else (
  set "JPACKAGE=jpackage"
  set "JAVA=java"
)

call build.bat
if errorlevel 1 exit /b 1

if not exist assets mkdir assets
"%JAVA%" -cp unti.jar com.unti.generator.IconExport assets\icon.png
if errorlevel 1 exit /b 1

if not exist assets\icon.ico (
  echo icon.ico missing. Generating from icon.png ...
  py -3 scripts\make_ico.py
  if errorlevel 1 (
    echo failed to create assets\icon.ico
    exit /b 1
  )
)

if exist dist rmdir /s /q dist
mkdir dist\jpackage-input
copy /Y unti.jar dist\jpackage-input\unti.jar >nul

echo Running jpackage...
"%JPACKAGE%" --type app-image ^
  --name Unti ^
  --input dist\jpackage-input ^
  --main-jar unti.jar ^
  --main-class com.unti.generator.Main ^
  --dest dist ^
  --app-version 1.0.0 ^
  --description "Unchi generator" ^
  --vendor "unti" ^
  --icon assets\icon.ico ^
  --java-options "-Dfile.encoding=UTF-8"

if errorlevel 1 (
  echo jpackage failed.
  exit /b 1
)

if not exist release-assets mkdir release-assets
if exist release-assets\Unti-1.0.0-windows-x64.zip del /f /q release-assets\Unti-1.0.0-windows-x64.zip
powershell -NoProfile -Command "Compress-Archive -Path 'dist\Unti' -DestinationPath 'release-assets\Unti-1.0.0-windows-x64.zip' -Force"
if errorlevel 1 (
  echo zip failed
  exit /b 1
)

echo OK: dist\Unti\Unti.exe
echo OK: release-assets\Unti-1.0.0-windows-x64.zip
exit /b 0
