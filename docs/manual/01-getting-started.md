# Getting Started

## Installing the App

Singer Companion is available as an Android APK. Install it on any device running Android 8.0 (Oreo) or later. No account or login is required — just install and open.

## Microphone Permission

When you first open the app, it will ask for **microphone permission**. This is required for pitch detection — the core feature of the app.

- Tap **Grant permission** to allow microphone access.
- If you previously denied the permission, the app will show a message with an **Open settings** button so you can enable it manually.
- Audio is processed entirely on your device and is never recorded, saved, or transmitted.

## The Pitch Monitor

The main screen is the **Pitch Monitor**. It shows:

- **Current note** — the note you are singing (e.g., A4, C#5), displayed prominently at the top.
- **Pitch visualization** — a real-time graph showing your pitch over time.
- **Detected chord** — when the app recognizes a chord from your voice.
- **Arpeggio detection** — when the app detects a sequence of notes forming an arpeggio.

### Starting and Stopping

- Tap the **Start** button to begin listening.
- The app will immediately start analyzing your voice through the microphone.
- Tap **Stop** to pause pitch detection. The microphone is released when you stop.

## Tips

- Sing in a quiet environment for best results. The noise gate filters background noise, but a calm room helps accuracy.
- The app detects pitches in the range of 65 Hz to 1100 Hz (roughly C2 to C6), covering most vocal ranges.
- For enhanced accuracy, the app can use a neural pitch model (ONNX Runtime) that runs entirely on your device.
- The app works entirely offline — no internet connection is needed.
