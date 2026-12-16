@echo off
cd /d "%~dp0"
call gradlew.bat :app:assembleDebug --no-daemon
echo.
echo APK 位置: %~dp0app\build\outputs\apk\debug\app-debug.apk
pause
