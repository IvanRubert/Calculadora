package com.example.calculadora.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis()
)

class HistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences("calculadora_history", Context.MODE_PRIVATE)
    val entries = mutableStateListOf<HistoryEntry>()

    init {
        load()
    }

    fun add(expression: String, result: String) {
        entries.add(0, HistoryEntry(expression, result))
        if (entries.size > 300) entries.removeAt(entries.lastIndex)
        save()
    }

    fun remove(entry: HistoryEntry) {
        entries.remove(entry)
        save()
    }

    fun clear() {
        entries.clear()
        save()
    }

    private fun load() {
        val raw = prefs.getString(KEY, null) ?: return
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                entries.add(
                    HistoryEntry(
                        expression = obj.optString("expression"),
                        result = obj.optString("result"),
                        timestamp = obj.optLong("timestamp")
                    )
                )
            }
        }
    }

    private fun save() {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("expression", entry.expression)
                    .put("result", entry.result)
                    .put("timestamp", entry.timestamp)
            )
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "entries"
    }
}
