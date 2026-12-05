@echo off
setlocal
call "%~dp0..\env.cmd"
cd /d "%~dp0"
echo Building NairaKeeper debug APK...
call "%AJ_ROOT%tools\gradle-8.9\bin\gradle.bat" :app:assembleDebug --console=plain
if errorlevel 1 (
    echo.
    echo BUILD FAILED
    exit /b 1
)
echo.
echo BUILD OK
echo APK: %~dp0app\build\outputs\apk\debug\app-debug.apk
