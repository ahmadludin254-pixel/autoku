package com.autoku.app

import android.content.Context
import android.widget.Toast

object Status {
    var onTeks: ((String) -> Unit)? = null
}

val SCRIPT_UJI = """
var html = '<div style="box-sizing:border-box;width:calc(100% - 6px);height:calc(100% - 6px);padding:12px;background:#fff;border:3px solid #1B2028;box-shadow:4px 4px 0 #1B2028;font-family:monospace;color:#1B2028"><div style="font-size:11px;font-weight:bold">PENGHASILAN</div><div style="font-size:18px;font-weight:bold;margin-top:8px">$0.000/$0.705</div><div style="font-size:9px;margin-top:8px;color:#4B5563">by Ramdan</div></div>';
bubble.buat("kartu", html, 20, 140, 220, 100);
bubbleTeks("A");
getar(150);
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
