# Singing Feedback

**Category:** Core Feature (MVP)

## Goal

Provide a quantitative summary of each singing session so singers can track their accuracy, stability, and vocal range over time.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Pitch accuracy score | Percentage of time the singer was within an acceptable cents threshold of the target notes |
| Stability score | Measure of pitch steadiness — how much the pitch wavers around the target (excluding intentional vibrato) |
| Range detection | Identify the lowest and highest notes sung during the session |
| Session summary | End-of-session screen showing all metrics in a clear, accessible layout |

## User Flow

1. User starts a pitch monitoring session
2. App collects pitch data throughout the session
3. When the user stops, the app calculates and displays:
   - Overall pitch accuracy (e.g., "87% in tune")
   - Stability rating (e.g., "Steady", "Moderate wobble")
   - Vocal range used (e.g., "A3 to E5")
   - Duration of the session
4. User can dismiss or review details

## Metrics Detail

### Pitch Accuracy

Compare each detected pitch to the nearest chromatic note. Count voiced frames within the accuracy threshold as "in tune." Report as a percentage.

Research-backed thresholds by skill level:

| Skill Level | Typical Deviation | Suggested Threshold |
|-------------|-------------------|---------------------|
| Professional | < 15 cents | +/- 15 cents |
| Advanced amateur | 15--25 cents | +/- 20 cents |
| Intermediate | 25--40 cents | +/- 30 cents |
| Beginner | 40--80 cents | +/- 50 cents |

Default threshold: +/- 20 cents (adjustable in settings). This aligns with the mir_eval raw pitch accuracy metric, which uses 50 cents (half semitone) as a standard boundary.

### Scoring Tiers

| Rating | Average Cents Offset | Label |
|--------|---------------------|-------|
| Excellent | < 15 cents | "Spot on" |
| Good | 15--25 cents | "In tune" |
| Fair | 25--40 cents | "Close" |
| Needs Work | > 40 cents | "Keep practicing" |

### Stability Score

- Compute the standard deviation of cents-offset over sustained notes
- Lower deviation = higher stability
- Separate vibrato (periodic oscillation, 4--8 Hz) from instability (random drift) using periodicity analysis
- The Singing Ability Assessment (SAA) framework identifies three dimensions for sustained notes: pitch accuracy, pitch volatility (short-term variation), and pitch stability changes (drift over time)

### Range Detection

- Track the minimum and maximum detected frequencies across all voiced frames
- Map to note names (e.g., "A3 to E5")
- Ignore outliers: discard frames outside 2 standard deviations or below the noise gate threshold
- Flag range milestones (e.g., "widest range this week")

### Future Dimensions

Research shows comprehensive singing evaluation extends beyond pitch:

| Dimension | Description |
|-----------|-------------|
| Breath control | Consistency of volume and pitch during sustained notes |
| Timbre quality | Spectral characteristics (brightness, warmth) |
| Dynamics | Volume variation and control |
| Rhythm accuracy | Timing precision in melodic exercises |

These are candidates for v2+ evaluation once the core pitch metrics are solid.

## Design Considerations

- Metrics computation should be in the domain layer (pure Kotlin)
- Session data stored in memory during the session, summarized on stop
- Future: persist session summaries for progress tracking (spec 13)
- Accessible: all metrics must be readable by TalkBack with meaningful descriptions
- Consider adaptive thresholds: track the user's historical accuracy and adjust "Good" tier relative to their improvement

## Constraints

- No persistent storage required for MVP (in-memory only)
- Metrics must not add noticeable latency to the pitch detection pipeline
- All computation on-device
