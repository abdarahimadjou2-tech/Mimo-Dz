package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.example.focus.StudyFocusBlockActivity
import com.example.focus.StudyFocusManager

/**
 * Intercepts foreground app transitions locally on-device during active Study Time.
 * Reads ONLY event.packageName (canRetrieveWindowContent=false) and redirects blocked apps
 * to StudyFocusBlockActivity while allowing study-whitelisted apps, dialer, and system essentials.
 */
class StudyFocusAccessibilityService : AccessibilityService() {

    private var lastBlockedPkg: String = ""
    private var lastLaunchElapsedMs: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString()?.trim().orEmpty()
        if (pkg.isBlank()) return

        if (!StudyFocusManager.shouldBlockPackage(applicationContext, pkg)) return

        val nowElapsed = SystemClock.elapsedRealtime()
        if (pkg == lastBlockedPkg && (nowElapsed - lastLaunchElapsedMs) < 650L) {
            return
        }
        lastBlockedPkg = pkg
        lastLaunchElapsedMs = nowElapsed

        val blockedLabel = StudyFocusManager.getAppLabel(applicationContext, pkg)
        val blockIntent = Intent(applicationContext, StudyFocusBlockActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(StudyFocusBlockActivity.EXTRA_BLOCKED_PACKAGE, pkg)
            putExtra(StudyFocusBlockActivity.EXTRA_BLOCKED_LABEL, blockedLabel)
        }
        runCatching { startActivity(blockIntent) }
    }

    override fun onInterrupt() {
        // No continuous state held
    }
}
