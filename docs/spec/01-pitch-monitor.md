# Real-Time Pitch Monitor

**Category:** Core Feature (MVP)

## Goal

Provide singers with immediate, continuous visual feedback on their pitch so they can self-correct in real time.

## Status

Partially implemented. The current app already has a pitch monitor with note detection, pitch visualization, chord detection, and arpeggio detection.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Live pitch detection | Display the current note name and frequency as the user sings |
| Visual pitch graph | Real-time scrolling graph showing pitch over time (tuner + waveform style) |
| Sharp/flat indicator | Clearly highlight whether the singer is in tune, sharp, or flat relative to the target note |
| Adjustable concert pitch | Allow changing the A4 reference (default 440 Hz, common alternatives: 432, 442 Hz) |
| Solfege / letter toggle | Support both solfege names (Do, Re, Mi) and letter names (C, D, E) |

## Algorithm Comparison

| Algorithm | Accuracy | Type | Notes |
|-----------|----------|------|-------|
| YIN | 0.749 +/- 0.269 | Signal processing | Lightweight, no dependencies, current choice |
| pYIN | 0.888 +/- 0.047 | Probabilistic YIN | Better accuracy via HMM smoothing |
| CREPE | 0.886 +/- 0.059 | Deep learning (CNN) | Operates on raw waveform, requires TensorFlow/ONNX |
| SPICE | 0.889 +/- 0.046 | Self-supervised DL | Google Research, strong accuracy |

The current app uses YIN with an optional ONNX-based neural supervisor (SwiftF0) for enhanced accuracy. YIN remains the primary algorithm due to its low computational cost and zero external dependencies.

## Current Implementation

- YIN algorithm (pure Kotlin, FFT-based) for pitch detection, range 65--1100 Hz
  - Cumulative mean normalized difference function for periodicity estimation
  - Absolute threshold of 0.1 to filter non-periodic signals
  - Parabolic interpolation on discrete autocorrelation for sub-sample accuracy
- Optional ONNX Runtime neural pitch supervisor (SwiftF0)
- AudioRecord at 44.1 kHz, PCM 16-bit mono, 4096-sample frames with 75% overlap
  - 4096 samples at 44.1 kHz = ~93 ms per frame, within the 100 ms latency target
  - 75% overlap means a new result every ~23 ms, giving ~43 Hz update rate
- Chord detection via FFT -> chromagram -> interval matching
- Arpeggio detection via 3-second sliding window

## Evaluation Metrics

Standard pitch evaluation follows the mir_eval melody framework:

| Metric | Definition |
|--------|------------|
| Raw Pitch Accuracy | Proportion of voiced frames within 50 cents (half semitone) of reference |
| Raw Chroma Accuracy | Octave-independent pitch comparison |
| Voicing Detection | Correctly identifying when a pitch is present vs silence |
| Overall Accuracy | Combined voicing + pitch accuracy |

Professional singers typically maintain deviations within 15--20 cents of the target pitch. Amateur singers range 20--50 cents. Non-musicians often exceed 50 cents. These thresholds inform the sharp/flat indicator calibration.

## Enhancements Needed

- Improved sharp/flat visual indicator (cents offset bar or gauge)
- Smoother pitch graph rendering
- Target note mode (show a reference line on the graph)
- Consider pYIN upgrade path for probabilistic smoothing without neural overhead

## Constraints

- All processing must remain on-device (no network calls)
- Pitch detection latency should stay below 100 ms for real-time feel
- Must work with the existing audio capture engine (44.1 kHz PCM)
- Buffer size (4096 samples) sets a floor on detectable frequency: ~10.8 Hz (well below the 65 Hz minimum)
