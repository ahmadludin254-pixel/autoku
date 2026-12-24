package com.autoku.app

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

object PanelScript {
    private var panel: View? = null
    private var wm: WindowManager? = null

    fun terbuka(): Boolean = panel != null

    fun tutup() {
        val p = panel
        if (p != null) {
            try {
                wm?.removeView(p)
            } catch (e: Exception) {
            }
        }
        panel = null
    }

    private fun teks(c: Context, t: String, ukuran: Float, warna: String, tebal: Boolean): TextView {
        val v = TextView(c)
        v.text = t
        v.textSize = ukuran
        v.setTextColor(Color.parseColor(warna))
        if (tebal) v.typeface = Typeface.DEFAULT_BOLD
        return v
    }

    fun buka(c: Context) {
        tutup()
        val m = c.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        wm = m
        val d = c.resources.displayMetrics.density
        val lebarLayar = c.resources.displayMetrics.widthPixels
        val semua = ScriptStore.daftar(c)
        val aktif = semua.filter { it.aktif }
        val mati = semua.filter { !it.aktif }

        val isi = LinearLayout(c)
        isi.orientation = LinearLayout.VERTICAL
        val pad = (16 * d).toInt()
        isi.setPadding(pad, (14 * d).toInt(), pad, (12 * d).toInt())
        val bg = GradientDrawable()
        bg.setColor(Color.parseColor("#11181C"))
        bg.cornerRadius = 20 * d
        bg.setStroke((1 * d).toInt(), Color.parseColor("#1E2B2F"))
        isi.background = bg

        val kepala = LinearLayout(c)
        kepala.orientation = LinearLayout.HORIZONTAL
        kepala.gravity = Gravity.CENTER_VERTICAL
        val judul = teks(c, "Script (" + semua.size + ")", 17f, "#F1F5F4", true)
        kepala.addView(judul, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val tutupBtn = teks(c, "✕", 18f, "#93A1A6", false)
        tutupBtn.setPadding((12 * d).toInt(), (8 * d).toInt(), (4 * d).toInt(), (8 * d).toInt())
        tutupBtn.setOnClickListener { tutup() }
        kepala.addView(tutupBtn)
        isi.addView(kepala)

        val daftar = LinearLayout(c)
        daftar.orientation = LinearLayout.VERTICAL
        var baris = 0
        fun bagian(judulBagian: String, warna: String, list: List<SkripData>) {
            if (list.isEmpty()) return
            baris += 1
            val h = teks(c, judulBagian + " (" + list.size + ")", 12f, warna, true)
            h.setPadding(0, (10 * d).toInt(), 0, (4 * d).toInt())
            daftar.addView(h)
            for (s in list) {
                baris += 1
                val r = LinearLayout(c)
                r.orientation = LinearLayout.HORIZONTAL
                r.gravity = Gravity.CENTER_VERTICAL
                val nama = teks(c, s.nama, 15f, "#F1F5F4", false)
                r.addView(nama, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                val sw = Switch(c)
                sw.isChecked = s.aktif
                sw.setOnCheckedChangeListener { _, b ->
                    ScriptStore.setAktif(c, s.id, b)
                    isi.post { buka(c) }
                }
                r.addView(sw)
                daftar.addView(r, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (48 * d).toInt()))
            }
        }
        bagian("AKTIF", "#1FBF85", aktif)
        bagian("NONAKTIF", "#93A1A6", mati)
        if (semua.isEmpty()) {
            daftar.addView(teks(c, "Belum ada script", 14f, "#93A1A6", false))
            baris = 1
        }
        val tinggi = minOf(baris * 48 + 8, 300)
        val sv = ScrollView(c)
        sv.addView(daftar)
        isi.addView(sv, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (tinggi * d).toInt()))

        val jalan = teks(c, "Jalankan aktif", 14f, "#04140E", true)
        jalan.gravity = Gravity.CENTER
        val gj = GradientDrawable()
        gj.setColor(Color.parseColor("#1FBF85"))
        gj.cornerRadius = 12 * d
        jalan.background = gj
        jalan.setOnClickListener {
            tutup()
            jalankanAktif(c)
        }
        val lpJalan = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (44 * d).toInt())
        lpJalan.topMargin = (10 * d).toInt()
        isi.addView(jalan, lpJalan)

        val lebar = minOf((340 * d).toInt(), lebarLayar - (32 * d).toInt())
        val lpWin = WindowManager.LayoutParams(
            lebar, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        lpWin.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        lpWin.y = (120 * d).toInt()
        m.addView(isi, lpWin)
        panel = isi
    }
}
