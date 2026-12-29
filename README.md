# ARISE J.A.R.V.I.S.

Personal Android voice assistant. Starter version 0.1.0.

## Included
- Dark JARVIS-inspired interface
- Tap-to-talk speech recognition and typed commands
- Text-to-speech replies
- Local commands: open selected apps, search the web, tell the time, help
- Safety guard: payment, transfer, message/email sending and delete actions are not automated
- GitHub Actions debug APK build

## Not included yet
- Always-listening Hey JARVIS wake word or screen-off listening
- Accessibility-based screen reading/tapping/typing
- Gemini or ChatGPT API connection
- Persistent memory

These require separate implementation, permissions, privacy controls and device testing. Android and Vivo battery management can restrict background microphone behavior.

## Build
Use Android Studio, or open the Actions tab and run Android Debug APK. Download the uploaded ARISE-JARVIS-debug artifact after the workflow succeeds.

Requirements: JDK 17, Android SDK 35, Gradle 8.9.

## Security
Never commit API keys, passwords, OTPs or banking data. ChatGPT Free does not include OpenAI API credits. Gemini quotas and terms can change. Do not send private or financial information to an AI provider.

Minimum Android version: 6.0 (API 23). Actual voice compatibility depends on the speech-recognition and text-to-speech services installed on the phone.
