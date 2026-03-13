package com.heartbeat.app.audio

object AudioConfig {
    const val SAMPLE_RATE = 44100
    const val DOWNSAMPLE_FACTOR = 10
    const val DOWNSAMPLED_RATE = SAMPLE_RATE / DOWNSAMPLE_FACTOR // 4410 Hz
    const val BUFFER_SIZE_SAMPLES = 2048

    // Analysis window: 4 seconds of downsampled data for autocorrelation
    const val ANALYSIS_WINDOW_SEC = 4.0
    const val ANALYSIS_WINDOW_SAMPLES = (ANALYSIS_WINDOW_SEC * DOWNSAMPLED_RATE).toInt()

    // How often to re-run analysis (every ~0.3 seconds)
    const val ANALYSIS_INTERVAL_SAMPLES = (0.3 * DOWNSAMPLED_RATE).toInt()

    // BPM range
    const val MIN_BPM = 40
    const val MAX_BPM = 180

    // Autocorrelation lag range (in samples at DOWNSAMPLED_RATE)
    // lag = DOWNSAMPLED_RATE * 60 / BPM
    val MIN_LAG = (DOWNSAMPLED_RATE * 60.0 / MAX_BPM).toInt()  // ~1470 samples for 180bpm
    val MAX_LAG = (DOWNSAMPLED_RATE * 60.0 / MIN_BPM).toInt()  // ~6615 samples for 40bpm

    // Beat template display
    const val BEAT_TEMPLATE_POINTS = 200

    // Warmup: let filters settle for 1 second
    const val WARMUP_SAMPLES = (1.0 * DOWNSAMPLED_RATE).toInt()
}
