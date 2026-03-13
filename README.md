<p align="center">
  <img src=".github/banner.png" alt="HeartBeat Banner" width="100%">
</p>

<p align="center">
  <b>Real-time heartbeat detection using your phone's microphone.</b><br>
  Place, listen, measure.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=flat-square" alt="Platform">
  <img src="https://img.shields.io/badge/Min%20SDK-26-blue?style=flat-square" alt="Min SDK">
  <img src="https://img.shields.io/badge/Kotlin-1.9-purple?style=flat-square" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material3-teal?style=flat-square" alt="Compose">
</p>

---

## How It Works

HeartBeat captures audio from the device microphone placed against your chest and uses digital signal processing to detect your heart rate in real-time.

1. **Audio Capture** — Records at 44.1kHz, downsampled to 4.41kHz for analysis
2. **Signal Processing** — Butterworth bandpass filter (15–120 Hz) isolates heart sounds
3. **Beat Detection** — Autocorrelation analysis over a 4-second window finds the dominant heartbeat frequency
4. **Display** — BPM, confidence, waveform visualization, and heart rate zone classification update every ~300ms

## Features

- Real-time BPM detection (40–180 BPM range)
- Live waveform visualization of beat patterns
- Signal quality indicator (Locked / Searching / Listening)
- Heart rate zone classification (Resting, Normal, Elevated, Active, Intense)
- Beat interval and confidence metrics
- No internet required — all processing happens on-device

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM with StateFlow |
| Audio | Android AudioRecord API (44.1kHz) |
| Signal Processing | Butterworth IIR filters, autocorrelation |
| Language | Kotlin |
| Min SDK | 26 (Android 8.0) |

## Getting Started

```bash
# Clone the repository
git clone https://github.com/anthropics/heart-beat.git

# Open in Android Studio and run on a physical device
# (Microphone access requires a real device, not an emulator)
```

### Permissions

The app requires:
- `RECORD_AUDIO` — to capture audio from the microphone
- `android.hardware.microphone` — hardware feature requirement

## Usage

1. Open the app and tap **Start Listening**
2. Place your phone's microphone flat against your chest (left side works best)
3. Stay still and breathe normally
4. Wait for the signal to lock — BPM will appear within a few seconds
5. The confidence indicator shows how reliable the reading is

## Project Structure

```
app/src/main/java/com/heartbeat/app/
├── MainActivity.kt              # Entry point
├── HeartBeatApplication.kt      # Application class
├── audio/
│   ├── AudioCaptureService.kt   # Microphone input handling
│   ├── AudioConfig.kt           # Audio parameters & constants
│   ├── SignalProcessor.kt       # Filter pipeline & envelope detection
│   ├── ButterworthFilter.kt     # IIR biquad filter implementation
│   └── HeartBeatAnalyzer.kt     # Autocorrelation-based BPM detection
├── viewmodel/
│   └── HeartBeatViewModel.kt    # State management (MVVM)
└── ui/
    ├── screens/
    │   └── HeartBeatScreen.kt   # Main Compose screen
    ├── components/
    │   └── WaveformView.kt      # Canvas waveform visualization
    └── theme/
        ├── Color.kt             # Color palette
        ├── Type.kt              # Typography system
        └── Theme.kt             # Compose theme
```

## License

This project is open source. See [LICENSE](LICENSE) for details.
