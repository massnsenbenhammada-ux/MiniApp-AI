package com.massnsenbenhammada.minappai

import android.app.Activity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.massnsenbenhammada.minappai.core.FoundationStatus
import java.text.DateFormat
import java.util.Date

internal data class MainActivityViews(
    val root: ScrollView,
    val status: TextView,
    val history: TextView,
)

internal object MainActivityLayout {
    fun create(
        activity: Activity,
        onRequestNotificationPermission: () -> Unit,
        onOpenAccessibilitySettings: () -> Unit,
        onClearHistory: () -> Unit,
        onCopyAllResults: () -> Unit,
    ): MainActivityViews {
        val status = createStatusView(activity)
        val history = createHistoryView(activity)
        val content =
            createContent(
                activity,
                status,
                history,
                onRequestNotificationPermission,
                onOpenAccessibilitySettings,
                onClearHistory,
                onCopyAllResults,
            )
        return MainActivityViews(createScrollView(activity, content), status, history)
    }

    private fun createStatusView(activity: Activity) =
        TextView(activity).apply {
            text = FoundationStatus.MESSAGE
            textSize = STATUS_TEXT_SIZE_SP
            tag = "foundation-status"
        }

    private fun createHistoryView(activity: Activity) =
        TextView(activity).apply {
            textSize = HISTORY_TEXT_SIZE_SP
            setPadding(0, HISTORY_TOP_PADDING_PX, 0, 0)
        }

    private fun createContent(
        activity: Activity,
        status: TextView,
        history: TextView,
        onRequestNotificationPermission: () -> Unit,
        onOpenAccessibilitySettings: () -> Unit,
        onClearHistory: () -> Unit,
        onCopyAllResults: () -> Unit,
    ) = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(CONTENT_PADDING_PX, CONTENT_PADDING_PX, CONTENT_PADDING_PX, CONTENT_PADDING_PX)
        addView(status)
        addView(createButton(activity, "طلب إذن الإشعارات", onRequestNotificationPermission))
        addView(createButton(activity, "إعداد خدمة القراءة", onOpenAccessibilitySettings))
        addView(createButton(activity, "مسح سجل الفحص", onClearHistory))
        addView(createButton(activity, COPY_ALL_RESULTS_LABEL, onCopyAllResults))
        addView(history)
    }

    private fun createButton(
        activity: Activity,
        label: String,
        action: () -> Unit,
    ) = Button(activity).apply {
        text = label
        setOnClickListener { action() }
    }

    private fun createScrollView(
        activity: Activity,
        content: LinearLayout,
    ) = ScrollView(activity).apply {
        isFillViewport = true
        clipToPadding = false
        addView(
            content,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )
    }

    private const val CONTENT_PADDING_PX = 32
    private const val HISTORY_TOP_PADDING_PX = 24
    private const val STATUS_TEXT_SIZE_SP = 18f
    private const val HISTORY_TEXT_SIZE_SP = 14f
    private const val COPY_ALL_RESULTS_LABEL = "نسخ جميع النتائج"
}

internal object InspectionHistoryFormatter {
    fun format(
        records: List<InspectionRecord>,
        maxElementsPerRecord: Int?,
    ): String {
        if (records.isEmpty()) return "لا يوجد سجل فحص محلي."

        return records.joinToString("\n\n") { record ->
            val timestamp = DateFormat.getDateTimeInstance().format(Date(record.timestamp))
            val visibleElements =
                maxElementsPerRecord?.let(record.elements::take) ?: record.elements
            val elements =
                visibleElements.joinToString("\n") { element ->
                    val meaning = SemanticUnderstanding.interpret(element)
                    meaning.role.label +
                        " | " + meaning.intent.label +
                        " | " + meaning.risk.label +
                        " | الثقة: " + (meaning.confidence * 100).toInt() + "% | " + element.text
                }
            timestamp + "\n" + if (elements.isBlank()) "لم يُستخرج نص ظاهر." else elements
        }
    }
}
