# Style Modes

**Category:** Differentiating Feature

## Goal

Adapt the app's feedback, exercises, and terminology to match different singing traditions and genres.

## Key Capabilities

| Mode | Adaptations |
|------|-------------|
| Classical | Standard notation, vibrato emphasis, wider dynamic range expectations |
| Musical Theatre | Belt range awareness, pitch accuracy focus, mixed voice register feedback |
| Pop | Pitch correction reference, contemporary vocal techniques, narrower vibrato tolerance |
| Indian Classical | Sa Re Ga Ma Pa Dha Ni notation, raga-aware scale definitions, gamakas (ornament) awareness |
| Jazz Scat | Chromatic pitch tolerance, interval-based feedback, swing rhythm awareness |

## User Flow

1. User selects a style mode from Settings or a mode picker
2. All screens adapt:
   - Note names switch to the appropriate system (letter, solfege, Sa-Re-Ga-Ma)
   - Exercise content matches the tradition (e.g., raga patterns for Indian classical)
   - Feedback thresholds adjust (e.g., wider vibrato tolerance for classical, tighter pitch for pop)
3. Mode persists across sessions until changed

## Indian Classical Detail

### Notation System

| Western | Sargam (Sa Re Ga Ma) |
|---------|---------------------|
| C | Sa |
| D | Re (Ri in Carnatic) |
| E | Ga |
| F | Ma |
| G | Pa |
| A | Dha |
| B | Ni |

Each note (except Sa and Pa) has two variants: shuddha (natural) and komal/tivra (flat/sharp), giving 12 chromatic swaras.

### Raga System

- **Carnatic:** 72 Melakarta (parent) ragas, each with Arohana (ascending) and Avarohana (descending) note sequences. Hundreds of Janya (derived) ragas.
- **Hindustani:** 10 Thaat (parent scales), with ragas derived from them.
- Start with common ragas: Yaman, Bhairav, Kafi, Bhimpalasi (Hindustani); Mayamalavagowla, Shankarabharanam, Kalyani (Carnatic).

### Gamakas (Ornamentation)

Carnatic music employs at least 15 types of gamaka. Key types for the app:

| Gamaka | Description | Relevance |
|--------|-------------|-----------|
| Kampita | Oscillation around a note | Most common; essential for ragas like Nayaki, Sahana |
| Jaru | Slide from one note to another | Equivalent to Hindustani meend |
| Sphurita | Touch of adjacent note and return | Grace note effect |
| Pratyahata | Bounce from a note | Percussive ornament |

Hindustani equivalents: kan-swar (grace notes), meend (smooth glides between notes), khatka (single note performed as a cluster of rapid notes), murki (complex ornamental figure).

Some ragas depend heavily on specific gamakas — the app should flag when a raga has required ornaments.

### Competitive Reference

| App | Platform | Features |
|-----|----------|----------|
| Raga App | iOS/Android | 950+ ragas, Arohana/Avarohana playback, chord comparison |
| Carnatic Raga | iOS | 950+ Melakarta and Janya ragas, keyboard interface, practice lessons |

## Jazz Scat Mode Detail

- Wider chromatic pitch tolerance (blues notes, bent notes are intentional)
- Swing rhythm awareness: triplet-based subdivisions rather than straight eighths
- Common scat syllables: "doo", "bee", "bop", "dah", "dee", "dwee", "ba"
- Interval-based exercises emphasizing bebop patterns (chromatic approach notes, enclosures)
- Scale focus: bebop scales, blues scale, altered scale

## Design Considerations

- Style mode as a top-level setting stored in SharedPreferences
- Each mode defines: notation system, scale/pattern catalog, feedback thresholds, terminology, and ornament awareness
- Mode definitions in the domain layer as sealed classes or enums
- Feedback thresholds per mode: classical allows wider vibrato (+/- 50 cents), pop expects tighter pitch (+/- 15 cents), Indian classical expects deliberate ornamental pitch movement
- Accessible: mode name and current adaptations announced via TalkBack

## Constraints

- No copyrighted musical content
- Raga and mode definitions must be accurate — reference Carnatic Raga database and Hindustani music theory texts
- All mode data in the domain layer, no Android imports
- UI text must adapt dynamically based on the selected mode
