@echo off
setlocal
cd /d "%~dp0"

set "VERSION=1.0.0"
set "TAG=v%VERSION%"
set "ZIP=release-assets\Unti-%VERSION%-windows-x64.zip"
set "NOTES=RELEASE_NOTES_v1.0.0.md"

where gh >nul 2>&1
if errorlevel 1 (
  echo gh CLI not found. Install GitHub CLI.
  exit /b 1
)

git remote get-url origin >nul 2>&1
if errorlevel 1 (
  echo origin remote not set. Create the repo first, then:
  echo   git remote add origin https://github.com/OWNER/unti.git
  exit /b 1
)

if not exist "%ZIP%" (
  echo missing %ZIP% — run prepare-release.bat first
  exit /b 1
)

git rev-parse "%TAG%" >nul 2>&1
if errorlevel 1 (
  git tag -a "%TAG%" -m "Release %TAG%"
)

echo Pushing branch and tag...
git push -u origin HEAD
if errorlevel 1 exit /b 1
git push origin "%TAG%"
if errorlevel 1 exit /b 1

echo Creating GitHub Release...
gh release create "%TAG%" --title "Unti %TAG%" --notes-file "%NOTES%" "%ZIP%"
if errorlevel 1 (
  echo gh release create failed. If release exists, try:
  echo   gh release upload %TAG% "%ZIP%" --clobber
  exit /b 1
)

echo OK: release published
exit /b 0
