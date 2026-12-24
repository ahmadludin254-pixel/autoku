package com.autoku.app

import android.content.Context
import android.widget.Toast

object Status {
    var onTeks: ((String) -> Unit)? = null
    var bubbleAktif = false
}

val CONTOH = """// ==UserScript==
// @name    Kartu Penghasilan
// @version 0.1
// @author  Ramdan
// ==/UserScript==

var html = '<div style="box-sizing:border-box;width:calc(100% - 6px);height:calc(100% - 6px);padding:12px;background:#fff;border:3px solid #1B2028;box-shadow:4px 4px 0 #1B2028;font-family:monospace;color:#1B2028"><div style="font-size:11px;font-weight:bold">PENGHASILAN</div><div style="font-size:18px;font-weight:bold;margin-top:8px">$0.000/$0.705</div><div style="font-size:9px;margin-top:8px;color:#4B5563">by Ramdan</div></div>';
bubble.buat("kartu", html, 20, 140, 220, 100);
getar(150);
"""

val TEMPLATE = """// ==UserScript==
// @name    Script baru
// @version 0.1
// @author  Ramdan
// ==/UserScript==

toast("Halo dari script");
"""

fun jalankanAktif(c: Context) {
    if (AutoService.instance == null) {
        Status.onTeks?.invoke("X")
        Toast.makeText(c, "Aksesibilitas belum aktif", Toast.LENGTH_LONG).show()
        return
    }
    val aktif = ScriptStore.daftar(c).filter { it.aktif && !it.kode.lines().any { l -> l.contains("@match") && l.contains("web:") } }
    if (aktif.isEmpty()) {
        Toast.makeText(c, "Belum ada script yang aktif", Toast.LENGTH_LONG).show()
        return
    }
    Status.onTeks?.invoke("A")
    for (s in aktif) Mesin.jalankan(c, s.kode, s.id)
}

fun ketukBubble(c: Context) {
    if (PanelScript.terbuka()) PanelScript.tutup() else PanelScript.buka(c)
}
