package com.massnsenbenhammada.minappai

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.massnsenbenhammada.minappai.core.FoundationStatus
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var historyView: TextView
    private val historyExecutor = Executors.newSingleThreadExecutor()
    private var historyRequestId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content =
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(CONTENT_PADDING_PX, CONTENT_PADDING_PX, CONTENT_PADDING_PX, CONTENT_PADDING_PX)
            }
        statusView =
            TextView(this).apply {
                text = FoundationStatus.MESSAGE
                textSize = STATUS_TEXT_SIZE_SP
                tag = "foundation-status"
            }
        historyView =
            TextView(this).apply {
                textSize = HISTORY_TEXT_SIZE_SP
                setPadding(0, HISTORY_TOP_PADDING_PX, 0, 0)
            }

        content.addView(statusView)
        content.addView(
            Button(this).apply {
                text = "طلب إذن الإشعارات"
                setOnClickListener { requestNotificationPermission() }
            },
        )
        content.addView(
            Button(this).apply {
                text = "إعداد خدمة القراءة"
                setOnClickListener {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
            },
        )
        content.addView(
            Button(this).apply {
                text = "مسح سجل الفحص"
                setOnClickListener { clearHistory() }
            },
        )
        content.addView(
            Button(this).apply {
                text = COPY_ALL_RESULTS_LABEL
                setOnClickListener { copyAllResults() }
            },
        )
        content.addView(historyView)

        val scrollView =
            ScrollView(this).apply {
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
        setContentView(scrollView)

        configureStatusBar()
        applySystemBarInsets(scrollView)
    }

    override fun onResume() {
        super.onResume()
        if (::historyView.isInitialized) refreshHistory()
        if (hasNotificationPermission()) InspectionNotification.show(this)
    }

    override fun onDestroy() {
        historyRequestId += 1
        historyExecutor.shutdownNow()
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
                InspectionNotification.show(this)
                statusView.text = "إذن الإشعارات مفعّل. فعّل خدمة القراءة ثم افتح Telegram."
            } else {
                statusView.text = "إذن الإشعارات مطلوب لإظهار زر الفحص."
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission()) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIFICATION_PERMISSION_REQUEST,
            )
        } else {
            InspectionNotification.show(this)
        }
    }

    private fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun refreshHistory() {
        val requestId = ++historyRequestId
        historyView.text = HISTORY_LOADING_MESSAGE
        historyExecutor.execute {
            val store = InspectionStore(applicationContext)
            val records = store.load().takeLast(HISTORY_RECORDS_TO_SHOW)
            val history = formatHistory(records, HISTORY_ELEMENTS_TO_SHOW)
            val status = store.status()
            runOnUiThread {
                if (!isFinishing && !isDestroyed && requestId == historyRequestId) {
                    historyView.text = status + "\n\n" + history
                }
            }
        }
    }

    private fun clearHistory() {
        historyExecutor.execute {
            InspectionStore(applicationContext).clear()
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    statusView.text = "تم مسح السجل المحلي."
                    refreshHistory()
                }
            }
        }
    }

    private fun copyAllResults() {
        historyExecutor.execute {
            val records = InspectionStore(applicationContext).load()
            val allResults = formatHistory(records, null)
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    if (records.isEmpty()) {
                        Toast.makeText(this, NO_RESULTS_TO_COPY_MESSAGE, Toast.LENGTH_SHORT).show()
                    } else {
                        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText(CLIPBOARD_LABEL, allResults))
                        Toast.makeText(this, COPY_SUCCESS_MESSAGE, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun formatHistory(
        records: List<InspectionRecord>,
        maxElementsPerRecord: Int?,
    ): String {
        if (records.isEmpty()) return NO_HISTORY_MESSAGE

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
            timestamp + "\n" + if (elements.isBlank()) NO_VISIBLE_TEXT_MESSAGE else elements
        }
    }

    private fun configureStatusBar() {
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            val lightSystemBars =
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(lightSystemBars, lightSystemBars)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            window.statusBarColor = android.graphics.Color.WHITE
            window.navigationBarColor = android.graphics.Color.WHITE
        }
    }

    private fun applySystemBarInsets(view: View) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return

        val initialLeft = view.paddingLeft
        val initialTop = view.paddingTop
        val initialRight = view.paddingRight
        val initialBottom = view.paddingBottom
        view.setOnApplyWindowInsetsListener { target, insets ->
            val systemBars = insets.getInsets(WindowInsets.Type.systemBars())
            target.setPadding(
                initialLeft + systemBars.left,
                initialTop + systemBars.top,
                initialRight + systemBars.right,
                initialBottom + systemBars.bottom,
            )
            insets
        }
        view.requestApplyInsets()
    }

    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST = 4103
        private const val CONTENT_PADDING_PX = 32
        private const val HISTORY_TOP_PADDING_PX = 24
        private const val STATUS_TEXT_SIZE_SP = 18f
        private const val HISTORY_TEXT_SIZE_SP = 14f
        private const val HISTORY_RECORDS_TO_SHOW = 3
        private const val HISTORY_ELEMENTS_TO_SHOW = 40
        private const val COPY_ALL_RESULTS_LABEL = "نسخ جميع النتائج"
        private const val CLIPBOARD_LABEL = "MiniApp AI inspection results"
        private const val HISTORY_LOADING_MESSAGE = "جارٍ تحميل سجل الفحص..."
        private const val NO_HISTORY_MESSAGE = "لا يوجد سجل فحص محلي."
        private const val NO_VISIBLE_TEXT_MESSAGE = "لم يُستخرج نص ظاهر."
        private const val NO_RESULTS_TO_COPY_MESSAGE = "لا توجد نتائج فحص لنسخها."
        private const val COPY_SUCCESS_MESSAGE = "تم نسخ جميع نتائج الفحص بعد تنقية البيانات."
    }
}
