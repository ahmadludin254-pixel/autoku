package com.autoku.app

import android.content.Context
import android.widget.Toast

val SCRIPT_UJI = """
toast("Script mulai");
if (layar.ada("AKTIFKAN BUBBLE")) {
  getar(200);
  toast("Tombol ketemu");
}
"""

fun ketukBubble(c: Context) {
    if (AutoService.instance == null) {
        Toast.makeText(c, "Aksesibilitas belum aktif", Toast.LENGTH_SHORT).show()
        return
    }
    Mesin.jalankan(c, SCRIPT_UJI)
}
