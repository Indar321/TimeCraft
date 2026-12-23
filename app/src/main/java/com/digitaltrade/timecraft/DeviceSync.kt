package com.digitaltrade.timecraft

import android.content.Context
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import org.json.JSONObject
import kotlin.coroutines.resume

private const val SYNC_PATH = "/timecraft/snapshot"

object TimeCraftDeviceSync {
    suspend fun connectedDevices(context: Context): List<String> {
        return runCatching {
            Wearable.getNodeClient(context).connectedNodes.awaitNodes().map { it.displayName }
        }.getOrDefault(emptyList())
    }

    suspend fun syncNow(context: Context): Result<Int> = runCatching {
        val prefs = context.getSharedPreferences("timecraft", Context.MODE_PRIVATE)
        val snapshot = JSONObject().apply {
            put("style", prefs.getString("style", "Minimal White"))
            put("accent", prefs.getInt("accent", 0))
            put("faceMode", prefs.getString("faceMode", "Digital"))
            put("seconds", prefs.getBoolean("seconds", true))
            put("date", prefs.getBoolean("date", true))
            put("steps", prefs.getBoolean("steps", true))
            put("heart", prefs.getBoolean("heart", true))
            put("battery", prefs.getBoolean("battery", true))
            put("weather", prefs.getBoolean("weather", false))
            put("profileName", prefs.getString("profileName", ""))
            put("profileEmail", prefs.getString("profileEmail", ""))
            put("bestTrack", prefs.getString("bestTrack", ""))
            put("bestArtist", prefs.getString("bestArtist", ""))
            put("favoriteTrack", prefs.getString("favoriteTrack", ""))
            put("events", org.json.JSONArray(prefs.getStringSet("events", emptySet())?.toList() ?: emptyList<String>()))
            put("workouts", org.json.JSONArray(prefs.getStringSet("workouts", emptySet())?.toList() ?: emptyList<String>()))
        }
        val request = com.google.android.gms.wearable.PutDataMapRequest.create(SYNC_PATH).apply {
            dataMap.putString("snapshot", snapshot.toString())
            dataMap.putLong("updatedAt", System.currentTimeMillis())
        }.asPutDataRequest().setUrgent()
        Wearable.getDataClient(context).putDataItem(request).awaitSync()
        Wearable.getNodeClient(context).connectedNodes.awaitNodes().size
    }
}

class TimeCraftDataListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        dataEvents.forEach { event ->
            if (event.type != DataEvent.TYPE_CHANGED || event.dataItem.uri.path != SYNC_PATH) return@forEach
            val raw = DataMapItem.fromDataItem(event.dataItem).dataMap.getString("snapshot") ?: return@forEach
            runCatching {
                val json = JSONObject(raw)
                val prefs = getSharedPreferences("timecraft", Context.MODE_PRIVATE)
                prefs.edit().apply {
                    putString("style", json.optString("style", "Minimal White"))
                    putInt("accent", json.optInt("accent", 0).coerceIn(0, 5))
                    putString("faceMode", json.optString("faceMode", "Digital"))
                    putBoolean("seconds", json.optBoolean("seconds", true))
                    putBoolean("date", json.optBoolean("date", true))
                    putBoolean("steps", json.optBoolean("steps", true))
                    putBoolean("heart", json.optBoolean("heart", true))
                    putBoolean("battery", json.optBoolean("battery", true))
                    putBoolean("weather", json.optBoolean("weather", false))
                    putString("profileName", json.optString("profileName", ""))
                    putString("profileEmail", json.optString("profileEmail", ""))
                    putString("bestTrack", json.optString("bestTrack", ""))
                    putString("bestArtist", json.optString("bestArtist", ""))
                    putString("favoriteTrack", json.optString("favoriteTrack", ""))
                    putStringSet("events", jsonArrayToSet(json.optJSONArray("events")))
                    putStringSet("workouts", jsonArrayToSet(json.optJSONArray("workouts")))
                    apply()
                }
            }
        }
    }

    private fun jsonArrayToSet(array: org.json.JSONArray?): Set<String> =
        buildSet { if (array != null) for (i in 0 until array.length()) add(array.optString(i)) }
}

private suspend fun com.google.android.gms.tasks.Task<List<com.google.android.gms.wearable.Node>>.awaitNodes():
    List<com.google.android.gms.wearable.Node> = kotlinx.coroutines.suspendCancellableCoroutine { cont ->
    addOnSuccessListener { if (cont.isActive) cont.resume(it) }
    addOnFailureListener { if (cont.isActive) cont.resumeWith(Result.failure(it)) }
}

private suspend fun com.google.android.gms.tasks.Task<*>.awaitSync(): Unit =
    kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        addOnSuccessListener { if (cont.isActive) cont.resume(Unit) }
        addOnFailureListener { if (cont.isActive) cont.resumeWith(Result.failure(it)) }
    }
