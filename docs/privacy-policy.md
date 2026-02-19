# Singer Companion — Privacy Policy

Last updated: February 20, 2026

## Overview

Singer Companion is a free, open-source singing pitch feedback app.
Your privacy is important to us. This policy explains what data the app
accesses and how it is handled.

## Data We Do Not Collect

Singer Companion does **not**:

- Collect, store, or transmit any personal information
- Use analytics, tracking, or advertising SDKs
- Require an account or login
- Send any data to external servers (the app works fully offline)

## Microphone Access (RECORD_AUDIO)

The app requests microphone access for real-time **pitch detection**.
When you tap Start, the app listens to audio from your device's microphone
to detect the pitch, chords, and arpeggios of your singing in real time.

- Audio is processed **entirely on your device** and is never recorded, saved, or transmitted.
- Audio data is discarded immediately after pitch detection; no audio buffers are retained.
- The microphone is only active while the pitch monitor is running. It stops as soon as you tap Stop or leave the app.
- If you deny microphone permission, the app will prompt you to grant it, as pitch detection is the core feature.

## Local Storage

Preferences (theme, A4 reference frequency, noise gate sensitivity, solfege mode) are stored
locally on your device using Android's standard SharedPreferences. This data stays on your
device and is never transmitted.

## Children's Privacy

The app does not knowingly collect any information from children. It contains no
ads, in-app purchases, or social features.

## Changes to This Policy

If this policy is updated, the new version will be posted on this website with
an updated date. Continued use of the app after changes constitutes acceptance
of the revised policy.

## Contact

If you have questions about this privacy policy, please open an issue on the
project's GitHub repository.
