package com.sarthi.ai.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.flow.MutableStateFlow

object ScreenTextBus {
    val lastScreenText = MutableStateFlow("")
    val lastApp = MutableStateFlow("")
}

class SarthiAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                event.packageName?.let { ScreenTextBus.lastApp.value = it.toString() }
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> {
                val text = collect(rootInActiveWindow)
                if (text.isNotBlank()) ScreenTextBus.lastScreenText.value = text
            }
        }
    }

    private fun collect(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""
        val sb = StringBuilder()
        node.text?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
        node.contentDescription?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
        for (i in 0 until node.childCount) {
            val c = node.getChild(i) ?: continue
            sb.append(collect(c))
            c.recycle()
        }
        return sb.toString().take(4000)
    }

    override fun onInterrupt() {}
}
