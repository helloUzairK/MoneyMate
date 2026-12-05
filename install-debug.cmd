@echo off
call "%~dp0..\env.cmd"
cd /d "%~dp0"
if not exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo APK not found. Run build-debug.cmd first.
    pause
    exit /b 1
)
echo Connected devices:
adb devices -l
echo.
echo Installing...
adb install -r "app\build\outputs\apk\debug\app-debug.apk"
if errorlevel 1 (
    echo INSTALL FAILED - check USB debugging and the phone prompt.
    pause
    exit /b 1
)
echo Launching...
adb shell am start -n com.moneymate.app/.MainActivity
echo.
echo Done. If the phone asks to allow USB debugging, tap Allow.
pause
