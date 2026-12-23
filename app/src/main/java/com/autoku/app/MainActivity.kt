package com.autoku.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var daftarView: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ScriptStore.daftar(this).isEmpty()) {
            ScriptStore.simpan(this, null, CONTOH)
        }
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#12151A"))
        root.setPadding(24, 48, 24, 24)

        val judul = TextView(this)
        judul.text = "AutoKu"
        judul.textSize = 28f
        judul.setTextColor(Color.parseColor("#EEF1F5"))
        root.addView(judul)

        val on = Button(this)
        on.text = "Aktifkan bubble"
        on.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Izinkan tampil di atas aplikasi lain, lalu kembali", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + packageName)))
            } else {
                startService(Intent(this, BubbleService::class.java))
            }
        }
        val off = Button(this)
        off.text = "Matikan bubble"
        off.setOnClickListener { stopService(Intent(this, BubbleService::class.java)) }
        val acc = Button(this)
        acc.text = "Aktifkan aksesibilitas"
        acc.setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        val baru = Button(this)
        baru.text = "Script baru"
        baru.setOnClickListener { startActivity(Intent(this, EditorActivity::class.java)) }
        root.addView(on)
        root.addView(off)
        root.addView(acc)
        root.addView(baru)

        daftarView = LinearLayout(this)
        daftarView.orientation = LinearLayout.VERTICAL
        val sv = ScrollView(this)
        sv.addView(daftarView)
        root.addView(sv)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        isiDaftar()
    }

    private fun isiDaftar() {
        daftarView.removeAllViews()
        for (s in ScriptStore.daftar(this)) {
            val baris = LinearLayout(this)
            baris.orientation = LinearLayout.HORIZONTAL
            baris.gravity = Gravity.CENTER_VERTICAL
            baris.setPadding(0, 24, 0, 24)
            val nama = TextView(this)
            nama.text = s.nama
            nama.textSize = 17f
            nama.setTextColor(Color.parseColor("#EEF1F5"))
            nama.setOnClickListener {
                val i = Intent(this, EditorActivity::class.java)
                i.putExtra("id", s.id)
                startActivity(i)
            }
            val sw = Switch(this)
            sw.isChecked = s.aktif
            sw.setOnCheckedChangeListener { _, b -> ScriptStore.setAktif(this, s.id, b) }
            baris.addView(nama, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            baris.addView(sw)
            daftarView.addView(baris)
        }
    }
}
