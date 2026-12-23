package com.autoku.app

import android.content.Context
import android.widget.Toast

object Status {
    var onTeks: ((String) -> Unit)? = null
}

val SCRIPT_UJI = """
getar(300);
var teks = layar.baca();
bubbleTeks(teks == "" ? "0" : teks.split("\n").length);
"""

fun ketukBubble(c: Context) {
    Status.onTeks?.invoke("1")
    if (AutoService.instance == null) {
        Status.onTeks?.invoke("X")
        Toast.makeText(c, "Aksesibilitas belum aktif", Toast.LENGTH_LONG).show()
        return
    }
    Mesin.jalankan(c, SCRIPT_UJI)
}
