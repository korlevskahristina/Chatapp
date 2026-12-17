# Chatapp

An Android group-chat app: sign up with email, create chatrooms, and chat in real time.
Built with Java and Firebase (Authentication + Cloud Firestore).

Originally written in 2019; brought back to life and modernised in 2026.

## Features

- **Accounts**: register, sign in, stay signed in, "Forgot password?" email
- **Chatrooms**: create rooms; the list shows each room's latest message and time, newest first
- **Chat**: real-time messages in chat bubbles (yours on the right), avatars, timestamps,
  send from the keyboard, "sending…" until the server confirms
- **Members**: see who is in a room (count in the title bar, full list in the menu), leave a room
- **Profile**: pick an avatar and change your username

## Get the app (no Android Studio needed)

Every push is built on GitHub's servers by [GitHub Actions](.github/workflows/android.yml):

1. Open the repository's **Actions** tab and click the latest **Build APK** run.
2. Download **Chatapp-debug-apk** under *Artifacts* and unzip it.
3. Install `app-debug.apk` on an Android phone (allow "install unknown apps"),
   or drag it into an online emulator such as [Appetize.io](https://appetize.io).

## What changed in the 2026 revival

**Made it build again**
- Android Gradle Plugin 3.1 → 8.7, Gradle 4.10 → 8.10, Java 17, compile/target SDK 35
- Old Android Support Library → AndroidX + Material Components
- `jcenter()` (shut down) → `mavenCentral()`; Firebase libraries via the Firebase BoM
- Removed Firestore APIs that no longer exist (`setTimestampsInSnapshotsEnabled`)
- Manifest updated for Android 12+ (`android:exported`), avatar images moved so they show
  on every Android version

**Bugs fixed**
- Crash when sending a message or opening the profile right after login (the profile wasn't
  loaded yet); the app now waits for it and recreates it if it's missing
- Avatars broke after every rebuild because the app saved the picture's internal number;
  it now saves the picture's name (old values fall back to the default picture)
- Screens added a new Firestore listener every time they were reopened and never removed them
- Deleted chatrooms never disappeared from the list
- "Leave chatroom" didn't leave the screen; the member list was never shown correctly
- Real error messages (wrong password, email already used, no internet) instead of
  "Something went wrong"

**Developer extras**
- Unit tests in `app/src/test` (run by GitHub Actions on every push)
- `firestore.rules`: suggested security rules (paste into Firebase console → Firestore → Rules)
- Optional local Firebase emulator support: build with `-PuseFirebaseEmulator=true`

## Firebase setup

The app uses the Firebase project in `app/google-services.json`. In the
[Firebase console](https://console.firebase.google.com) make sure that:

- **Authentication → Sign-in method → Email/Password** is enabled
- **Firestore Database** exists, with the rules from `firestore.rules`

To use your own Firebase project instead, register an Android app with package name
`com.example.chatapp` and replace `app/google-services.json` with the one it gives you.
