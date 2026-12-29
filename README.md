# JARVIS — Neetu Personal AI (Android project)

This is an Android Studio project with a native Android WebView shell, Android SpeechRecognizer input, Android TextToSpeech output, a robotic human-like animated face, and Hindi/English starter commands.

## Build APK using GitHub
1. Create a GitHub repository named `JARVIS-NEETU-AI`.
2. Extract this ZIP on your phone/computer.
3. Upload the CONTENTS of this folder to the repository root (not the ZIP itself).
4. Open the repository's **Actions** tab and enable Actions if asked.
5. Run **Build JARVIS APK** using **Run workflow**, or push to `main`.
6. Open the completed workflow run, scroll to **Artifacts**, and download `JARVIS-Neetu-debug-apk`.
7. Extract the artifact ZIP and install `app-debug.apk` on your Android phone. Android may ask you to allow installs from that source.

## Included starter commands
- समय बताओ / time
- आज की तारीख बताओ / date
- Open YouTube
- Open Google
- hello / नमस्ते

## Limitations
This is a starter prototype, not a fully capable JARVIS. It does not provide always-on listening, secure Neetu-only biometric authentication, broad phone control, messaging/calling automation, or a connected generative AI backend. Speech recognition language availability depends on the Android device and installed speech services. Add a secure backend and carefully permissioned Android integrations before handling private data.
