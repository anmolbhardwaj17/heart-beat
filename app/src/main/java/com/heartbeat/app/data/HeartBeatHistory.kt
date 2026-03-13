package com.heartbeat.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class HeartBeatRecord(
    val bpm: Int,
    val minBpm: Int = 0,
    val maxBpm: Int = 0,
    val avgBpm: Int = 0,
    val confidence: Float,
    val zone: String,
    val durationSeconds: Int,
    val readingCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

class HeartBeatHistoryStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("heartbeat_history", Context.MODE_PRIVATE)

    fun save(record: HeartBeatRecord) {
        val records = loadAll().toMutableList()
        records.add(0, record)
        val trimmed = records.take(50)
        val json = JSONArray()
        for (r in trimmed) {
            json.put(r.toJson())
        }
        prefs.edit().putString("records", json.toString()).apply()
    }

    fun loadAll(): List<HeartBeatRecord> {
        val raw = prefs.getString("records", null) ?: return emptyList()
        return try {
            val json = JSONArray(raw)
            (0 until json.length()).map { i ->
                val obj = json.getJSONObject(i)
                HeartBeatRecord(
                    bpm = obj.getInt("bpm"),
                    minBpm = obj.optInt("minBpm", obj.getInt("bpm")),
                    maxBpm = obj.optInt("maxBpm", obj.getInt("bpm")),
                    avgBpm = obj.optInt("avgBpm", obj.getInt("bpm")),
                    confidence = obj.getDouble("confidence").toFloat(),
                    zone = obj.getString("zone"),
                    durationSeconds = obj.optInt("durationSeconds", 0),
                    readingCount = obj.optInt("readingCount", 0),
                    timestamp = obj.getLong("timestamp")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun deleteAt(index: Int) {
        val records = loadAll().toMutableList()
        if (index in records.indices) {
            records.removeAt(index)
            val json = JSONArray()
            for (r in records) {
                json.put(r.toJson())
            }
            prefs.edit().putString("records", json.toString()).apply()
        }
    }

    fun clear() {
        prefs.edit().remove("records").apply()
    }

    private fun HeartBeatRecord.toJson() = JSONObject().apply {
        put("bpm", bpm)
        put("minBpm", minBpm)
        put("maxBpm", maxBpm)
        put("avgBpm", avgBpm)
        put("confidence", confidence.toDouble())
        put("zone", zone)
        put("durationSeconds", durationSeconds)
        put("readingCount", readingCount)
        put("timestamp", timestamp)
    }
}
