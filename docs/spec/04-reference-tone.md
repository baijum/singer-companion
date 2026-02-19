# Reference Tone / Drone

**Category:** Core Feature (MVP)

## Goal

Give singers a sustained tonic pitch to anchor their intonation during practice, similar to a tanpura or piano pedal tone.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Sustained tonic | Play a continuous reference tone at the selected pitch |
| Tone options | Choose between sine wave, soft piano, or tanpura-style timbre |
| Adjustable pitch | Select any note from C2 to C6, fine-tuned with the A4 reference setting |
| Background playback | Drone continues while the pitch monitor is active |

## User Flow

1. User selects a root note and octave
2. User optionally selects a timbre (sine, piano, tanpura)
3. User taps Play — the drone starts and loops continuously
4. User sings over the drone; pitch monitor shows real-time feedback
5. User taps Stop to silence the drone

## Synthesis Approach

### Sine Wave Generation

Generate samples using phase accumulation to avoid discontinuities:

```
sample[i] = amplitude * sin(phase)
phase += 2 * PI * frequency / sampleRate
```

For multiple simultaneous tones (e.g., tanpura harmonics), sum multiple sine waves into a single buffer before writing to the audio output.

### Tanpura-Style Drone

A tanpura drone consists of four strings tuned to Sa-Pa-Sa-Sa (or Sa-Ma-Sa-Sa). Synthesize this as additive synthesis:

| String | Typical Tuning | Relative to Tonic |
|--------|---------------|-------------------|
| 1st | Pa (5th) | Perfect 5th above tonic |
| 2nd | Sa (upper) | Octave above tonic |
| 3rd | Sa (upper) | Octave above tonic |
| 4th | Sa (lower) | Tonic |

Each string can be modeled as a decaying plucked-string tone (Karplus-Strong algorithm) or a simple sine wave with harmonics and slow amplitude envelope.

## Android Audio API

- **Preferred:** Oboe library (C++ wrapper around AAudio on API 27+, OpenSL ES on older devices) with `PerformanceMode::LowLatency`
- **Alternative:** AudioTrack in streaming mode for pure Kotlin synthesis
- Android 10+ supports concurrent capture (simultaneous AudioRecord + AudioTrack) with proper stream routing
- Use `AcousticEchoCanceler` (android.media.audiofx) to filter the drone signal from the microphone input, preventing the drone from being detected as the singer's pitch

## Design Considerations

- Audio output and microphone input must coexist without feedback loops
- Prefer Oboe/AAudio for low-latency synthesis; fall back to AudioTrack for pure Kotlin implementation
- Echo cancellation via `AcousticEchoCanceler` API or simple spectral subtraction at the known drone frequency
- Volume control independent of system volume
- Fade-in/fade-out envelope (50--100 ms) to avoid click artifacts on start/stop
- Accessible: TalkBack should announce the current drone note and playback state

## Constraints

- No pre-recorded audio files that would bloat APK size (prefer synthesis)
- Must work simultaneously with the pitch detection pipeline
- All synthesis on-device, no streaming
- Drone latency is not critical (not rhythm-sensitive), so AudioTrack in streaming mode is acceptable
