# ComPrioZ 3.0.0 — Professional Android edition
**Speak. Prioritize. Achieve.** · A product of Compsavvy Solutions

Native Android source project. Version 3.0.0 (versionCode 4) retains package ID `com.compsavvy.comprioz` and the existing local profile/task preference keys. It is based on the previously delivered 2.0.1 archive, not a newly cloned live repository. No APK is included.

## What's new
- Original geometric CP/checkmark logo, adaptive Android launcher icon, company logo retained in About, navy/cobalt visual system, outlined cards and form fields, polished registration/login, welcome celebration following successful registration, time-based greeting, icon navigation, animated progress ring, touch ripples and desktop mouse hover.
- Sign in using the registered email and password. Existing users keep their local credentials. Password visibility control, password confirmation and validation remain. Face/fingerprint authentication and six-to-nine-dot pattern unlock are optional and must first be enabled under Account & security. One local profile per installation; no server account, OTP or email verification.
- Every timed task automatically schedules an advance reminder **60 minutes before** its selected work/deadline time and a second at that time. Example: a 10:00 AM task schedules a 9:00 AM reminder and a 10:00 AM deadline alert. Tasks entered within an hour receive an advance alert when the OS permits; overdue tasks get a due alert instead of a belated advance alert. The app avoids duplicate alerts, resets flags on schedule changes, cancels stale reminders on completion/deletion and re-arms after reboot/app update/time change. Old task data can be read without migration steps.
- **Settings → Reminders:** allow notifications and, on Android 12+, enable the optional Alarms & reminders special access for precise delivery. Without that access the app uses inexact alarms. Android notification permissions, force-stop, battery restrictions and power-management policies still affect delivery. Android may cancel precise alarms when permission is revoked; reopen the app to rebuild the fallback schedule. Task titles are hidden by default, with an optional title-display switch. The lock screen uses private notifications.
- Today's brief, customizable daily completion goal, completion-day streak, today's tasks and seven-day deadline radar, week/all schedule view, client/quotation/payment/meeting task templates, duplicate task, move task one day with confirmation, completion XP, levels and badges. Streaks reflect existing completed task records, not an immutable history.
- Retained multilingual speech entry (19 language options including device default), conservative spoken date/priority parser and confirmation, manual/bulk/shared text capture, five priority levels, calendar agenda, focus timer, reports, CSV export, JSON backup/restore, light/dark mode and offline-first local storage. Advanced cloud AI, automatic support for every spoken language, team sync, recurring tasks, Google Calendar sync and background focus completion notification are not included.

## GitHub build
1. Extract the ZIP. Open your existing repository working copy or create a new private GitHub repository.
2. Put the extracted contents directly at repository root, including the hidden `.github/workflows/android.yml`. Replace the obsolete workflow instead of adding a duplicate. Do not upload only the ZIP.
3. Commit and push to main/master. Use Actions → **Build ComPrioZ Android** → Run workflow on the new commit; rerunning an older commit retains its old workflow.
4. The workflow installs SDK 36, Build Tools 35.0.0, Temurin 17 and Gradle 8.13, with AGP 8.13.0. All action references are preserved from the prior Node.js 24 update: checkout v5, setup-java v5, setup-android v4, setup-gradle v5, upload-artifact v6.
5. It validates project layout, runs standalone parser/credential/reminder timing checks, assembles debug APK, runs Gradle unit tests and strict lint, verifies APK signature and package, then produces `ComPrioZ-APK` containing `ComPrioZ_v3.0.0-debug.apk` and SHA256SUMS.txt. Any failed run uploads available logs as `ComPrioZ-build-diagnostics`. Check the first failed step rather than just job annotations.
6. Download the artifact only after all gates pass. Debug builds are for testing. Different debug signing keys between runners can prevent in-place updates; back up your data first. For public distribution, use your own secure, stable release signing key. Public brand/trademark clearance still applies.

## Android Studio
Open the extracted root containing settings.gradle with Android Studio. Install JDK 17, Android SDK Platform 36, Build Tools 35.0.0 and Gradle 8.13. No SDK, Gradle wrapper binary or signing key is bundled. Use Gradle sync and Build → Generate APKs, or run:
```bash
gradle --no-daemon :app:assembleDebug
gradle --no-daemon :app:testDebugUnitTest
gradle --no-daemon :app:lintDebug
```
Debug output: app/build/outputs/apk/debug/app-debug.apk. Test on real Android devices before generating a release APK using Android Studio's signing wizard. Minimum Android 8, target 35, compile 36. Package ID unchanged.

## Local security and data
Single local profile; passwords and patterns are stored as salted PBKDF2-HMAC-SHA256 verifiers (210,000 iterations). Five failures lead to 60-second cooldown. The app locks after one minute in background, on a new launch or when manually signed out. Android's enrolled supported biometric system provides face/fingerprint authentication; the app collects no biometric images. Supported devices vary and may only offer fingerprint. A working password is needed to change security options. Clearing app data removes the account and tasks; there is no remote recovery. App-private task/profile storage is not separately encrypted, and exported backups and CSV files are unencrypted. Speech recognition uses the installed provider, which may require internet.

## Verification & limitations
The actual local tests in tests/results.txt include 7 parser cases, 12 credential checks and 12 reminder timing checks. Java syntax parsing, XML resource parsing, YAML workflow and Bash syntax checks, archive integrity and referenced resource checks were performed. The environment has Java 21's compiler module and supports Java 17 source/target checks, but does not have Android SDK or Gradle; therefore Android resource linking, application compilation, strict lint, live GitHub execution, screen rendering and physical-device biometric/notification delivery are pending. No claim of error-free software or compiled APK is made. See QA_AND_BUILD_NOTES.md for the on-device test plan.
