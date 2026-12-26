package com.massnsenbenhammada.minappai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.massnsenbenhammada.minappai.core.FoundationStatus
import java.text.DateFormat
import java.util.Date

class MainActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var historyView: TextView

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
                setOnClickListener {
                    InspectionStore(this@MainActivity).clear()
                    statusView.text = "تم مسح السجل المحلي."
                    refreshHistory()
                }
            },
        )
        addScrollableHistory(content)
        setContentView(content)

        requestNotificationPermission()
        configureStatusBar()
        applySystemBarInsets(content)
        refreshHistory()
    }

    override fun onResume() {
        super.onResume()
        if (::historyView.isInitialized) refreshHistory()
        if (hasNotificationPermission()) InspectionNotification.show(this)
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
        val store = InspectionStore(this)
        val records = store.load().takeLast(HISTORY_RECORDS_TO_SHOW)
        val history =
            if (records.isEmpty()) {
                "لا يوجد سجل فحص محلي."
            } else {
                records.joinToString("\n\n") { record ->
                    val timestamp = DateFormat.getDateTimeInstance().format(Date(record.timestamp))
                    val elements =
                        record.elements.take(HISTORY_ELEMENTS_TO_SHOW).joinToString("\n\n") { element ->
                            val meaning = SemanticUnderstanding.interpret(element)
                            val summary =
                                listOf(
                                    meaning.role.label,
                                    meaning.intent.label,
                                    meaning.risk.label,
                                    "مؤشر تقريبي: " + (meaning.confidence * 100).toInt() + "%",
                                    meaning.language.label,
                                    element.text,
                                ).joinToString(" | ")
                            summary + "\nالدليل: " + meaning.evidence
                        }
                    timestamp + "\n" + if (elements.isBlank()) "لم يُستخرج نص ظاهر." else elements
                }
            }
        historyView.text =
            store.status() + "\n\nمؤشر التصنيف تقريبي وليس احتمالاً إحصائياً.\n\n" + history
    }

    private fun addScrollableHistory(content: LinearLayout) {
        val historyScrollView =
            ScrollView(this).apply {
                isFillViewport = true
                addView(historyView)
            }
        content.addView(
            historyScrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f,
            ),
        )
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
    }
}
