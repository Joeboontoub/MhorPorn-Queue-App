@echo off
rem Let the phone (connected by USB) reach the MhorPorn server on this computer at http://localhost:8080
rem Run again after re-plugging the cable or restarting Android Studio.
"D:\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
"D:\Android\Sdk\platform-tools\adb.exe" reverse --list
pause
