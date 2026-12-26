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
    val nodeId: String = "",
    val parentId: String? = null,
    val boundsInScreen: ScreenBounds? = null,
    val boundsInParent: ScreenBounds? = null,
    val redacted: Boolean = false,
)

data class InspectionElement(
    val text: String,
    val type: String,
    val clickable: Boolean,
    val sectionTitle: String = "",
    val sectionDescription: String = "",
    val nodeId: String = "",
    val parentId: String? = null,
    val boundsInScreen: ScreenBounds? = null,
    val boundsInParent: ScreenBounds? = null,
    val source: InspectionSource = InspectionSource.ACCESSIBILITY,
    val captureMode: CaptureMode = CaptureMode.USER_TRIGGERED_SCAN,
    val redacted: Boolean = false,
    val sectionId: String? = null,
)

data class InspectionRecord(
    val timestamp: Long,
    val elements: List<InspectionElement>,
)
