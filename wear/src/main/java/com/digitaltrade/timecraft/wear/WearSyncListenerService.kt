package com.digitaltrade.timecraft.wear

import android.content.Context
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import org.json.JSONObject

class WearSyncListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        dataEvents.forEach { event ->
            if (event.type != DataEvent.TYPE_CHANGED || event.dataItem.uri.path != "/timecraft/snapshot") return@forEach
            val raw = DataMapItem.fromDataItem(event.dataItem).dataMap.getString("snapshot") ?: return@forEach
            runCatching {
                val json = JSONObject(raw)
                getSharedPreferences("timecraft", Context.MODE_PRIVATE).edit()
                    .putString("style", json.optString("style", "Retro LCD"))
                    .putInt("accent", json.optInt("accent", 0))
                    .putString("faceMode", json.optString("faceMode", "Digital"))
                    .putBoolean("seconds", json.optBoolean("seconds", true))
                    .putBoolean("date", json.optBoolean("date", true))
                    .putBoolean("steps", json.optBoolean("steps", true))
                    .putBoolean("heart", json.optBoolean("heart", true))
                    .putBoolean("battery", json.optBoolean("battery", true))
                    .apply()
            }
        }
    }
}
