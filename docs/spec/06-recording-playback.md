# Recording & Playback

**Category:** Advanced Feature (v2+)

## Goal

Let singers record practice sessions and review them with pitch data overlaid, enabling self-assessment and comparison between takes.

## Key Capabilities

| Capability | Description |
|------------|-------------|
| Record session | Capture audio from the microphone during a pitch monitoring session |
| Pitch overlay | Store pitch data alongside the audio for synchronized playback visualization |
| Playback with graph | Play back recorded audio while displaying the pitch graph in real time |
| Compare takes | View two recordings side by side to track improvement |

## User Flow

1. User starts the pitch monitor and taps a Record button
2. App captures audio and pitch data simultaneously
3. User stops recording; session is saved locally
4. User can browse saved recordings and tap to play back
5. During playback, the pitch graph scrolls in sync with the audio
6. Optional: user selects two recordings to compare visually

## Storage Format

### Audio

| Format | Size (per min, 44.1 kHz mono) | Quality | Use Case |
|--------|-------------------------------|---------|----------|
| WAV (PCM 16-bit) | ~5.3 MB | Lossless | Default for accuracy |
| AAC (128 kbps) | ~1 MB | Near-lossless | Storage-constrained users |

Recommend WAV as default for lossless quality; offer AAC compression as a setting for users with limited storage.

### Pitch Data

Store pitch data as a parallel time-series file (JSON or binary):

| Field | Type | Description |
|-------|------|-------------|
| timestamp_ms | Long | Milliseconds from recording start |
| frequency_hz | Float | Detected pitch frequency (0 if unvoiced) |
| note | String | Nearest note name (e.g., "A4") |
| cents_offset | Float | Deviation from nearest note in cents |
| chord | String? | Detected chord (if any) |
| rms | Float | Signal amplitude for volume visualization |

At ~43 Hz pitch update rate, this produces ~2,580 records per minute (~50 KB as compressed JSON).

## Design Considerations

- Audio stored in app-internal storage (`Context.filesDir`) to avoid permission requirements
- Recording list screen with date, duration, and a mini pitch graph preview (rendered from stored pitch data)
- Playback should use MediaPlayer or ExoPlayer for reliable audio rendering
- Compare view: two pitch graphs stacked vertically with aligned timelines, with difference highlighting (green = improved, red = worse)
- Accessible: recording list items must be navigable and described by TalkBack (announce date, duration, accuracy score)

## Constraints

- Storage management: warn when recordings exceed a threshold (e.g., 500 MB); offer bulk delete of old recordings
- Storage estimate: a 5-minute WAV recording + pitch data = ~27 MB; ~500 MB allows ~90 recordings
- No cloud storage — all recordings stay on-device
- Recording must not degrade real-time pitch detection performance
- Audio file format must be playable without additional codecs
