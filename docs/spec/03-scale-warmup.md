# Scale & Warm-Up Generator

**Category:** Core Feature (MVP)

## Goal

Provide structured vocal warm-up exercises and scale patterns that singers can follow at their own pace and in any key.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Major / minor scales | Full ascending and descending scale patterns |
| Arpeggios | Major, minor, diminished, and augmented arpeggio patterns |
| Chromatic scale | Half-step exercises across the selected range |
| Warm-up patterns | Common vocal patterns from vocal pedagogy (see table below) |
| Adjustable tempo | Control the speed of the exercise from slow practice to performance tempo |
| Adjustable key | Shift the exercise to any starting key |
| Scale direction | Ascending, descending, or looping (continuous round-trip) |
| Auto-advance | After completing a pattern, auto-shift up a half step and repeat |

## Standard Warm-Up Patterns

| Pattern | Scale Degrees | Purpose |
|---------|---------------|---------|
| Five-Note Scale | 1-2-3-4-5-4-3-2-1 | Basic range and agility |
| Triad Arpeggio | 1-3-5-3-1 | Interval leaps and tuning |
| Octave Arpeggio | 1-3-5-8-5-3-1 | Full octave range stretch |
| Descending Five | 5-4-3-2-1 | Top-down placement |
| Staccato Thirds | 1-3, 2-4, 3-5, 4-6, 5-7, 6-8 | Agility and breath control |
| Lip Trill / Hum | 1-3-5-8-5-3-1 (on lip trill) | Vocal cord warming without strain |
| Chromatic Climb | 1-#1-2-#2-3 (ascending half steps) | Intonation precision |

Patterns are defined as sequences of scale degree offsets in the domain layer, transposable to any key.

## Breathing Warm-Ups

Include breathing exercises as a warm-up category (see also spec 14):

| Exercise | Pattern | Purpose |
|----------|---------|---------|
| Diaphragmatic 4-4-4-4 | Inhale 4s, hold 4s, exhale 4s, hold 4s | Breath support foundation |
| Straw Breathing | Inhale through straw 4s, exhale 4s | Strengthens inhalation power |
| Sustained Exhale | Inhale 4s, exhale on "sss" as long as possible | Breath control and stamina |

## User Flow

1. User selects an exercise type (scale, arpeggio, warm-up pattern, breathing)
2. User sets key and tempo
3. User selects accompaniment: piano tone, voice demo, or both
4. App plays the pattern as a reference, one note at a time
5. User sings along; pitch monitor provides real-time feedback
6. Optionally, the app auto-advances the key by half steps (ascending warm-up sequence)
7. Session summary shows per-note accuracy

## Design Considerations

- Pattern definitions should live in the domain layer as pure data
- Tempo control via a slider (40--200 BPM) or tap-tempo input
- Visual display: a simple note sequence view showing current position and upcoming notes
- Auto-advance mode: after completing a pattern in one key, shift up a half step and repeat (standard vocal warm-up practice, per WarmVox and SwiftScales)
- Accompaniment options: piano, synthesized voice demo, or combined (per Voxercise model)
- Accessible: TalkBack should announce the current key, pattern, tempo, and note

## Competitive Reference

| App | Platform | Key Features |
|-----|----------|-------------|
| WarmVox | iOS/Android | Breathing + scale exercises, progress tracking, vocal coach designed |
| Voxercise | iOS/Android | Custom range, tuner feedback, piano/voice accompaniment |
| SwiftScales | iOS | Extensive scale library, real-time session control, cloud sharing |
| Vocaler | iOS | Manual note-by-note control, dynamic playback, custom scale lists |

## Constraints

- All audio generation on-device (simple synth tones)
- Patterns must be defined without Android framework dependencies
- Exercise state managed via ViewModel + StateFlow
