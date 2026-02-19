# Singer Companion

A free, fully offline Android app for singers. Provides real-time pitch detection, scrolling pitch visualization, chord/interval recognition, and solfège display.

## Features

- **Real-time pitch monitor** -- scrolling piano-roll visualization of your voice
- **Note detection** -- identifies the note you're singing with octave
- **Solfège mode** -- optionally displays Do, Re, Mi instead of C, D, E
- **Chord detection** -- recognizes chords from simultaneous or arpeggiated notes
- **Chromagram glow** -- visual highlighting of active pitch classes on the canvas
- **Noise gate** -- adjustable sensitivity to filter background noise
- **Neural pitch supervision** -- optional ONNX model (SwiftF0) for enhanced accuracy
- **Accessibility** -- full TalkBack support for blind and visually impaired users
- **Offline** -- works entirely without an internet connection
- **No ads, no tracking** -- respects your privacy

## Building

Requires Android SDK and JDK 17.

```bash
./gradlew assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Tech Stack

- Kotlin 2.3.10, Jetpack Compose, Material 3
- ONNX Runtime for neural pitch detection
- Min SDK 26, Target SDK 35

## License

See LICENSE file for details.
