# Vibrato Analysis

**Category:** Advanced Feature (v2+)

## Goal

Analyze and visualize the singer's vibrato characteristics to help them develop a consistent, controlled vibrato.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Vibrato rate | Measure the frequency of pitch oscillation (typical vocal vibrato: 4--8 Hz, average ~6.5 Hz) |
| Vibrato extent | Measure the amplitude of pitch oscillation (typical: 50--250 cents, commonly 34--123 cents) |
| Vibrato onset delay | Time from note onset to vibrato initiation |
| Consistency score | How regular and even the vibrato oscillation is over time |
| Visual display | Real-time oscillation waveform showing the vibrato pattern |

## Research-Backed Reference Ranges

| Parameter | Classical Ideal | Typical Range | Unit |
|-----------|----------------|---------------|------|
| Rate | 5.5--6.5 Hz | 4--8 Hz | Hz |
| Extent | +/- 30--50 cents | 50--250 cents (peak-to-peak) | cents |
| Onset delay | 200--500 ms | 100--1000 ms | ms |
| Regularity | > 0.8 periodicity | 0.5--1.0 | ratio |

Different singing styles have different ideals: classical favors consistent 5.5--6.5 Hz; pop/musical theatre may prefer narrower extent; Indian classical uses deliberate pitch oscillation (gamaka) at different rates.

## User Flow

1. User starts the pitch monitor and sings a sustained note with vibrato
2. App detects vibrato presence and switches to vibrato analysis view
3. Display shows:
   - Vibrato rate in Hz
   - Vibrato extent in cents (peak-to-peak)
   - Vibrato onset delay in ms
   - Consistency rating (percentage)
   - A zoomed-in waveform of the pitch oscillation
4. User can practice controlling their vibrato with real-time visual feedback

## Technical Approach

### Hilbert Transform Method (per VAT -- Vibrato Analysis Toolbox)

1. Extract the pitch contour (cents deviation from the target note) from the pitch detection stream
2. Apply the Hilbert transform to the cents-offset signal to obtain the analytic signal
3. Compute the instantaneous frequency (vibrato rate) and instantaneous amplitude (vibrato extent) from the analytic signal
4. Parameterize: extract mean rate, mean extent, and regularity from the instantaneous values

### Alternative: Sliding Window Autocorrelation

1. Take a 1--2 second window of cents-offset data
2. Compute the autocorrelation function
3. The first significant peak after lag 0 gives the vibrato period (rate = 1/period)
4. The amplitude of the original signal gives the extent
5. The sharpness of the autocorrelation peak indicates consistency

### Vibrato vs Instability

- Vibrato is distinguished from instability by its **periodicity** (regularity)
- Compute the ratio of energy in the dominant oscillation component to total pitch variation
- Ratio > 0.6 = vibrato; ratio < 0.4 = instability; in between = developing vibrato
- Tremolo (amplitude oscillation) is distinct from vibrato (pitch oscillation) — analyze pitch contour, not amplitude

### Reference Implementations

| Tool | Language | Method |
|------|----------|--------|
| VAT (Vibrato Analysis Toolbox) | MATLAB | Hilbert transform, AM/FM extraction |
| VibratoScope | Python | High-resolution vibrato analysis |
| Essentia Vibrato algorithm | C++ | Pitch trajectory analysis, outputs rate (Hz) and extent (cents) |

The Essentia approach (pitch trajectory analysis) is the most directly applicable since the app already has a pitch detection stream.

## Design Considerations

- Vibrato analysis as an overlay or mode within the existing pitch monitor
- Visual: a zoomed waveform showing individual oscillation cycles, with rate and extent annotations
- Reference ranges displayed per style mode (classical, pop, etc.)
- AM-FM phase relationship as an advanced metric for voice quality analysis
- Accessible: announce vibrato metrics periodically via TalkBack live region

## Constraints

- Vibrato detection requires a sustained note of at least 1--2 seconds
- Must distinguish vibrato from pitch instability and tremolo
- All analysis in the domain layer (pure Kotlin)
- Minimal additional latency on the pitch detection pipeline
