@echo off
call "%~dp0..\env.cmd"
adb exec-out screencap -p > "%~dp0screenshot.png"
if errorlevel 1 (
    echo Screenshot failed. Check the phone connection.
) else (
    echo Saved screenshot.png
)
pause
