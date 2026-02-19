# Utility Features

**Category:** Utility

## Goal

Quality-of-life features that improve the overall experience across all parts of the app.

## Features

### Dark Mode

Already supported via Material 3 dynamic theming (System / Light / Dark toggle in Settings).

**Status:** Implemented.

### Offline Functionality

The app is designed to be fully offline from the start. No network permissions, no analytics, no cloud dependencies.

**Status:** Implemented.

### Export Session Data (CSV)

Allow users to export pitch session data as CSV files for external analysis.

| Column | Description |
|--------|-------------|
| timestamp_ms | Milliseconds from session start |
| frequency_hz | Detected pitch frequency |
| note | Nearest note name (e.g., A4) |
| cents_offset | Deviation from the nearest note in cents |
| chord | Detected chord (if any) |

- Export via Android's share sheet (no file picker needed)
- Accessible: export button with clear TalkBack description

### MIDI Keyboard Support

Accept pitch input from an external MIDI keyboard connected via USB or Bluetooth for reference tone generation and exercise interaction.

- Use Android's MIDI API (`android.media.midi` package, available since API 23; already met with minSdk 26)
- Key classes: `MidiManager`, `MidiDeviceInfo`, `MidiInputPort`, `MidiOutputPort`, `MidiReceiver`
- Map incoming MIDI note-on events to reference tones or exercise targets
- Enable "play a note on keyboard, sing it back" exercises
- Support both USB-OTG and Bluetooth MIDI connections
- No additional permissions required beyond USB host support (declared in manifest)

### Bluetooth Microphone Support

Support external Bluetooth microphones for improved audio quality.

- Use Android's `AudioManager` to route audio input to the Bluetooth SCO channel
- Handle Bluetooth connection/disconnection gracefully with `BroadcastReceiver` for `ACTION_SCO_AUDIO_STATE_UPDATED`
- Typical Bluetooth audio latency: **100--300 ms** (vs 10--30 ms for wired/built-in mic)
- Display a latency indicator when Bluetooth audio is active
- Fall back to built-in mic automatically on Bluetooth disconnection

### Adjustable Latency Compensation

Allow users to manually adjust for audio processing latency, especially when using Bluetooth audio devices.

- Slider in Settings for latency offset (0--300 ms, default 0)
- Applied as a time shift when comparing pitch data to visual/audio cues
- Particularly important for exercises with timing (sight singing, accompaniment)
- Auto-detect suggestion: measure round-trip latency using a test tone and mic loopback

### Low-Latency Audio with Oboe

For features requiring low-latency audio (drone, accompaniment, chord playback), the Oboe library is the recommended approach:

| Feature | Detail |
|---------|--------|
| Library | Oboe (C++ wrapper by Google) |
| Backend | AAudio on Android 8.1+ (API 27+); OpenSL ES on older devices |
| Performance mode | `PerformanceMode::LowLatency` for minimum buffer sizes |
| Sharing mode | Exclusive mode enables direct MMAP buffer access to the DSP |
| Sample rate | Use native device rate (typically 48 kHz) to avoid resampling; use Oboe's `SampleRateConversionQuality::Medium` if 44.1 kHz input is needed |
| Full duplex | `FullDuplexStream` for synchronized playback + recording |
| Latency tuning | `LatencyTuner` class dynamically adjusts buffer size by monitoring underruns |
| Voice recording | `InputPreset::VoicePerformance` (Android 10+) for low-latency mic input |

Note: Oboe requires NDK/C++ integration. For pure-Kotlin features, `AudioTrack` in streaming mode remains the simpler alternative with acceptable latency for non-rhythm-critical use cases (drone, reference tones).

## Constraints

- All utility features must maintain the offline-first design
- No new permissions beyond RECORD_AUDIO (except USB host for MIDI if implemented)
- Export must not include any personally identifiable information
- Bluetooth audio routing must fall back gracefully to built-in mic on disconnection
- Oboe integration is optional — features should work with AudioTrack as a fallback
