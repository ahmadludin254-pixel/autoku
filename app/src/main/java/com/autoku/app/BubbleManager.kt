package com.autoku.app

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.webkit.WebView

object BubbleManager {
    private val ui = Handler(Looper.getMainLooper())
    private val daftar = HashMap<String, WebView>()
    private var wm: WindowManager? = null
    private const val BASE = "https://autoku.local/"

    @SuppressLint("ClickableViewAccessibility")
    fun buat(c: Context, id: String, html: String, x: Int, y: Int, w: Int, h: Int) {
        ui.post {
            val m = c.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm = m
            hapusSekarang(id)
            val d = c.resources.displayMetrics.density
            val wv = WebView(c)
            wv.setBackgroundColor(Color.TRANSPARENT)
            wv.loadDataWithBaseURL(BASE, html, "text/html", "utf-8", null)
            val lp = WindowManager.LayoutParams(
                (w * d).toInt(), (h * d).toInt(),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            )
            lp.gravity = Gravity.TOP or Gravity.START
            lp.x = (x * d).toInt()
            lp.y = (y * d).toInt()
            var sx = 0
            var sy = 0
            var tx = 0f
            var ty = 0f
            wv.setOnTouchListener { _, e ->
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        sx = lp.x
                        sy = lp.y
                        tx = e.rawX
                        ty = e.rawY
                    }
                    MotionEvent.ACTION_MOVE -> {
                        lp.x = sx + (e.rawX - tx).toInt()
                        lp.y = sy + (e.rawY - ty).toInt()
                        m.updateViewLayout(wv, lp)
                    }
                }
                true
            }
            m.addView(wv, lp)
            daftar[id] = wv
        }
    }

    fun set(id: String, html: String) {
        ui.post { daftar[id]?.loadDataWithBaseURL(BASE, html, "text/html", "utf-8", null) }
    }

    fun hapus(id: String) {
        ui.post { hapusSekarang(id) }
    }

    fun hapusMilik(pemilik: String) {
        ui.post {
            val p = pemilik + "|"
            for (k in ArrayList(daftar.keys)) {
                if (k.startsWith(p)) hapusSekarang(k)
            }
        }
    }

    fun hapusSemua() {
        ui.post {
            for (k in ArrayList(daftar.keys)) hapusSekarang(k)
        }
    }

    private fun hapusSekarang(id: String) {
        val v = daftar.remove(id) ?: return
        wm?.removeView(v)
        v.destroy()
    }
}
