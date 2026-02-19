# Intonation Training Mode

**Category:** Advanced Feature (v2+)

## Goal

Train singers to precisely match target pitches through an interactive, gamified exercise with visual feedback.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Target note display | Show a target note the singer must match |
| Real-time matching | Continuously compare the singer's pitch to the target |
| Visual bullseye | A bullseye or gauge that fills/centers as the singer gets closer to the target pitch |
| Gamified scoring | Points based on accuracy and speed of reaching the target |
| Progressive difficulty | Start with wider tolerance, tighten as the singer improves |

## User Flow

1. App displays a target note (e.g., "Sing E4")
2. App optionally plays a reference tone
3. User sings; a bullseye visual shows how close they are
4. When the singer holds the correct pitch for a threshold duration (e.g., 1 second), they earn points
5. Next target appears
6. Session ends after a set number of targets or a time limit
7. Score summary displayed

## Difficulty Levels

Research-backed thresholds calibrated to singer skill levels:

| Level | Cents Threshold | Hold Duration | Points per Hit | Target Audience |
|-------|----------------|---------------|----------------|-----------------|
| Easy | +/- 50 cents | 0.5 s | 10 | Beginners, non-musicians |
| Medium | +/- 25 cents | 1.0 s | 25 | Intermediate singers |
| Hard | +/- 15 cents | 1.5 s | 50 | Advanced singers |
| Expert | +/- 10 cents | 2.0 s | 100 | Professional level |

Professional singers typically maintain 15--20 cents accuracy; the Expert level reflects this standard.

## Scoring Formula

```
points = basePoints * (1 - centsOffset / threshold) * holdMultiplier
```

Where:
- `basePoints` = level-dependent base (10, 25, 50, 100)
- `centsOffset` = average absolute deviation during the hold
- `threshold` = level-dependent cents threshold
- `holdMultiplier` = 1.0 for minimum hold, up to 1.5 for holding 2x the minimum duration

Bonus points for streaks (3+ consecutive hits).

## Adaptive Difficulty

- Track per-note accuracy over time using a simple spaced repetition model
- Notes the singer struggles with appear more frequently
- Auto-suggest level advancement when accuracy exceeds 85% over 20 consecutive targets
- Auto-suggest level decrease when accuracy falls below 50% over 10 consecutive targets

## Design Considerations

- Bullseye visual: concentric circles or a centered gauge where the indicator moves toward center as pitch accuracy improves
- Cents threshold for "hit": configurable, default based on selected difficulty level
- Target generation: random notes within the singer's detected range, or from a selected scale
- Audio feedback: ascending chime on hit, subtle buzz on miss
- Accessible: announce target note, provide audio feedback (chime) on hit, announce score and streak

## Constraints

- All game logic in the domain layer (pure Kotlin)
- Visual feedback must update at the same rate as pitch detection (~10-20 Hz)
- No network dependencies
