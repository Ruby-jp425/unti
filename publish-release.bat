@echo off
setlocal
cd /d "%~dp0"

set "VERSION=1.0.0"
set "TAG=v%VERSION%"
set "EXE=release-assets\Unti-%VERSION%-windows-x64.exe"
set "NOTES=RELEASE_NOTES_v1.0.0.md"

where gh >nul 2>&1
if errorlevel 1 (
  echo gh CLI not found.
  exit /b 1
)

git remote get-url origin >nul 2>&1
if errorlevel 1 (
  echo origin not set
  exit /b 1
)

if not exist "%EXE%" (
  echo missing %EXE% — run package-exe.bat first
  exit /b 1
)

git rev-parse "%TAG%" >nul 2>&1
if errorlevel 1 (
  git tag -a "%TAG%" -m "Release %TAG%"
)

echo Pushing...
git push -u origin HEAD
if errorlevel 1 exit /b 1
git push origin "%TAG%"
if errorlevel 1 exit /b 1

echo Creating GitHub Release (exe only)...
gh release view "%TAG%" >nul 2>&1
if errorlevel 1 (
  gh release create "%TAG%" --title "Unti %TAG%" --notes-file "%NOTES%" "%EXE%"
) else (
  gh release upload "%TAG%" "%EXE%" --clobber
  gh release edit "%TAG%" --notes-file "%NOTES%"
)
if errorlevel 1 exit /b 1

echo OK
exit /b 0
