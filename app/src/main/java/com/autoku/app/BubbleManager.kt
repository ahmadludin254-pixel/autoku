package com.autoku.app

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.JavascriptInterface
import android.widget.TextView
import java.util.concurrent.ConcurrentHashMap

object BubbleManager {
    private val ui = Handler(Looper.getMainLooper())
    private val daftar = ConcurrentHashMap<String, View>()
    private val ketukan = ConcurrentHashMap<String, Int>()
    private var wm: WindowManager? = null
    private const val BASE = "https://autoku.local/"
    private const val FLAG_TEMBUS = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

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
            var gerak = false
            wv.setOnTouchListener { _, e ->
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        sx = lp.x
                        sy = lp.y
                        tx = e.rawX
                        ty = e.rawY
                        gerak = false
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (e.rawX - tx).toInt()
                        val dy = (e.rawY - ty).toInt()
                        if (Math.abs(dx) > 12 || Math.abs(dy) > 12) gerak = true
                        if (gerak) {
                            lp.x = sx + dx
                            lp.y = sy + dy
                            m.updateViewLayout(wv, lp)
                        }
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!gerak) ketukan[id] = (ketukan[id] ?: 0) + 1
                    }
                }
                true
            }
            m.addView(wv, lp)
            daftar[id] = wv
        }
    }

    fun kotak(c: Context, id: String, x: Int, y: Int, w: Int, h: Int) {
        ui.post {
            val m = c.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm = m
            val ww = if (w < 2) 2 else w
            val hh = if (h < 2) 2 else h
            val lama = daftar[id]
            if (lama != null) {
                val lp = lama.layoutParams as WindowManager.LayoutParams
                lp.x = x
                lp.y = y
                lp.width = ww
                lp.height = hh
                m.updateViewLayout(lama, lp)
                return@post
            }
            val v = View(c)
            val g = GradientDrawable()
            g.setColor(Color.argb(40, 31, 191, 133))
            g.setStroke(6, Color.parseColor("#1FBF85"))
            g.cornerRadius = 12f
            v.background = g
            val lp = WindowManager.LayoutParams(ww, hh, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, FLAG_TEMBUS, PixelFormat.TRANSLUCENT)
            lp.gravity = Gravity.TOP or Gravity.START
            lp.x = x
            lp.y = y
            m.addView(v, lp)
            daftar[id] = v
        }
    }

    fun label(c: Context, id: String, x: Int, y: Int, teks: String) {
        ui.post {
            val m = c.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm = m
            val lama = daftar[id]
            if (lama is TextView) {
                lama.text = teks
                val lp = lama.layoutParams as WindowManager.LayoutParams
                lp.x = x
                lp.y = y
                m.updateViewLayout(lama, lp)
                return@post
            }
            val tv = TextView(c)
            tv.text = teks
            tv.textSize = 12f
            tv.setTextColor(Color.parseColor("#1FBF85"))
            tv.typeface = Typeface.DEFAULT_BOLD
            tv.setPadding(18, 10, 18, 10)
            tv.maxLines = 1
            tv.ellipsize = TextUtils.TruncateAt.END
            tv.maxWidth = (c.resources.displayMetrics.widthPixels * 0.8).toInt()
            val g = GradientDrawable()
            g.setColor(Color.parseColor("#E611181C"))
            g.cornerRadius = 20f
            g.setStroke(2, Color.parseColor("#1FBF85"))
            tv.background = g
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, FLAG_TEMBUS, PixelFormat.TRANSLUCENT
            )
            lp.gravity = Gravity.TOP or Gravity.START
            lp.x = x
            lp.y = y
            m.addView(tv, lp)
            daftar[id] = tv
        }
    }

    fun posisi(id: String): String {
        val v = daftar[id] ?: return ""
        return try {
            val a = IntArray(2)
            v.getLocationOnScreen(a)
            a[0].toString() + "," + a[1].toString()
        } catch (e: Exception) {
            ""
        }
    }

    fun diketuk(id: String): Boolean {
        val n = ketukan[id] ?: 0
        if (n > 0) {
            ketukan[id] = 0
            return true
        }
        return false
    }

    fun tampil(id: String, ya: Boolean) {
        ui.post { daftar[id]?.visibility = if (ya) View.VISIBLE else View.INVISIBLE }
    }

    fun set(id: String, html: String) {
        ui.post { (daftar[id] as? WebView)?.loadDataWithBaseURL(BASE, html, "text/html", "utf-8", null) }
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
        ketukan.remove(id)
        aksiTerakhir.remove(id)
        antrean.remove(id)
        try {
            wm?.removeView(v)
        } catch (e: Exception) {
        }
        if (v is WebView) v.destroy()
    }

    private val aksiTerakhir = ConcurrentHashMap<String, String>()

    class KartuJembatan(private val id: String) {
        @JavascriptInterface
        fun aksi(s: String) {
            BubbleManager.aksiTerakhir[id] = s
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun kartu(c: Context, id: String, html: String, x: Int, y: Int, w: Int, h: Int) {
        ui.post {
            val m = c.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm = m
            hapusSekarang(id)
            val d = c.resources.displayMetrics.density
            val wv = WebView(c)
            wv.setBackgroundColor(Color.TRANSPARENT)
            wv.settings.javaScriptEnabled = true
            wv.addJavascriptInterface(KartuJembatan(id), "Kartu")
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
            m.addView(wv, lp)
            daftar[id] = wv
        }
    }

    fun aksi(id: String): String = aksiTerakhir.remove(id) ?: ""

    private val antrean = ConcurrentHashMap<String, java.util.concurrent.ConcurrentLinkedQueue<String>>()

    @SuppressLint("ClickableViewAccessibility")
    fun tangkap(c: Context, id: String) {
        ui.post {
            val m = c.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm = m
            hapusSekarang(id)
            val v = View(c)
            v.setBackgroundColor(Color.argb(60, 0, 0, 0))
            val q = java.util.concurrent.ConcurrentLinkedQueue<String>()
            antrean[id] = q
            v.setOnTouchListener { _, e ->
                if (e.action == MotionEvent.ACTION_UP) {
                    q.add(e.rawX.toInt().toString() + "," + e.rawY.toInt().toString())
                }
                true
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            )
            lp.gravity = Gravity.TOP or Gravity.START
            m.addView(v, lp)
            daftar[id] = v
        }
    }

    fun ketukanBaru(id: String): String = antrean[id]?.poll() ?: ""

    @SuppressLint("SetJavaScriptEnabled")
    fun kartuInput(c: Context, id: String, html: String, x: Int, y: Int, w: Int, h: Int) {
        ui.post {
            val m = c.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm = m
            hapusSekarang(id)
            val d = c.resources.displayMetrics.density
            val wv = WebView(c)
            wv.setBackgroundColor(Color.TRANSPARENT)
            wv.settings.javaScriptEnabled = true
            wv.isFocusable = true
            wv.isFocusableInTouchMode = true
            wv.addJavascriptInterface(KartuJembatan(id), "Kartu")
            wv.loadDataWithBaseURL(BASE, html, "text/html", "utf-8", null)
            val lp = WindowManager.LayoutParams(
                (w * d).toInt(), (h * d).toInt(),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            )
            lp.gravity = Gravity.TOP or Gravity.START
            lp.x = (x * d).toInt()
            lp.y = (y * d).toInt()
            lp.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
            m.addView(wv, lp)
            daftar[id] = wv
        }
    }

    private val disembunyikan = HashSet<String>()

    fun tampilSemua(ya: Boolean) {
        ui.post {
            if (ya) {
                for (k in disembunyikan) daftar[k]?.visibility = View.VISIBLE
                disembunyikan.clear()
            } else {
                for ((k, v) in daftar) {
                    if (v.visibility == View.VISIBLE) {
                        disembunyikan.add(k)
                        v.visibility = View.INVISIBLE
                    }
                }
            }
        }
    }
}
