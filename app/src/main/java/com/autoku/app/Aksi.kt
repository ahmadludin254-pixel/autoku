package com.autoku.app

import android.content.Context
import android.widget.Toast

fun ketukBubble(c: Context) {
    val svc = AutoService.instance
    if (svc == null) {
        Toast.makeText(c, "Aksesibilitas belum aktif", Toast.LENGTH_SHORT).show()
        return
    }
    val teks = svc.bacaLayar()
    Toast.makeText(c, "Terbaca " + teks.size + " teks: " + teks.take(3), Toast.LENGTH_LONG).show()
}
