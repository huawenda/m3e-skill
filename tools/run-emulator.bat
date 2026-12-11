@echo off
rem Start an AVD without opening Android Studio.
rem Usage: run-emulator.bat [avd-name]   default: m3e-phone
setlocal
set "SDK=%LOCALAPPDATA%\Android\Sdk"
if "%~1"=="" (set "AVD=m3e-phone") else (set "AVD=%~1")

if not exist "%SDK%\emulator\emulator.exe" (
  echo Emulator not found: %SDK%\emulator\emulator.exe
  pause
  exit /b 1
)

"%SDK%\emulator\emulator.exe" -list-avds | findstr /x /c:"%AVD%" >nul
if errorlevel 1 (
  echo AVD not found: %AVD%
  echo Create it in Android Studio Device Manager, or run: emulator -list-avds
  pause
  exit /b 1
)

start "" "%SDK%\emulator\emulator.exe" -avd "%AVD%" -no-snapshot -no-boot-anim
