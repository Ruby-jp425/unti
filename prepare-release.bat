@echo off
setlocal
cd /d "%~dp0"
set "VERSION=1.0.0"
set "TAG=v%VERSION%"

call package-exe.bat
if errorlevel 1 exit /b 1

git rev-parse "%TAG%" >nul 2>&1
if errorlevel 1 (
  git tag -a "%TAG%" -m "Release %TAG%"
  echo tagged %TAG%
) else (
  echo tag %TAG% already exists
)

echo Next: publish-release.bat  (after origin is set)
exit /b 0
