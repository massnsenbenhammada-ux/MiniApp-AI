package com.massnsenbenhammada.minappai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ScanRequestReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        if (intent?.action != InspectionNotification.ACTION_SCAN) return

        if (!TelegramAccessibilityService.requestScan()) {
            InspectionStore(context).setStatus(
                "تعذر الفحص: فعّل خدمة القراءة أولاً من إعدادات إمكانية الوصول.",
            )
        }
    }
}
