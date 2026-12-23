package com.autoku.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoService : AccessibilityService() {
    companion object {
        var instance: AutoService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    fun bacaLayar(): List<String> {
        val hasil = ArrayList<String>()
        val root = rootInActiveWindow ?: return hasil
        kumpulkan(root, hasil)
        return hasil
    }

    private fun kumpulkan(n: AccessibilityNodeInfo, out: MutableList<String>) {
        val t = n.text?.toString()
        if (!t.isNullOrBlank()) out.add(t)
        for (i in 0 until n.childCount) {
            val c = n.getChild(i) ?: continue
            kumpulkan(c, out)
        }
    }

    fun klikTeks(teks: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val daftar = root.findAccessibilityNodeInfosByText(teks)
        for (n in daftar) {
            var x: AccessibilityNodeInfo? = n
            while (x != null) {
                if (x.isClickable) return x.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                x = x.parent
            }
        }
        return false
    }
}
