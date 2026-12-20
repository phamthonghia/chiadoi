package com.example.simplesplit

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class SplitScreenService : AccessibilityService() {

    companion object {
        var instance: SplitScreenService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun toggleSplitScreen(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN)
    }
}
