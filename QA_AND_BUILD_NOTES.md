# ComPrioZ 3.0.0 — Verification and release checklist

## Cases run locally
- 7 local voice parser cases (English/Marathi/Hindi, relative dates, priorities, Unicode digits).
- 12 credential checks (correct/incorrect passwords, salts, malformed verifier, pattern validation).
- 12 pure Java reminder checks (60-minute offset, early suppression, immediate window, deadline, no duplicates, completed/unscheduled, reschedule).
- Java syntax parsing on all source/test files; XML parsing; CI YAML and shell syntax; source resource references; final archive integrity. Pure Java checks use Java 21 compiler module with source/target 17; CI uses actual JDK 17.
- Full Android compilation, resource linking, Android lint, GitHub run, emulator and physical-device execution: NOT RUN.

## Required tests after successful CI
1. Install on Android 8, Android 13 and recent Android (15/16). Check app icon, login, keyboard, portrait/landscape, light/dark modes, large font scaling and accessibility. Verify company branding and all bottom navigation icons.
2. Fresh registration: name and valid email required, optional mobile format, matching password, local consent, show/hide password. After account creation welcome message must name the registered user. Tap Get started, see personalized dashboard. Sign out, check registered email/password login and invalid credentials. Back must not bypass sign-in.
3. Enable fingerprint/face when enrolled and supported; set and confirm pattern, try invalid attempts, cancel biometric, verify fallback password, cooldown and background lock.
4. Add a task for 65 minutes from now. With notifications and precise alarms permitted, expect advance around 5 minutes later and deadline alert 60 minutes after the advance. Repeat for task created 15 minutes ahead (advance as soon as practical). Test past date (only due alert), no schedule (no reminder), two same-time tasks, reschedule before alert, reschedule after the advance, deletion and completion, reopen, device reboot, app update, denied notification permission, disabled channel, exact permission denied and granted, title privacy toggle. Device/OS can delay alarms even with permission; test without force-stopping.
5. Confirm today and next-week filters, next priority, overdue count, calendar modes, daily goal and completion streak; templates create editable drafts, duplicate has a new ID and no existing deadline, +1 day requires confirmation. Task complete/reopen reverses XP, reports and export match the data.
6. Voice: English, Hindi, Marathi and unsupported language, missing speech service; confirm transcript before save. Focus timer, bulk entry and share intent; test local backup export and restore confirmation.
7. Confirm the package ID and version from artifact. Check release signing key, Android install/update compatibility and backup before installing on a phone with earlier versions.

## CI protections retained from earlier ExpenseDown errors
Node24 actions, preflight layout verification, SDK package checks, separate assemble/unit/lint, explicit orientation constants, version-specific resources, fail-fast gates, diagnostics, APK signature/package verification and checksum. No lint checks disabled to force a green run.
