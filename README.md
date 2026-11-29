# Kural Vazhi — Voice-First Tamil Tourist Guide

Speak in Tamil, explore Tamil Nadu. Kural Vazhi is a voice-first Android app that answers Tamil questions about Tamil Nadu temples and tourist places — no typing, no reading needed.

## What it does

- Tap the mic and ask in Tamil, e.g. "Meenakshi temple darshan timing enna?"
- The app reads your question back — "Neenga idha kettingala?" — say "ஆமா" to confirm, and it answers in spoken Tamil, with the answer text on screen.
- 5 places built in: Madurai (Meenakshi temple), Rameswaram, Thanjavur, Kanchipuram, Ooty.
- Works offline for saved places. No account, no API key, no internet needed for answers.

## Tech

- Kotlin + Jetpack Compose, single MainActivity
- On-device Tamil speech recognition (SpeechRecognizer, ta-IN) + Tamil text-to-speech (ta-IN)
- Keyword matching against a built-in place database
- minSdk 24, targetSdk 34

## Build & run (fresh clone)

Android Studio:
1. Open the project in Android Studio.
2. Let Gradle sync, then Run, or Build > Build App Bundle(s) / APK(s) > Build APK(s).
3. Install the debug APK on a phone, allow the microphone permission, tap the mic and speak Tamil.

Or build in the cloud: the GitHub Actions workflow (.github/workflows/build-apk.yml) builds the debug APK on every push to main — download it from the Actions tab.

Note: this is an Android app, not a web app, so there is no Docker setup — the fresh-clone build is Android Studio or GitHub Actions above.

## Environment variables / API keys

None. The app uses no API keys, no backend and no environment variables.

## Hackathon

Built for the Scaler x Wispr Flow "India Runs on Voice" hackathon, Round 2 prototype.
