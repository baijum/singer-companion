# Sight Singing Trainer

**Category:** Advanced Feature (v2+)

## Goal

Help singers develop the ability to read and sing short melodies from notation, with real-time evaluation of pitch and rhythm.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Melody display | Show short melodies using standard notation or a simplified pitch ladder |
| Pitch evaluation | Compare the singer's pitch to each target note in the melody |
| Rhythm evaluation | Evaluate whether the singer holds each note for the correct duration |
| Progressive difficulty | Start with stepwise motion in a narrow range, add leaps and wider ranges over time |

## User Flow

1. App displays a short melody (4-8 notes) with a tempo indicator
2. App plays a count-in or metronome
3. User sings the melody
4. App evaluates each note for pitch accuracy and rhythmic timing
5. Results displayed per note (correct, sharp, flat, early, late)
6. Overall score for the exercise

## Melody Generation Strategy

Exercises should follow a progressive difficulty curve:

| Level | Motion | Range | Intervals | Rhythm |
|-------|--------|-------|-----------|--------|
| 1 - Beginner | Stepwise only (2nds) | Within a 5th | M2, m2 | Quarter and half notes only |
| 2 - Elementary | Steps + small leaps | Within an octave | Add M3, m3 | Add whole notes |
| 3 - Intermediate | Add larger leaps | Octave + | Add P4, P5 | Add eighth notes |
| 4 - Advanced | Mixed motion | 10th+ | Add M6, m6, P8 | Add dotted rhythms, ties |
| 5 - Expert | Chromatic passages | Full range | All intervals | Syncopation, triplets |

Melodies are generated or curated as sequences of (scale_degree, duration) pairs in the domain layer, transposable to any key.

## Evaluation Approach

Based on the Singing Ability Assessment (SAA) framework:

- **Note-level transcription:** recognize pitch, onset, offset, and note value from the singer's input
- **Pitch scoring:** compare each sung note to the target; score using cents deviation (same thresholds as spec 05)
- **Rhythm scoring:** compare onset timing to expected beat positions; tolerance of +/- 100 ms for quarter notes at moderate tempo
- **Per-note feedback:** each note labeled as correct / sharp / flat / early / late
- **Overall score:** weighted combination of pitch accuracy (60%) and rhythm accuracy (40%)

The SAA research achieves R-squared of 0.42 for composite melody singing scores using mixed-effects models incorporating melodic structure features (tonality, melody length).

## Design Considerations

- Melody representation: a simplified pitch ladder (vertically positioned dots on a vertical axis) is more accessible than standard notation and easier to implement
- Melody bank: pre-defined exercises organized by difficulty level, stored as data in the domain layer
- Rhythm detection: use onset detection from the pitch stream (energy + pitch change) to determine note boundaries
- Tempo: visual metronome or count-in beats (2 bars) before the exercise starts
- Playback option: user can hear the melody once before attempting it
- Accessible: announce each note in the melody before the exercise, provide per-note audio feedback during evaluation

## Competitive Reference

| App | Key Feature |
|-----|-------------|
| Ella | Real-time sight-singing feedback via microphone, progressive exercise library |
| EarMaster | Sight-singing with adaptive difficulty and instant pitch evaluation |
| SingTrue | Guided vocal pitch exercises from simple to complex melodies |

## Constraints

- Standard music notation rendering is complex — a simplified visual is preferred for MVP
- Rhythm evaluation requires reliable onset detection, which is harder than pitch detection
- All melody data and evaluation logic in the domain layer
- No external music libraries or notation rendering engines
