package com.autoku.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast

class EditorActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra("id")
        val awal = if (id != null) (ScriptStore.daftar(this).firstOrNull { it.id == id }?.kode ?: "") else TEMPLATE

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#12151A"))
        root.setPadding(16, 48, 16, 16)

        val isi = EditText(this)
        isi.setText(awal)
        isi.typeface = Typeface.MONOSPACE
        isi.textSize = 13f
        isi.setTextColor(Color.parseColor("#D6DEEB"))
        isi.setBackgroundColor(Color.parseColor("#0D1015"))
        isi.gravity = Gravity.TOP or Gravity.START
        root.addView(isi, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        val simpan = Button(this)
        simpan.text = "Simpan"
        simpan.setOnClickListener {
            ScriptStore.simpan(this, id, isi.text.toString())
            Toast.makeText(this, "Tersimpan", Toast.LENGTH_SHORT).show()
            finish()
        }
        val hapus = Button(this)
        hapus.text = "Hapus"
        hapus.setOnClickListener {
            if (id != null) ScriptStore.hapus(this, id)
            finish()
        }
        val kembali = Button(this)
        kembali.text = "Kembali"
        kembali.setOnClickListener { finish() }
        val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        bar.addView(simpan, lp)
        bar.addView(hapus, lp)
        bar.addView(kembali, lp)
        root.addView(bar)
        setContentView(root)
    }
}
