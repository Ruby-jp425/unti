@echo off
setlocal
cd /d "%~dp0"

set "VERSION=1.0.0"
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
  py -3 scripts\make_ico.py
  if errorlevel 1 exit /b 1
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
  --app-version %VERSION% ^
  --description "Unchi generator" ^
  --vendor "unti" ^
  --icon assets\icon.ico ^
  --java-options "-Dfile.encoding=UTF-8"

if errorlevel 1 (
  echo jpackage failed.
  exit /b 1
)

if not exist release-assets mkdir release-assets
if not exist release-assets\_payload mkdir release-assets\_payload
if exist release-assets\_payload\* del /f /q release-assets\_payload\* >nul 2>&1
if exist release-assets\payload.zip del /f /q release-assets\payload.zip
powershell -NoProfile -Command "Compress-Archive -Path 'dist\Unti\*' -DestinationPath 'release-assets\payload.zip' -Force"
if errorlevel 1 exit /b 1

set "CSC=C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
if not exist "%CSC%" (
  echo csc.exe not found
  exit /b 1
)

set "OUT_EXE=release-assets\Unti-%VERSION%-windows-x64.exe"
if exist "%OUT_EXE%" del /f /q "%OUT_EXE%"

echo Building single-file bootstrap exe...
"%CSC%" /nologo /target:winexe /optimize+ /platform:anycpu ^
  /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll /r:System.Windows.Forms.dll ^
  /resource:release-assets\payload.zip,payload.zip ^
  /out:"%OUT_EXE%" ^
  launcher\UntiBootstrap.cs
if errorlevel 1 (
  echo bootstrap compile failed
  exit /b 1
)

del /f /q release-assets\payload.zip >nul 2>&1

echo OK: dist\Unti\Unti.exe
echo OK: %OUT_EXE%
exit /b 0
