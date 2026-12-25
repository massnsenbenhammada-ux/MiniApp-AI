package com.massnsenbenhammada.minappai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class InspectionStore(
    context: Context,
) {
    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun append(elements: List<InspectionElement>) {
        val records = load().toMutableList()
        records += InspectionRecord(System.currentTimeMillis(), elements)
        val boundedRecords = records.takeLast(MAX_RECORDS)
        val json =
            JSONArray().apply {
                boundedRecords.forEach { record ->
                    put(
                        JSONObject().apply {
                            put("timestamp", record.timestamp)
                            put(
                                "elements",
                                JSONArray().apply {
                                    record.elements.forEach { element ->
                                        put(
                                            JSONObject().apply {
                                                put("text", element.text)
                                                put("type", element.type)
                                                put("clickable", element.clickable)
                                                put("sectionTitle", element.sectionTitle)
                                                put("sectionDescription", element.sectionDescription)
                                            },
                                        )
                                    }
                                },
                            )
                        },
                    )
                }
            }
        preferences.edit().putString(KEY_HISTORY, json.toString()).apply()
    }

    fun load(): List<InspectionRecord> {
        val stored = preferences.getString(KEY_HISTORY, "[]") ?: "[]"
        val json = runCatching { JSONArray(stored) }.getOrElse { JSONArray() }
        return (0 until json.length()).mapNotNull { index ->
            val record = json.optJSONObject(index) ?: return@mapNotNull null
            val elementsJson = record.optJSONArray("elements") ?: JSONArray()
            val elements =
                (0 until elementsJson.length()).mapNotNull { elementIndex ->
                    val element = elementsJson.optJSONObject(elementIndex) ?: return@mapNotNull null
                    val text =
                        element.optString("text").takeIf(String::isNotBlank)
                            ?: return@mapNotNull null
                    InspectionElement(
                        text = text,
                        type = element.optString("type", "unknown"),
                        clickable = element.optBoolean("clickable", false),
                        sectionTitle = element.optString("sectionTitle", ""),
                        sectionDescription = element.optString("sectionDescription", ""),
                    )
                }
            InspectionRecord(record.optLong("timestamp"), elements)
        }
    }

    fun setStatus(status: String) {
        preferences.edit().putString(KEY_STATUS, status.take(MAX_STATUS_LENGTH)).apply()
    }

    fun status(): String = preferences.getString(KEY_STATUS, "لم يبدأ أي فحص بعد") ?: "لم يبدأ أي فحص بعد"

    fun clear() {
        preferences.edit().clear().apply()
    }

    companion object {
        const val PREFERENCES_NAME = "miniapp_ai_local_inspections"
        private const val KEY_HISTORY = "history"
        private const val KEY_STATUS = "status"
        const val MAX_RECORDS = 20
        private const val MAX_STATUS_LENGTH = 160
    }
}
