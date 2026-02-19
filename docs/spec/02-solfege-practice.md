# Solfege Practice Mode

**Category:** Core Feature (MVP)

## Goal

Help singers internalize scale degrees through structured solfege exercises with real-time pitch evaluation.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Fixed Do / Movable Do toggle | Fixed Do: C is always Do. Movable Do: the tonic of the current key is Do |
| Scale playback | Play back scales (major, natural minor, harmonic minor, melodic minor, modes) as reference |
| Accuracy evaluation | User sings each degree; app evaluates pitch accuracy in real time |
| Custom key selection | Practice in any key from C to B (with sharps and flats) |
| Visual scale ladder | Display a vertical or horizontal ladder showing scale degrees, highlighting the current target |

## User Flow

1. User selects a key and scale type
2. App displays the scale ladder with solfege labels
3. App plays the first note as a reference tone
4. User sings the note; app shows real-time pitch and whether they are on target
5. User advances to the next degree (manually or automatically on success)
6. Session summary shows accuracy per degree

## Pedagogical Background

- **Fixed Do** develops absolute pitch awareness — C is always Do regardless of key. Common in France, Italy, and much of continental Europe.
- **Movable Do** develops relative pitch and functional harmony awareness — the tonic of the current key is always Do. Common in the UK, US, and Kodaly-based education.
- Ideally the app supports both systems so users can choose based on their training tradition.

### Training Methods

Two proven ear-training techniques from solfege pedagogy:

1. **Pitch recognition exercises** — Listen to a note, name the matching solfege syllable. Builds automatic association between sound and syllable.
2. **Melodic dictation** — Listen to a short melody, transcribe it using solfege. Develops interval recognition and melodic memory.

### Chromatic Syllables

Offer both chromatic and diatonic syllable sets:

| Degree | Diatonic | Chromatic (sharp) | Chromatic (flat) |
|--------|----------|-------------------|------------------|
| 1 | Do | Do | Do |
| #1/b2 | — | Di | Ra |
| 2 | Re | Re | Re |
| #2/b3 | — | Ri | Me |
| 3 | Mi | Mi | Mi |
| 4 | Fa | Fa | Fa |
| #4/b5 | — | Fi | Se |
| 5 | Sol | Sol | Sol |
| #5/b6 | — | Si | Le |
| 6 | La | La | La |
| #6/b7 | — | Li | Te |
| 7 | Ti | Ti | Ti |

Chromatic syllables are recommended for advanced users; diatonic-only mode is simpler for beginners.

## Design Considerations

- The scale ladder should be accessible via TalkBack (announce current degree and accuracy)
- Reference tones should use a clean synth sound (sine wave or soft piano) generated on-device
- Movable Do should shift all labels relative to the selected tonic
- "Listen first, then sing" mode for beginners: app plays the tonic or full scale before the user attempts each degree
- Allow tonic/scale playback while the user sings for on-the-fly pitch adjustment (per Singalong Solfege model)
- Support multiple clefs conceptually (treble default, optional bass for lower voices)

## Competitive Reference

| App | Platform | Key Features |
|-----|----------|-------------|
| Singalong Solfege | iOS | Fixed/movable Do, chromatic syllables, pitch gauge, scale playback during singing |
| Solfege Practice | Web | Structured lessons from syllable recognition to melodic dictation |
| EarMaster | iOS/Android | 4000+ exercises, adaptive difficulty, call-response "Call of the Notes" |

## Constraints

- No network dependencies — all audio synthesis and evaluation on-device
- Scale definitions must be in the domain layer (no Android imports)
- Reference tone generation must not conflict with microphone capture
