# Ear Training

**Category:** Advanced Feature (v2+)

## Goal

Develop the singer's ability to recognize and reproduce musical intervals by ear.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Interval recognition | App plays two notes; user identifies the interval |
| Sing-the-interval | App names an interval; user sings it from a given starting note |
| Call & response | App plays a short melodic phrase; user sings it back |
| Progressive difficulty | Start with simple intervals (octave, fifth), add more complex ones over time |

## User Flow

### Interval Recognition
1. App plays two notes in sequence
2. User selects the interval name from a list (e.g., minor 3rd, perfect 5th)
3. App shows whether the answer is correct
4. Repeat with new intervals

### Sing-the-Interval
1. App plays a starting note and displays the target interval (e.g., "Sing a major 3rd above")
2. User sings the target note
3. App evaluates whether the sung pitch matches the expected interval
4. Feedback and scoring displayed

### Call & Response
1. App plays a 3-5 note phrase
2. User sings it back
3. App evaluates pitch accuracy for each note in the phrase
4. Detailed feedback per note

## Interval Difficulty Ordering

Intervals ordered from easiest to hardest to recognize (based on ear training pedagogy):

| Rank | Interval | Semitones | Difficulty |
|------|----------|-----------|------------|
| 1 | Unison (P1) | 0 | Trivial |
| 2 | Octave (P8) | 12 | Easy |
| 3 | Perfect 5th (P5) | 7 | Easy |
| 4 | Perfect 4th (P4) | 5 | Easy |
| 5 | Major 3rd (M3) | 4 | Moderate |
| 6 | Minor 3rd (m3) | 3 | Moderate |
| 7 | Major 2nd (M2) | 2 | Moderate |
| 8 | Minor 2nd (m2) | 1 | Hard |
| 9 | Tritone (A4/d5) | 6 | Hard |
| 10 | Major 6th (M6) | 9 | Hard |
| 11 | Minor 6th (m6) | 8 | Hard |
| 12 | Major 7th (M7) | 11 | Expert |
| 13 | Minor 7th (m7) | 10 | Expert |

Progressive difficulty: introduce intervals 1--4 first, add 5--7 at intermediate, 8--10 at advanced, 11--13 at expert.

## Note Onset Detection

Call & response and sing-the-interval require segmenting continuous singing into discrete notes. Approaches:

- **Energy-based:** detect rapid increases in RMS amplitude as onsets
- **Pitch-change-based:** flag when detected pitch jumps more than a semitone within a short window (~50 ms)
- **Combined:** use both energy and pitch change for robust onset detection
- Minimum note duration filter: ignore segments shorter than 100 ms to avoid false positives from pitch glitches

## Design Considerations

- Interval definitions in the domain layer (semitone distances as an enum)
- Audio playback for reference notes using on-device synthesis
- For call & response, segment the user's singing using onset detection (energy + pitch change)
- Difficulty progression: track per-interval accuracy, present weaker intervals more often (spaced repetition, per EarMaster's adaptive AI model)
- Consider "Call of the Notes" approach: app plays a phrase, user sings it back, with real-time per-note feedback
- Accessible: announce the exercise type, played intervals, and results via TalkBack

## Competitive Reference

| App | Key Feature |
|-----|-------------|
| EarMaster | 4000+ exercises, adaptive AI difficulty, "Call of the Notes" call-response course |
| Functional Ear Trainer | Movable-do interval training with gamified scoring |
| Perfect Ear | Interval, chord, and scale ear training with progress tracking |

## Constraints

- All audio synthesis on-device
- Interval evaluation logic must be pure Kotlin (domain layer)
- Note segmentation from continuous pitch data is non-trivial — onset detection is a prerequisite
- Evaluation should tolerate octave errors (check chroma match first, then exact octave)
