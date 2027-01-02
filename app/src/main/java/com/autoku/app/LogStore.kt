package com.autoku.app

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableIntStateOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LogItem(val waktu: Long, val level: String, val sumber: String, val pesan: String)

object LogStore {
    val versi = mutableIntStateOf(0)
    private val data = ArrayList<LogItem>()
    private var prefs: SharedPreferences? = null
    private var dimuat = false
    private var tertunda = false
    private val ui = Handler(Looper.getMainLooper())

    private fun norm(l: String): String {
        val x = l.trim().lowercase()
        return when {
            x.startsWith("err") -> "ERROR"
            x.startsWith("warn") -> "WARN"
            x.startsWith("suk") || x.startsWith("succ") || x == "ok" -> "SUCCESS"
            else -> "INFO"
        }
    }

    @Synchronized
    private fun muat(c: Context) {
        if (dimuat) return
        dimuat = true
        prefs = c.applicationContext.getSharedPreferences("autoku_log", Context.MODE_PRIVATE)
        try {
            val arr = org.json.JSONArray(prefs?.getString("log", "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                data.add(LogItem(o.getLong("w"), o.getString("l"), o.getString("s"), o.getString("p")))
            }
        } catch (e: Exception) {
        }
    }

    @Synchronized
    fun tambah(c: Context, level: String, sumber: String, pesan: String) {
        muat(c)
        data.add(LogItem(System.currentTimeMillis(), norm(level), sumber, pesan.take(500)))
        while (data.size > 300) data.removeAt(0)
        versi.intValue = versi.intValue + 1
        if (!tertunda) {
            tertunda = true
            ui.postDelayed({ simpanSekarang() }, 2000)
        }
    }

    @Synchronized
    private fun simpanSekarang() {
        tertunda = false
        try {
            val arr = org.json.JSONArray()
            for (e in data) {
                val o = org.json.JSONObject()
                o.put("w", e.waktu)
                o.put("l", e.level)
                o.put("s", e.sumber)
                o.put("p", e.pesan)
                arr.put(o)
            }
            prefs?.edit()?.putString("log", arr.toString())?.apply()
        } catch (e: Exception) {
        }
    }

    @Synchronized
    fun daftar(c: Context): List<LogItem> {
        muat(c)
        return ArrayList(data).reversed()
    }

    @Synchronized
    fun bersihkan(c: Context) {
        muat(c)
        data.clear()
        versi.intValue = versi.intValue + 1
        simpanSekarang()
    }

    fun format(e: LogItem): String {
        val w = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(e.waktu))
        return "[" + w + "] [" + e.level + "] [" + e.sumber + "] " + e.pesan
    }
}
