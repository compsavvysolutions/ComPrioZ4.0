# ComPrioZ 2.0.1 — GitHub Actions maintenance patch (historical record — superseded by 3.0.0 README)

Target repository: https://github.com/compsavvysolutions/ComPrioZ3.0
Base: previously supplied ComPrioZ 2.0.0 source archive; the public repository README identifies the same app version. A byte-for-byte comparison with the live repository was not possible.

## Corrections
- actions/checkout@v4 → @v5 (no persisted checkout credentials)
- actions/setup-java@v4 → @v5 (Temurin 17 unchanged)
- android-actions/setup-android@v3 → @v4 (explicit SDK license acceptance)
- gradle/actions/setup-gradle@v4 → @v5 (Gradle 8.13 unchanged)
- actions/upload-artifact@v4 → @v6 (both APK and diagnostics uploads)
- All five action definitions use Node.js 24. No warning suppression or forced runtime override.
- App version 2.0.1, versionCode 3; application ID unchanged. No functional app features removed or changed.

## Update the existing repository
Extract the complete archive into a working copy of the existing repository. Ensure the workflow is at .github/workflows/android.yml at root; replace obsolete copies rather than adding a second legacy build workflow. Commit and push to main, then select Actions > Build ComPrioZ Android and run the workflow on the new commit. Rerunning the old job uses its old workflow.

On a green run, retrieve ComPrioZ-APK (ComPrioZ_v2.0.1-debug.apk and SHA256SUMS.txt). If it fails, retrieve ComPrioZ-build-diagnostics and the first red step's full log. The supplied annotations are deprecation warnings, not proof of the actual fatal error. The original full log requires sign-in.

## Verified locally
Standalone Java tests (7 voice-parser cases and 12 credential checks), workflow YAML parsing, shell syntax, XML parsing, all 6 action references, complete original file set, strict build gates retained, and version consistency. APK compilation, Gradle tests, lint, actual GitHub run and device testing not executed because no Android SDK/Gradle or external DNS is available in the local environment. Debug builds require matching signatures for in-place updates; back up data before testing.

Official action references:
https://github.com/actions/checkout/blob/v5/action.yml
https://github.com/actions/setup-java/blob/v5/action.yml
https://github.com/android-actions/setup-android/blob/v4/action.yml
https://github.com/gradle/actions/blob/v5/setup-gradle/action.yml
https://github.com/actions/upload-artifact/blob/v6/action.yml
