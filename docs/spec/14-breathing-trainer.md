# Breathing Trainer

**Category:** Differentiating Feature

## Goal

Help singers develop breath control through guided breathing exercises with visual and audio cues.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Visual breathing guide | Animated expand/contract circle or bar that guides inhale/exhale timing |
| Configurable phases | Set durations for inhale, hold, and exhale (e.g., 4-4-6 seconds) |
| Preset exercises | Common breathing patterns for singers (diaphragmatic breathing, staccato breathing, sustained exhale) |
| Lung control exercises | Exercises focused on controlled, steady exhale (foundation for sustained singing) |

## User Flow

1. User selects a breathing exercise or creates a custom pattern
2. App displays a visual guide (expanding/contracting circle) with phase labels
3. Optional audio cues (gentle chime at phase transitions)
4. User follows the guide for a set number of cycles
5. Session complete — summary shows cycles completed and total duration

## Preset Exercises

| Exercise | Inhale | Hold | Exhale | Hold 2 | Cycles | Source |
|----------|--------|------|--------|--------|--------|--------|
| Basic Relaxation | 4s | 4s | 6s | — | 8 | Vocal pedagogy |
| Box Breathing | 4s | 4s | 4s | 4s | 8 | UMMC medical reference |
| Diaphragmatic Focus | 4s | 0s | 8s | — | 10 | INTERKULTUR choir exercises |
| Staccato Breath | 2s | 0s | 2s (pulsed) | — | 12 | Vocal agility |
| Sustained Exhale | 4s | 2s | 12s+ | — | 6 | Breath control foundation |
| Straw Breathing | 4s (through straw) | 0s | 4s (through straw) | — | 10 | INTERKULTUR, strengthens inhalation |
| 4-7-8 Relaxation | 4s | 7s | 8s | — | 4 | Dr. Andrew Weil technique |

## Technique Guidance

### Diaphragmatic Breathing

The foundational breathing technique for singers:

1. **Posture:** Stand or sit tall. Imagine a string gently pulling the top of your head upward.
2. **Hand placement:** Place one hand on your chest, the other on your belly.
3. **Inhale:** Breathe in slowly through your nose, pushing your belly outward. The chest should remain relatively still.
4. **Exhale:** Breathe out slowly through pursed lips or on "sss", allowing the belly to fall inward naturally.

Benefits: greater lung expansion, steadier exhalation, increased breath stamina, reduced throat and shoulder tension.

### Straw Breathing

Inhale and exhale through a narrow straw (or simulate with pursed lips). This creates back-pressure that:
- Strengthens the muscles of inhalation
- Promotes efficient airflow management
- Connects singers to proper breath support technique

### Practice Note

Breathing habits take weeks of consistent practice to cement. The app should encourage daily practice and track streaks (integrates with spec 13).

## Design Considerations

- Animation: smooth Compose animation for the breathing circle (scale + color transition between phases)
- Phase colors: blue for inhale, purple for hold, green for exhale
- Audio cues: subtle sine wave tones or chimes generated on-device at phase transitions
- Timer logic in the ViewModel, animation driven by StateFlow
- Custom pattern: sliders for inhale/hold/exhale/hold2 durations (0--20s each)
- Optional haptic feedback at phase transitions (vibration pulse)
- Accessible: phase transitions announced via TalkBack ("Inhale", "Hold", "Exhale"), with countdown

## Constraints

- No microphone required for this feature
- Animation must be smooth (60 fps) even on lower-end devices
- All preset data in the domain layer
- No external audio files — synthesize cues on-device
