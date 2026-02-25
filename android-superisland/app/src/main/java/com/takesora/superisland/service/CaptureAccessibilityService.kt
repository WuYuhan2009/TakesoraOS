package com.takesora.superisland.service

import android.accessibilityservice.AccessibilityService
import android.content.SharedPreferences
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.takesora.superisland.domain.CodeExtractor

class CaptureAccessibilityService : AccessibilityService() {
    private val extractor = CodeExtractor()
    private lateinit var prefs: SharedPreferences

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || rootInActiveWindow == null) return

        val text = buildString {
            collectNodeText(rootInActiveWindow, this)
            if (!event.text.isNullOrEmpty()) {
                append('\n').append(event.text.joinToString(" "))
            }
        }

        if (text.isBlank()) return

        val result = extractor.extract(text, event.packageName?.toString()) ?: return
        val mode = readMode()
        NotificationPublisher.publish(this, result, mode)
    }

    override fun onInterrupt() = Unit

    private fun collectNodeText(node: AccessibilityNodeInfo?, sb: StringBuilder) {
        if (node == null) return
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let {
            sb.append(it).append('\n')
        }
        for (i in 0 until node.childCount) {
            collectNodeText(node.getChild(i), sb)
        }
    }

    private fun readMode(): PublishMode {
        val value = prefs.getString(KEY_MODE, PublishMode.AUTO.name) ?: PublishMode.AUTO.name
        return runCatching { PublishMode.valueOf(value) }.getOrDefault(PublishMode.AUTO)
    }

    companion object {
        const val PREFS_NAME = "takesora_prefs"
        const val KEY_MODE = "publish_mode"
    }
}
