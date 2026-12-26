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
        records +=
            InspectionRecord(
                System.currentTimeMillis(),
                elements.map(RedactionGate::redactElement),
            )
        persist(records.takeLast(MAX_RECORDS))
    }

    fun load(): List<InspectionRecord> {
        val stored = preferences.getString(KEY_HISTORY, "[]") ?: "[]"
        val json = runCatching { JSONArray(stored) }.getOrElse { JSONArray() }
        val records =
            (0 until json.length()).mapNotNull { index ->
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
                            nodeId = element.optString("nodeId", ""),
                            parentId = element.optString("parentId").takeIf { it.isNotBlank() && it != "null" },
                            boundsInScreen = element.optJSONArray("boundsInScreen").toScreenBounds(),
                            boundsInParent = element.optJSONArray("boundsInParent").toScreenBounds(),
                            source =
                                runCatching {
                                    InspectionSource.valueOf(
                                        element.optString("source", InspectionSource.ACCESSIBILITY.name),
                                    )
                                }.getOrDefault(InspectionSource.ACCESSIBILITY),
                            captureMode =
                                runCatching {
                                    CaptureMode.valueOf(
                                        element.optString("captureMode", CaptureMode.USER_TRIGGERED_SCAN.name),
                                    )
                                }.getOrDefault(CaptureMode.USER_TRIGGERED_SCAN),
                            redacted = element.optBoolean("redacted", false),
                            sectionId = element.optString("sectionId").takeIf { it.isNotBlank() && it != "null" },
                        )
                    }
                InspectionRecord(record.optLong("timestamp"), elements)
            }
        val safeRecords =
            records.map { record ->
                record.copy(elements = record.elements.map(RedactionGate::redactElement))
            }
        if (safeRecords != records) {
            persist(safeRecords.takeLast(MAX_RECORDS))
        }
        return safeRecords
    }

    fun setStatus(status: String) {
        preferences.edit().putString(KEY_STATUS, status.take(MAX_STATUS_LENGTH)).apply()
    }

    fun status(): String = preferences.getString(KEY_STATUS, "لم يبدأ أي فحص بعد") ?: "لم يبدأ أي فحص بعد"

    fun clear() {
        preferences.edit().clear().apply()
    }

    private fun persist(records: List<InspectionRecord>) {
        val json =
            JSONArray().apply {
                records.forEach { record ->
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
                                                put("nodeId", element.nodeId)
                                                put("parentId", element.parentId ?: JSONObject.NULL)
                                                put("boundsInScreen", element.boundsInScreen.toJson())
                                                put("boundsInParent", element.boundsInParent.toJson())
                                                put("source", element.source.name)
                                                put("captureMode", element.captureMode.name)
                                                put("redacted", element.redacted)
                                                put("sectionId", element.sectionId ?: JSONObject.NULL)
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

    private fun ScreenBounds?.toJson(): JSONArray? =
        this?.let {
            JSONArray()
                .put(left)
                .put(top)
                .put(right)
                .put(bottom)
        }

    private fun JSONArray?.toScreenBounds(): ScreenBounds? {
        if (this == null || length() != BOUNDS_VALUE_COUNT) return null
        return ScreenBounds(
            optInt(BOUNDS_LEFT_INDEX),
            optInt(BOUNDS_TOP_INDEX),
            optInt(BOUNDS_RIGHT_INDEX),
            optInt(BOUNDS_BOTTOM_INDEX),
        )
    }

    companion object {
        const val PREFERENCES_NAME = "miniapp_ai_local_inspections"
        private const val KEY_HISTORY = "history"
        private const val KEY_STATUS = "status"
        const val MAX_RECORDS = 20
        private const val MAX_STATUS_LENGTH = 160
        private const val BOUNDS_VALUE_COUNT = 4
        private const val BOUNDS_LEFT_INDEX = 0
        private const val BOUNDS_TOP_INDEX = 1
        private const val BOUNDS_RIGHT_INDEX = 2
        private const val BOUNDS_BOTTOM_INDEX = 3
    }
}
