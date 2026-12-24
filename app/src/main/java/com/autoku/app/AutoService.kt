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
        val t = n.text?.toString() ?: n.contentDescription?.toString()
        if (!t.isNullOrBlank()) out.add(t)
        for (i in 0 until n.childCount) {
            val c = n.getChild(i) ?: continue
            kumpulkan(c, out)
        }
    }

    fun klikTeks(teks: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val daftar = cari(teks)
        for (n in daftar) {
            var x: AccessibilityNodeInfo? = n
            while (x != null) {
                if (x.isClickable) return x.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                x = x.parent
            }
        }
        return false
    }

    private fun kotak(n: AccessibilityNodeInfo): android.graphics.Rect {
        val r = android.graphics.Rect()
        n.getBoundsInScreen(r)
        return r
    }

    fun ketukTitik(x: Int, y: Int): Boolean {
        val p = android.graphics.Path()
        p.moveTo(x.toFloat(), y.toFloat())
        val g = android.accessibilityservice.GestureDescription.Builder()
            .addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(p, 0, 50))
            .build()
        return dispatchGesture(g, null, null)
    }

    fun klikKe(teks: String, n: Int): Boolean {
        val root = rootInActiveWindow ?: return false
        val urut = cari(teks)
            .sortedWith(compareBy({ kotak(it).top }, { kotak(it).left }))
        if (n < 1 || n > urut.size) return false
        val nod = urut[n - 1]
        var x: AccessibilityNodeInfo? = nod
        while (x != null) {
            if (x.isClickable) return x.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            x = x.parent
        }
        val b = kotak(nod)
        return ketukTitik(b.centerX(), b.centerY())
    }

    fun klikPasti(teks: String, n: Int): Boolean {
        val root = rootInActiveWindow ?: return false
        val urut = cari(teks)
            .sortedWith(compareBy({ kotak(it).top }, { kotak(it).left }))
        if (n < 1 || n > urut.size) return false
        val nod = urut[n - 1]
        var x: AccessibilityNodeInfo? = nod
        while (x != null) {
            if (x.isClickable) {
                if (x.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                break
            }
            x = x.parent
        }
        val b = kotak(nod)
        return ketukTitik(b.centerX(), b.centerY())
    }

    private fun cariTeks(teks: String): List<AccessibilityNodeInfo> {
        val root = rootInActiveWindow ?: return emptyList()
        return cari(teks)
            .sortedWith(compareBy({ kotak(it).top }, { kotak(it).left }))
    }

    fun posisiTeks(teks: String): String {
        val n = cariTeks(teks).firstOrNull() ?: return ""
        val b = kotak(n)
        return b.centerX().toString() + "," + b.centerY().toString()
    }

    fun ketukTeks(teks: String, n: Int): Boolean {
        val d = cariTeks(teks)
        if (n < 1 || n > d.size) return false
        val b = kotak(d[n - 1])
        return ketukTitik(b.centerX(), b.centerY())
    }

    private fun telusuri(n: AccessibilityNodeInfo, kunci: String, out: MutableList<AccessibilityNodeInfo>) {
        val t = n.text?.toString() ?: n.contentDescription?.toString() ?: ""
        if (t.isNotEmpty() && t.lowercase().contains(kunci)) {
            val b = kotak(n)
            if (!b.isEmpty) out.add(n)
        }
        for (i in 0 until n.childCount) {
            val c = n.getChild(i) ?: continue
            telusuri(c, kunci, out)
        }
    }

    private fun cari(teks: String): List<AccessibilityNodeInfo> {
        val hasil = ArrayList<AccessibilityNodeInfo>()
        val root = rootInActiveWindow ?: return hasil
        telusuri(root, teks.lowercase(), hasil)
        return hasil
    }

    fun paketAktif(): String = rootInActiveWindow?.packageName?.toString() ?: ""

    fun daftarElemen(): String {
        val arr = org.json.JSONArray()
        val root = rootInActiveWindow ?: return arr.toString()
        val dm = resources.displayMetrics
        kumpulElemen(root, arr, dm.widthPixels, dm.heightPixels)
        return arr.toString()
    }

    private fun kumpulElemen(n: AccessibilityNodeInfo, arr: org.json.JSONArray, w: Int, h: Int) {
        if (arr.length() >= 500) return
        val t = n.text?.toString() ?: n.contentDescription?.toString() ?: ""
        val b = kotak(n)
        if (!b.isEmpty && b.right > 0 && b.bottom > 0 && b.left < w && b.top < h && (t.isNotEmpty() || n.isClickable)) {
            val o = org.json.JSONObject()
            o.put("t", t)
            o.put("x1", b.left)
            o.put("y1", b.top)
            o.put("x2", b.right)
            o.put("y2", b.bottom)
            o.put("k", n.isClickable)
            arr.put(o)
        }
        for (i in 0 until n.childCount) {
            val c = n.getChild(i) ?: continue
            kumpulElemen(c, arr, w, h)
        }
    }
}
