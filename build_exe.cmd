@echo off
setlocal
title Kamandio EXE Builder
color 0A

set APP_NAME=Kamandio
set APP_VERSION=1.0.2
set MAIN_CLASS=com.kamandio.Main

echo ==========================================
echo      BUILDING %APP_NAME% EXE PACKAGE
echo ==========================================

if exist build rmdir /S /Q build
mkdir build\classes
mkdir build\meta
mkdir dist\input
mkdir dist\installer_%APP_VERSION%
mkdir dist\portable_%APP_VERSION%

echo.
echo [1/4] Compiling Java sources...
if exist build\meta\sources.txt del /Q build\meta\sources.txt
for /R com %%F in (*.java) do @echo %%F>> build\meta\sources.txt
javac -d build\classes @build\meta\sources.txt
if %errorlevel% neq 0 (
  color 0C
  echo [ERROR] Compilation failed.
  exit /b 1
)

echo.
echo [2/4] Creating application JAR...
jar --create --file dist\input\kamandio.jar -C build\classes .
if %errorlevel% neq 0 (
  color 0C
  echo [ERROR] JAR creation failed.
  exit /b 1
)

echo.
echo [3/4] Copying runtime content...
xcopy /E /I /Y th dist\input\th >nul
xcopy /E /I /Y kmdtitle dist\input\kmdtitle >nul
xcopy /E /I /Y imgsThemes dist\input\imgsThemes >nul
xcopy /E /I /Y imgs dist\input\imgs >nul
xcopy /E /I /Y info dist\input\info >nul
if exist aliases.kmd copy /Y aliases.kmd dist\input\aliases.kmd >nul
if exist user_preferences.json (
  copy /Y user_preferences.json dist\input\user_preferences.json >nul
) else (
  >dist\input\user_preferences.json echo {
  >>dist\input\user_preferences.json echo   "startupTheme": "",
  >>dist\input\user_preferences.json echo   "startupTitle": "",
  >>dist\input\user_preferences.json echo   "slideshowEnabled": false,
  >>dist\input\user_preferences.json echo   "slideshowMode": "theme",
  >>dist\input\user_preferences.json echo   "slideshowPath": "th",
  >>dist\input\user_preferences.json echo   "slideshowIntervalSeconds": 10,
  >>dist\input\user_preferences.json echo   "playEnabled": false,
  >>dist\input\user_preferences.json echo   "playMode": "music",
  >>dist\input\user_preferences.json echo   "playPath": "",
  >>dist\input\user_preferences.json echo   "playNonstop": false,
  >>dist\input\user_preferences.json echo   "playLoop": false
  >>dist\input\user_preferences.json echo }
)

set ICON_ICO=imgs\logo256px.ico

echo.
echo [4/4] Running jpackage...
if exist "%ICON_ICO%" (
  jpackage ^
    --type exe ^
    --name %APP_NAME% ^
    --app-version %APP_VERSION% ^
    --vendor "Kamandio" ^
    --icon "%ICON_ICO%" ^
    --win-shortcut ^
    --win-menu ^
    --win-menu-group "Kamandio" ^
    --java-options "-Djava.awt.headless=false" ^
    --add-modules java.base,java.desktop ^
    --dest dist\installer_%APP_VERSION% ^
    --input dist\input ^
    --main-jar kamandio.jar ^
    --main-class %MAIN_CLASS%
) else (
  jpackage ^
    --type exe ^
    --name %APP_NAME% ^
    --app-version %APP_VERSION% ^
    --vendor "Kamandio" ^
    --win-shortcut ^
    --win-menu ^
    --win-menu-group "Kamandio" ^
    --java-options "-Djava.awt.headless=false" ^
    --add-modules java.base,java.desktop ^
    --dest dist\installer_%APP_VERSION% ^
    --input dist\input ^
    --main-jar kamandio.jar ^
    --main-class %MAIN_CLASS%
)

if %errorlevel% neq 0 (
  color 0C
  echo [ERROR] jpackage failed.
  exit /b 1
)

echo.
echo [Optional] Building portable app-image...
jpackage ^
  --type app-image ^
  --name %APP_NAME%Portable ^
  --app-version %APP_VERSION% ^
  --vendor "Kamandio" ^
  --java-options "-Djava.awt.headless=false" ^
  --add-modules java.base,java.desktop ^
  --dest dist\portable_%APP_VERSION% ^
  --input dist\input ^
  --main-jar kamandio.jar ^
  --main-class %MAIN_CLASS%

if exist dist\portable_%APP_VERSION%\%APP_NAME%Portable (
  >dist\portable_%APP_VERSION%\Launch-Kamandio-Portable.cmd echo @echo off
  >>dist\portable_%APP_VERSION%\Launch-Kamandio-Portable.cmd echo cd /d "%%~dp0%APP_NAME%Portable"
  >>dist\portable_%APP_VERSION%\Launch-Kamandio-Portable.cmd echo .\%APP_NAME%Portable.exe
)

echo.
echo [OK] Build complete.
echo Installer output: dist\installer_%APP_VERSION%
echo Portable output: dist\portable_%APP_VERSION%
echo.
endlocal
