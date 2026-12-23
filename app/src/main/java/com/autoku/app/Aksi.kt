package com.autoku.app

import android.content.Context
import android.widget.Toast

val SCRIPT_UJI = """
getar(100);
tunggu(600);
var teks = layar.baca();
if (teks != "") {
  getar(500);
}
toast("Terbaca " + teks.split("\n").length + " baris");
"""

fun ketukBubble(c: Context) {
    if (AutoService.instance == null) {
        Toast.makeText(c, "Aksesibilitas belum aktif", Toast.LENGTH_SHORT).show()
        return
    }
    Mesin.jalankan(c, SCRIPT_UJI)
}
