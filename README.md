FPS Remap — Final v1 (Debug APK build via Codemagic)

What you get:
- Full Android Studio project (Bezier keyframe editor + ExoPlayer proxy preview + FFmpegKit export + song picker + device checks)
- codemagic.yaml to build a debug APK in Codemagic (no USB)
- Instructions to install APK on Samsung F55 5G

How to build on Codemagic (quick):
1. Create a new Git repository and push this project, or upload the ZIP to Codemagic as a repository.
2. In Codemagic, create a new app and connect your repo (or upload).
3. Use the provided codemagic.yaml (workflow) to build. The workflow runs `./gradlew assembleDebug`.
4. After the build completes, download the APK from artifacts and open on your phone to install.

Notes:
- This build produces a debug APK. To produce a release-signed APK, add your keystore in Codemagic secrets and adjust the signing config.
- Exporting 4K@120 may be very slow on mobile. The app will attempt hardware encoders first.
- For audio pitch-preserve we used FFmpeg filters; for better quality consider integrating Rubber Band via NDK in a later update.

Install steps on Samsung F55:
1. Download the APK via browser.
2. Allow Install unknown apps for the browser or Files app.
3. Open the APK and install.

If you want, I can run the cloud build for you (you provide a repo or permission), or provide step-by-step screenshots for Codemagic upload.
