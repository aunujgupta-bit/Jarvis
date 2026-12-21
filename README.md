# JARVIS Android Assistant

A starter native Android voice assistant project. It supports tap-to-speak voice input, spoken replies, opening selected apps/settings, flashlight, media volume, alarm setup, dialer, and Google search.

## Build free using GitHub Actions from a phone
1. Create a GitHub account and a new repository named `JARVIS`.
2. Upload the contents of this folder to the repository (not the enclosing folder).
3. Open the **Actions** tab and enable workflows if GitHub asks.
4. Choose **Build JARVIS APK** and tap **Run workflow**.
5. When the run completes, open it and download the `JARVIS-debug-apk` artifact.
6. Extract the artifact ZIP and install `app-debug.apk`. Android may ask you to allow installation from your browser/files app.

## Notes
- This starter uses Android's speech recognition service; availability and offline support depend on the device and installed speech services.
- Choose English (India) or Hindi using the language button. Mixed-language recognition depends on the phone's speech service.
- It is tap-to-speak, not always-listening. Android restricts background microphone use.
- Android does not let ordinary apps silently control every setting or other apps. This app opens the relevant settings screens where direct changes are restricted.
- Calling opens the dialer; it does not place a call without user confirmation.
- The alarm command currently opens the clock app with a 6:00 AM alarm draft.
- AI chat/API integration is not included in this first starter build. Add a secure backend before connecting any AI provider; do not put secret API keys inside the APK.
