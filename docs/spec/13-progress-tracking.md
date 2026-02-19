# Progress Tracking Dashboard

**Category:** Differentiating Feature

## Goal

Give singers a visual overview of their improvement over time, motivating continued practice through data and milestones.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Pitch accuracy trend | Weekly graph showing average pitch accuracy over time |
| Vocal range graph | Chart showing the singer's detected range expanding over sessions |
| Streaks | Consecutive days practiced, with streak counters |
| Milestones | Achievement markers for goals like "7-day streak", "95% accuracy session", "expanded range by 3 semitones" |

## User Flow

1. After each pitch monitoring session, metrics are saved locally
2. User navigates to a Progress screen to view their dashboard
3. Dashboard shows:
   - Pitch accuracy trend (line graph, last 4 weeks)
   - Vocal range evolution (min/max note per session, plotted over time)
   - Current streak count and longest streak
   - Recent milestones earned
4. Tapping a data point shows the session details

## Session Data Model

Each session record stored locally:

| Field | Type | Description |
|-------|------|-------------|
| timestamp | Long | Session start time (epoch ms) |
| duration_seconds | Int | Total session length |
| accuracy_percent | Float | Percentage of in-tune frames |
| avg_cents_offset | Float | Average absolute cents deviation |
| stability_score | Float | Pitch steadiness (0--1) |
| lowest_note | String | Lowest detected note (e.g., "A3") |
| highest_note | String | Highest detected note (e.g., "E5") |
| range_semitones | Int | Range in semitones |
| exercise_type | String? | Which feature was used (pitch monitor, solfege, etc.) |

## Milestone Definitions

| Milestone | Condition | Category |
|-----------|-----------|----------|
| First Session | Complete 1 session | Getting Started |
| 3-Day Streak | Practice 3 consecutive days | Consistency |
| 7-Day Streak | Practice 7 consecutive days | Consistency |
| 30-Day Streak | Practice 30 consecutive days | Consistency |
| Pitch Perfect | Achieve > 95% accuracy in a session | Accuracy |
| Steady Voice | Achieve stability score > 0.9 in a session | Stability |
| Range Expansion | Detected range increases by 3+ semitones vs first session | Range |
| Octave Club | Detected range spans at least 2 octaves | Range |
| Practice Hour | Accumulate 60 minutes of total practice time | Dedication |
| Practice Marathon | Accumulate 10 hours of total practice time | Dedication |

Milestones defined as rules in the domain layer, evaluated after each session.

## Vocal Range Tracking

- Plot min/max note per session over time as a range band chart
- Flag range expansion milestones (e.g., "Your range grew by 3 semitones this month")
- Show comfortable range (notes sung with > 80% accuracy) vs total detected range
- Allow users to set range goals (e.g., "I want to reach C5")

## Design Considerations

- Session data stored in a local database (Room) for efficient querying
- SharedPreferences for simple counters (streak count, total practice time)
- Graphs: use Compose Canvas for rendering (no external charting libraries)
- Time filters: "This Week", "This Month", "All Time" toggle
- Accessible: graph data must be available as text summaries for TalkBack (e.g., "Accuracy this week: 82% average, up 3% from last week")
- Export: allow CSV export of session history for external analysis

## Constraints

- No cloud sync — all data on-device
- Graph rendering must be smooth on lower-end devices
- Session history should have a reasonable retention limit (e.g., 1 year, or ~365 records)
- Milestone definitions in the domain layer (pure Kotlin)
