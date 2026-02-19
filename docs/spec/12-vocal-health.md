# Vocal Health Tracker

**Category:** Differentiating Feature

## Goal

Help singers maintain vocal health by tracking practice duration, monitoring vocal load, and providing reminders to rest and hydrate.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Practice duration tracker | Log how long the singer practices each day |
| Daily vocal load meter | Visual indicator showing cumulative practice time relative to recommended limits |
| Hydration reminders | Periodic notifications to drink water during practice |
| Rest reminders | Alert when practice duration exceeds a configurable threshold |

## User Flow

1. Practice time is automatically tracked whenever the pitch monitor is running
2. A vocal load indicator is visible on the main screen (e.g., a subtle progress bar)
3. At configurable intervals (e.g., every 20 minutes), the app shows a gentle reminder to hydrate
4. When cumulative daily practice exceeds the recommended limit (e.g., 2 hours), the app suggests a rest
5. Daily and weekly summaries available in a health dashboard

## Vocal Dosimetry Background

Research identifies three types of vocal dose that measure cumulative vocal fold exposure:

| Dose Type | Definition | Typical Daily Value |
|-----------|------------|---------------------|
| Time dose | Accumulated phonation time | 5--25% of waking hours |
| Cycle dose | Total number of glottal cycles | > 1 million cycles |
| Distance dose | Accumulated tissue travel distance | > 5,000 meters (comparable to a 5K run) |

Singers accumulate larger distance doses than non-singers due to wider pitch range. Belting produces significantly greater vocal dose than mixed or head voice techniques.

## Hydration and Rest Guidelines

Based on University of Michigan Health and Cleveland Clinic vocal wellness resources:

- **Hydration:** consume approximately half body weight (in pounds) in ounces of water daily. During extended practice, use warm non-caffeinated liquids. Limit alcohol and caffeine.
- **Vocal naps:** short periods of complete voice rest (10--15 minutes of silence) after extended voice use episodes.
- **Warm up and cool down:** treat the voice like an athletic instrument. Always warm up before singing and cool down after.
- **"Perform on interest, not principal":** condition the voice through regular moderate practice rather than occasional intense sessions.
- **Style-aware load:** belting and high-intensity styles accumulate vocal load faster; adjust recommended limits accordingly.

## Vocal Load Zones

| Zone | Cumulative Daily Practice | Color | Action |
|------|--------------------------|-------|--------|
| Safe | 0--45 minutes | Green | Continue practicing |
| Moderate | 45--90 minutes | Yellow | Consider a vocal nap |
| Heavy | 90--120 minutes | Orange | Take a break, hydrate |
| Overload | > 120 minutes | Red | Strongly recommend stopping |

These are general guidelines; users should be able to customize thresholds. Different voice types and conditioning levels have different tolerances.

## Design Considerations

- Practice time stored in SharedPreferences (daily totals) or a simple local database
- Vocal load meter: colored progress bar following the zone model above
- Hydration reminder interval: configurable, default every 20 minutes of active practice
- Rest reminder: triggered when cumulative daily practice enters the Heavy zone
- Reminders should be non-intrusive (a small banner or toast, not a blocking dialog)
- Accessible: vocal load level and reminders announced via TalkBack
- Weekly view: a simple bar chart showing daily practice durations with zone colors

## Future Considerations

Emerging research explores wireless skin-interfaced sensors for continuous vocal fold monitoring with machine learning for vocal dosimetry. If such sensors become consumer-accessible, the app could integrate with them for real-time vocal load data.

## Constraints

- No medical claims — frame all guidance as general wellness suggestions, not medical advice
- Reminders must work while the app is in the foreground (no background services needed for MVP)
- All data stored locally, never transmitted
- Practice tracking must add zero latency to the pitch detection pipeline
