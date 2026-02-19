# Accompaniment Mode

**Category:** Differentiating Feature

## Goal

Provide simple piano chord accompaniment so singers can practice with harmonic context, without needing an external instrument or backing track.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Piano chords | Play common chord types (major, minor, 7th, etc.) as simple piano voicings |
| Key selection | Choose any key; chords transpose automatically |
| Loop sections | Set a chord progression to loop for continuous practice |
| Tempo control | Adjust the speed of chord changes |

## User Flow

1. User selects a key and a chord progression (e.g., I-IV-V-I, ii-V-I)
2. User sets tempo (BPM)
3. User taps Play — chords loop in sequence
4. User sings over the accompaniment; pitch monitor provides feedback
5. User can pause, change key, or select a different progression

## Chord Progressions

Pre-defined progressions organized by genre/purpose:

| Name | Chords | Use |
|------|--------|-----|
| Basic Major | I - IV - V - I | General practice |
| Jazz ii-V-I | ii7 - V7 - Imaj7 | Jazz improvisation |
| Pop Four Chord | I - V - vi - IV | Pop song practice |
| Blues 12-Bar | I - I - I - I - IV - IV - I - I - V - IV - I - V | Blues singing |
| Minor Ballad | i - VI - III - VII | Emotive practice |

## Audio Synthesis Approach

### Chord Synthesis

Generate chord tones by summing sine waves for each note in the chord:

```
chord_sample = sum(amplitude * sin(2 * PI * note_freq * t / sampleRate))
```

For richer timbre, add harmonics (2nd, 3rd partials at reduced amplitude) to approximate a piano tone. Apply an ADSR (attack-decay-sustain-release) envelope per chord change for natural transitions.

### Android Audio API

| API | When to Use | Benefit |
|-----|-------------|---------|
| Oboe (C++) | Best option for low-latency synthesis | Uses AAudio on API 27+, automatic device workarounds |
| AudioTrack (Kotlin) | Simpler implementation | No NDK required, streaming mode for continuous playback |

For simultaneous playback and microphone capture:
- Use Oboe's `FullDuplexStream` for synchronized input/output
- On Android 10+, use `InputPreset::VoicePerformance` for low-latency recording
- Apply `AcousticEchoCanceler` to prevent chord tones from being detected as the singer's pitch (same approach as spec 04)

## Design Considerations

- Chord voicings: simple root-position triads and 7ths, defined in the domain layer
- Progression data: stored as roman numeral sequences, transposed by the selected key
- Metronome click option: audible beat marker for timing reference
- Custom progression builder: let users input their own chord sequences using roman numeral notation
- Tempo range: 40--200 BPM with tap-tempo support
- Accessible: announce current chord, beat position, and key via TalkBack

## Constraints

- Audio synthesis must not introduce latency to pitch detection
- Chord and progression definitions in the domain layer (no Android imports)
- No large audio sample files — prefer synthesis or very small samples (< 100 KB each)
- Must work simultaneously with the pitch detection pipeline
