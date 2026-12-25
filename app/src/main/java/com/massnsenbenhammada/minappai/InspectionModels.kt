package com.massnsenbenhammada.minappai

data class AccessibilityNodeSnapshot(
    val className: String,
    val text: String? = null,
    val contentDescription: String? = null,
    val viewIdResourceName: String? = null,
    val editable: Boolean = false,
    val password: Boolean = false,
    val clickable: Boolean = false,
    val sensitive: Boolean = false,
    val children: List<AccessibilityNodeSnapshot> = emptyList(),
)

data class InspectionElement(
    val text: String,
    val type: String,
    val clickable: Boolean,
    val sectionTitle: String = "",
    val sectionDescription: String = "",
)

data class InspectionRecord(
    val timestamp: Long,
    val elements: List<InspectionElement>,
)
