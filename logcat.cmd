@echo off
call "%~dp0..\env.cmd"
adb logcat -d > "%~dp0logcat.txt" 2>&1
echo Log saved to logcat.txt
pause
