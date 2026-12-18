# NEET TESTS Android app + home-screen widgets

This is an Android Studio project wrapping the existing private NEET TESTS planner at:
https://neetpreptests.github.io/neet-tests/

It includes four home-screen widgets:
- NEET 2027 countdown (provisional date: 2 May 2027)
- Chapter preparation progress (81 unique planner chapters)
- Consecutive test-completion streak
- Next test name and date from the planner

## Build the APK
1. Install Android Studio on a laptop/PC.
2. Open this folder (`neet-tests-android`) in Android Studio.
3. Allow Gradle sync and install the requested Android SDK if prompted (compile SDK 35).
4. Choose Build > Build Bundle(s) / APK(s) > Build APK(s).
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Add widgets to the phone home screen
After installing the APK, long-press the Android home screen > Widgets > NEET TESTS, then drag each widget onto the screen.

## Notes
- The countdown date is provisional and shown as 2 May 2027; update `Widgets.kt` if NTA announces a different date.
- Progress and next-test widgets sync from the planner's local browser storage while the app is open. Open the app after making changes so the widgets refresh.
- Streak currently counts consecutive days the app is opened, not verified study sessions. It resets after a missed calendar day.
- Firebase sign-in and cloud sync continue to run inside the existing website. Do not change Firebase rules or delete Firestore data for this wrapper.

## Optional: build on GitHub Actions (no Android Studio required)
1. Create a new GitHub repository (or use a separate repository for this Android project).
2. Upload the **contents** of this project folder to the repository root (not the ZIP file itself).
3. Open the repository's Actions tab and run **Build NEET TESTS APK** (or push to `main`).
4. Open the completed workflow run and download the `NEET-TESTS-debug-APK` artifact. Extract it to get `app-debug.apk`.
