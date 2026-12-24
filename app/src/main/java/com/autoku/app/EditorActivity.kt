package com.autoku.app

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast

class EditorActivity : Activity() {
    private lateinit var isi: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra("id")
        val awal = if (id != null) (ScriptStore.daftar(this).firstOrNull { it.id == id }?.kode ?: "") else TEMPLATE

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#12151A"))
        root.setPadding(16, 48, 16, 16)

        isi = EditText(this)
        isi.setText(awal)
        isi.typeface = Typeface.MONOSPACE
        isi.textSize = 13f
        isi.setTextColor(Color.parseColor("#D6DEEB"))
        isi.setBackgroundColor(Color.parseColor("#0D1015"))
        isi.gravity = Gravity.TOP or Gravity.START
        root.addView(isi, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val bar1 = LinearLayout(this)
        bar1.orientation = LinearLayout.HORIZONTAL
        val tempel = Button(this)
        tempel.text = "Tempel dari papan klip"
        tempel.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val t = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() ?: ""
            if (t.isBlank()) {
                Toast.makeText(this, "Papan klip kosong", Toast.LENGTH_SHORT).show()
            } else {
                isi.setText(sesuaikanHeader(t))
            }
        }
        val berkas = Button(this)
        berkas.text = "Impor dari berkas"
        berkas.setOnClickListener {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
            i.addCategory(Intent.CATEGORY_OPENABLE)
            i.type = "*/*"
            startActivityForResult(i, 7)
        }
        bar1.addView(tempel, lp)
        bar1.addView(berkas, lp)
        root.addView(bar1)

        val bar2 = LinearLayout(this)
        bar2.orientation = LinearLayout.HORIZONTAL
        val simpan = Button(this)
        simpan.text = "Simpan"
        simpan.setOnClickListener {
            val sid = ScriptStore.simpan(this, id, sesuaikanHeader(isi.text.toString()))
            Pelari.mulaiUlang(this, sid)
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
        bar2.addView(simpan, lp)
        bar2.addView(hapus, lp)
        bar2.addView(kembali, lp)
        root.addView(bar2)
        setContentView(root)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 7 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            val t = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
            if (t.isBlank()) {
                Toast.makeText(this, "Berkas kosong", Toast.LENGTH_SHORT).show()
            } else {
                isi.setText(sesuaikanHeader(t))
            }
        }
    }
}
