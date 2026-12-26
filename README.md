# Noise Check – Sound Meter

A minimal, **ad-free**, privacy-first Android sound level meter. *Know your noise.*

- Live decibel reading (approximate SPL) with a plain-language label ("Quiet", "Loud"…).
- **Low** / **Avg** / **High** readouts since the last reset.
- Rolling line graph with dB axis, dashed 70/85 threshold lines, and green / orange / red
  hearing-safety zones (green < 70 dB, orange 70–85 dB, red > 85 dB).
- **Calibration** trim (±20 dB) to match a known meter — persisted across launches.
- **Fast / Slow** response smoothing and a **keep-screen-awake** option.
- **"How loud is this?"** reference sheet of everyday sound levels.
- Start / Pause and Reset controls; light & dark theme.

## Privacy by design
The app declares **only** the `RECORD_AUDIO` permission and **no `INTERNET` permission**.
It is therefore structurally incapable of showing ads or sending any data off the device —
all audio is analysed on-device and never stored.

## Tech
- Kotlin + Jetpack Compose (Material 3)
- `AudioRecord` for microphone capture; RMS → dB conversion
- min SDK 24, target SDK 35

## Build
```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

## Note on accuracy
Phone microphones are not calibrated instruments; readings are ballpark estimates. They assume
the microphone level Android recommends to phone makers (90 dB SPL = RMS 2500, Compatibility
Definition 5.4.2) and top out around 110 dB. Use the calibration setting to match a known meter.

## License
Copyright (C) 2026 Abhishek Deshpande

Noise Check is free software, licensed under the [GNU General Public License](LICENSE),
version 3 or (at your option) any later version (`GPL-3.0-or-later`).
