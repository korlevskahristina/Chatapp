#!/usr/bin/env bash
# Runs inside the Android emulator job: installs the app + test, runs the tour, pulls the screenshots.
set -u
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e class com.example.chatapp.ScreenshotTour \
  com.example.chatapp.test/androidx.test.runner.AndroidJUnitRunner | tee instrument.log
mkdir -p screenshots
adb pull /sdcard/Android/data/com.example.chatapp/files/screenshots/. screenshots/ || true
adb logcat -d > screenshots/logcat.txt || true
ls screenshots
grep -q "^OK (" instrument.log
