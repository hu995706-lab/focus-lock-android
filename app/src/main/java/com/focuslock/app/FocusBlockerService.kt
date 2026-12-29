package com.focuslock.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class FocusBlockerService : AccessibilityService() {

    companion object {
        private const val PREFS_NAME = "focuslock_prefs"
        private const val KEY_LOCKED = "is_locked"

        @Volatile
        var isLocked: Boolean = false

        fun setLocked(context: Context, locked: Boolean) {
            isLocked = locked
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_LOCKED, locked)
                .apply()
        }

        fun getLocked(context: Context): Boolean {
            val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_LOCKED, false)
            isLocked = saved
            return saved
        }
    }

    private var lastToastTime: Long = 0L

    // In apps ko kholte hi Home Screen par phenk dega
    private val blockedApps = setOf(
        "com.instagram.android",      // Instagram
        "com.dts.freefireth",         // Free Fire
        "com.dts.freefiremax",        // Free Fire MAX
        "com.snapchat.android",       // Snapchat
        "com.facebook.katana"         // Facebook
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        getLocked(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isLocked) return
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val currentPackage = event.packageName?.toString() ?: return
            if (blockedApps.contains(currentPackage)) {
                performGlobalAction(GLOBAL_ACTION_HOME)
                val now = System.currentTimeMillis()
                if (now - lastToastTime > 1500L) {
                    lastToastTime = now
                    Toast.makeText(
                        applicationContext,
                        "FocusLock Active! Padhai par wapas jao.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onInterrupt() {}
}
