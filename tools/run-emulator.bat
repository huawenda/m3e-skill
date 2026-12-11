@echo off
rem Start the m3e-resizable AVD without opening Android Studio.
setlocal
set "SDK=%LOCALAPPDATA%\Android\Sdk"
set "AVD=m3e-resizable"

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
