@echo off
setlocal
cd /d "%~dp0"

set "VERSION=1.0.0"
set "TAG=v%VERSION%"
set "ZIP=release-assets\Unti-%VERSION%-windows-x64.zip"
set "NOTES=RELEASE_NOTES_v1.0.0.md"

echo === 1) package exe ===
call package-exe.bat
if errorlevel 1 exit /b 1

echo === 2) zip ===
if not exist release-assets mkdir release-assets
if exist "%ZIP%" del /f /q "%ZIP%"
powershell -NoProfile -Command "Compress-Archive -Path 'dist\Unti' -DestinationPath '%ZIP%' -Force"
if not exist "%ZIP%" (
  echo zip failed
  exit /b 1
)
for %%A in ("%ZIP%") do echo ZIP=%%~fA size=%%~zA

echo === 3) git tag (local) ===
git rev-parse "%TAG%" >nul 2>&1
if errorlevel 1 (
  git tag -a "%TAG%" -m "Release %TAG%"
  echo tagged %TAG%
) else (
  echo tag %TAG% already exists
)

echo.
echo === next: after remote exists ===
echo   git push -u origin master
echo   git push origin %TAG%
echo   gh release create %TAG% --title "Unti %TAG%" --notes-file %NOTES% "%ZIP%"
echo.
echo Or run: publish-release.bat   (needs origin + gh auth)
exit /b 0
