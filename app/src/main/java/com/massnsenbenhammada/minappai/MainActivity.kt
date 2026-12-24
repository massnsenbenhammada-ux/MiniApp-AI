package com.massnsenbenhammada.minappai

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.massnsenbenhammada.minappai.core.FoundationStatus

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val statusView =
            TextView(this).apply {
            text = FoundationStatus.MESSAGE
            textSize = 18f
            setPadding(32, 32, 32, 32)
        }
        setContentView(statusView)
    }
}
