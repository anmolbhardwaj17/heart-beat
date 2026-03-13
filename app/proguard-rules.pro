# HeartBeat ProGuard rules

# Keep data classes used with JSON serialization
-keepclassmembers class com.heartbeat.app.data.HeartBeatRecord { *; }

# Coroutines
-dontwarn kotlinx.coroutines.**

# Compose
-dontwarn androidx.compose.**
