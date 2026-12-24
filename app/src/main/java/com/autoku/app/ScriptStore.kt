package com.autoku.app

import android.content.Context
import java.io.File

class SkripData(val id: String, val nama: String, val kode: String, val aktif: Boolean)

object ScriptStore {
    private fun dir(c: Context): File {
        val d = File(c.filesDir, "scripts")
        if (!d.exists()) d.mkdirs()
        return d
    }

    private fun prefs(c: Context) = c.getSharedPreferences("autoku", Context.MODE_PRIVATE)

    fun namaDari(kode: String, cadangan: String): String {
        val m = Regex("@name\\s+(.+)").find(kode)
        return m?.groupValues?.get(1)?.trim() ?: cadangan
    }

    fun daftar(c: Context): List<SkripData> {
        val aktif = prefs(c).getStringSet("aktif", emptySet()) ?: emptySet()
        val files = dir(c).listFiles { f -> f.name.endsWith(".js") } ?: return emptyList()
        return files.sortedBy { it.name }.map {
            val id = it.name.removeSuffix(".js")
            val kode = it.readText()
            SkripData(id, namaDari(kode, id), kode, aktif.contains(id))
        }
    }

    fun simpan(c: Context, id: String?, kode: String): String {
        val pakai = id ?: ("s" + System.currentTimeMillis())
        File(dir(c), pakai + ".js").writeText(kode)
        return pakai
    }

    fun hapus(c: Context, id: String) {
        File(dir(c), id + ".js").delete()
        setAktif(c, id, false)
    }

    fun setAktif(c: Context, id: String, aktif: Boolean) {
        if (!aktif) {
            BubbleManager.hapusMilik(id)
            Pelari.berhenti(id)
        }
        val s = HashSet(prefs(c).getStringSet("aktif", emptySet()) ?: emptySet())
        if (aktif) s.add(id) else s.remove(id)
        prefs(c).edit().putStringSet("aktif", s).apply()
    }
}
